// ================================
// Secure Crypto Steganography
// ================================

function showMessage(message) {
    alert(message);
}


// ================================
// IMAGE MODULE
// ================================

async function imageEncrypt() {

    const imageFile =
        document.getElementById("imageFile").files[0];

    const message =
        document.getElementById("message").value;

    const password =
        document.getElementById("password").value;

    if (!imageFile) {
        alert("Please select an image.");
        return;
    }

    if (message.trim() === "") {
        alert("Please enter a secret message.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", imageFile);
    formData.append("message", message);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/image/upload",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Image encryption response:", result);

        alert(result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}


async function imageDecrypt() {

    const imageFile =
        document.getElementById("imageFile").files[0];

    const password =
        document.getElementById("password").value;

    if (!imageFile) {
        alert("Please select the encrypted image.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", imageFile);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/image/extract",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Image extraction response:", result);

        document.getElementById("message").value = result;

        alert("Backend Response:\n\n" + result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}


// ================================
// AUDIO MODULE
// ================================

async function audioEncrypt() {

    const audioFile =
        document.getElementById("audioFile").files[0];

    const message =
        document.getElementById("audioMessage").value;

    const password =
        document.getElementById("audioPassword").value;

    if (!audioFile) {
        alert("Please select a WAV audio file.");
        return;
    }

    if (message.trim() === "") {
        alert("Please enter a secret message.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter a password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", audioFile);
    formData.append("message", message);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/audio/upload",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Audio encryption response:", result);

        alert(result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}


async function audioDecrypt() {

    const audioFile =
        document.getElementById("audioFile").files[0];

    const password =
        document.getElementById("audioPassword").value;

    if (!audioFile) {
        alert("Please select the encrypted WAV file.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter a password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", audioFile);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/audio/extract",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Audio extraction response:", result);

        document.getElementById("audioMessage").value = result;

        alert("Secret Message:\n\n" + result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}


// ================================
// VIDEO MODULE
// ================================

async function videoEncrypt() {

    const videoFile =
        document.getElementById("videoFile").files[0];

    const message =
        document.getElementById("videoMessage").value;

    const password =
        document.getElementById("videoPassword").value;

    if (!videoFile) {
        alert("Please select a video file.");
        return;
    }

    if (message.trim() === "") {
        alert("Please enter a secret message.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter a password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", videoFile);
    formData.append("message", message);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/video/upload",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Video encryption response:", result);

        alert(result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}


async function videoDecrypt() {

    const videoFile =
        document.getElementById("videoFile").files[0];

    const password =
        document.getElementById("videoPassword").value;

    if (!videoFile) {
        alert("Please select the encrypted video.");
        return;
    }

    if (password.trim() === "") {
        alert("Please enter a password.");
        return;
    }

    const formData = new FormData();

    formData.append("file", videoFile);
    formData.append("password", password);

    try {

        const response = await fetch(
            "http://localhost:8081/video/extract",
            {
                method: "POST",
                body: formData
            }
        );

        const result = await response.text();

        console.log("Video extraction response:", result);

        document.getElementById("videoMessage").value = result;

        alert("Secret Message:\n\n" + result);

    } catch (error) {

        console.error(error);
        alert("Unable to connect to backend.");
    }
}