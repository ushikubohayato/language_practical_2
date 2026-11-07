// 名前の登録
const nameButton = document.getElementById("nameButton");

nameButton.addEventListener("click", () => {
    const name = document.getElementById("name").value;

    document.getElementById("nameResult").textContent =
        name.trim() === "" ? "未登録" : name;
});


// 詳細の登録
const descriptionButton = document.getElementById("descriptionButton");

descriptionButton.addEventListener("click", () => {
    const description = document.getElementById("description").value;

    document.getElementById("descriptionResult").textContent =
        description.trim() === "" ? "未登録" : description;
});


// 性別の登録
const genderButton = document.getElementById("genderButton");

genderButton.addEventListener("click", () => {
    const gender = document.querySelector('input[name="gender"]:checked');

    document.getElementById("genderResult").textContent =
        gender ? gender.value : "未登録";
});


// 趣味の登録
const hobbyButton = document.getElementById("hobbyButton");

hobbyButton.addEventListener("click", () => {
    const hobbies = document.querySelectorAll('input[name="hobby"]:checked');

    const hobbyList = Array.from(hobbies).map(hobby => hobby.value);

    document.getElementById("hobbyResult").textContent =
        hobbyList.length > 0 ? hobbyList.join("、") : "未登録";
});


// 職業の登録
const jobButton = document.getElementById("jobButton");

jobButton.addEventListener("click", () => {
    const job = document.getElementById("job").value;

    document.getElementById("jobResult").textContent =
        job === "" ? "未登録" : job;
});