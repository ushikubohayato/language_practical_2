
package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class Example {
	private Connection getConnection() throws SQLException {
		return DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres", "postgres", "password");
	}

	public record User(int id, String name) {
	}

	public record Skill(int id, int userId, String skillName, String userName) {
	}

	// ユーザー一覧取得
	@GetMapping("/api/users")
	public List<User> getUsers(
	        @RequestParam(name = "nameRegex", defaultValue = "") String nameRegex
	) throws SQLException {
	    List<User> users = new ArrayList<>();
	    String sql = """
	            SELECT id, name
	            FROM users
	            WHERE ? = '' OR name ~ ?
	            ORDER BY id
	            """;
	    try (Connection connection = getConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)) {

	        statement.setString(1, nameRegex);
	        statement.setString(2, nameRegex);

	        try (ResultSet resultSet = statement.executeQuery()) {
	            while (resultSet.next()) {
	                users.add(new User(
	                        resultSet.getInt("id"),
	                        resultSet.getString("name")
	                ));
	            }
	        }
	    } catch (SQLException e) {
	        if ("2201B".equals(e.getSQLState())) {
	            throw new ResponseStatusException(
	                    HttpStatus.BAD_REQUEST,
	                    "正規表現が正しくありません"
	            );
	        }
	        throw e;
	    }
	    return users;
	}

	// ユーザー登録
	@PostMapping("/api/userAdd")
	public String userAdd(@RequestParam("name") String name) throws SQLException {
		String sql = "INSERT INTO users(name) VALUES (?)";
		try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, name);
			int result = statement.executeUpdate();
			return result == 1 ? "ユーザーを追加しました" : "追加に失敗しました";
		}
	}

	// ユーザー削除
	@PostMapping("/api/userDelete")
	public String userDelete(@RequestParam("id") int id) throws SQLException {
		String sql = "DELETE FROM users WHERE id = ?";
		try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, id);
			int result = statement.executeUpdate();
			return result == 1 ? "ユーザーを削除しました" : "対象のユーザーが存在しません";

		} catch (SQLException e) {
			if ("23503".equals(e.getSQLState())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "このユーザーにはスキルが登録されています。先にスキルを削除してください。");
			}
			throw e;
		}
	}

	// スキル一覧取得
	@GetMapping("/api/skills")
	public List<Skill> getSkills(
		    @RequestParam(name = "nameRegex", defaultValue = "") String nameRegex,
		    @RequestParam(name = "sortBy", defaultValue = "skillName") String sortBy,
		    @RequestParam(name = "direction", defaultValue = "asc") String direction
		) throws SQLException {
		List<Skill> skills = new ArrayList<>();
		Map<String, String> sortColumns = Map.of("skillName", "s.name", "userName", "u.name");
		String orderColumn = sortColumns.get(sortBy);
		if (orderColumn == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不正なソート項目です");
		}
		if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不正な並び順です");
		}
		String sql = """
				SELECT
				    s.id,
				    s.user_id,
				    s.name AS skill_name,
				    u.name AS user_name
				FROM skills s
				INNER JOIN users u
				    ON s.user_id = u.id
				WHERE ? = '' OR s.name ~ ?
				ORDER BY
				""" + orderColumn + " " + direction.toUpperCase();

		try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, nameRegex);
			statement.setString(2, nameRegex);
			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					skills.add(new Skill(resultSet.getInt("id"), resultSet.getInt("user_id"),
							resultSet.getString("skill_name"), resultSet.getString("user_name")));
				}
			}

		} catch (SQLException e) {
			if ("2201B".equals(e.getSQLState())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "正規表現が正しくありません");
			}
			throw e;
		}

		return skills;
	}

	// スキル登録
	@PostMapping("/api/skillAdd")
	public String skillAdd(@RequestParam("user_id") int userId, @RequestParam("name") String name) throws SQLException {
		String sql = "INSERT INTO skills(user_id, name) VALUES (?, ?)";
		try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, userId);
			statement.setString(2, name);
			int result = statement.executeUpdate();
			return result == 1 ? "スキルを追加しました" : "追加に失敗しました";
		} catch (SQLException e) {
			// 存在しないuser_idを指定した場合
			if ("23503".equals(e.getSQLState())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "指定されたユーザーIDは存在しません");
			}
			throw e;
		}
	}

	// スキル削除
	@PostMapping("/api/skillDelete")
	public String skillDelete(@RequestParam("id") int id) throws SQLException {
		String sql = "DELETE FROM skills WHERE id = ?";
		try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, id);
			int result = statement.executeUpdate();
			return result == 1 ? "スキルを削除しました" : "対象のスキルが存在しません";
		}
	}
}
