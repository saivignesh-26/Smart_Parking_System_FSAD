const showRegisterBtn = document.getElementById("showRegisterBtn");
const showLoginBtn = document.getElementById("showLoginBtn");
const registerSection = document.getElementById("registerSection");
const loginSection = document.getElementById("loginSection");
const closeRegisterBtn = document.getElementById("closeRegisterBtn");
const closeLoginBtn = document.getElementById("closeLoginBtn");
const registerBtn = document.getElementById("registerBtn");
const loginBtn = document.getElementById("loginBtn");
const passengerBackBtn = document.getElementById("passengerBackBtn");
const registerMessage = document.getElementById("registerMessage");
const loginMessage = document.getElementById("loginMessage");

function openRegisterSection() {
    registerSection.classList.remove("hidden-box");
    loginSection.classList.add("hidden-box");
    registerMessage.innerText = "";
    loginMessage.innerText = "";
}

function openLoginSection() {
    loginSection.classList.remove("hidden-box");
    registerSection.classList.add("hidden-box");
    registerMessage.innerText = "";
    loginMessage.innerText = "";
}

function closeRegisterSection() {
    registerSection.classList.add("hidden-box");
    registerMessage.innerText = "";
}

function closeLoginSection() {
    loginSection.classList.add("hidden-box");
    loginMessage.innerText = "";
}

async function registerPassenger() {
    const name = document.getElementById("registerName").value.trim();
    const phone = document.getElementById("registerPhone").value.trim();
    const email = document.getElementById("registerEmail").value.trim();
    const password = document.getElementById("registerPassword").value.trim();

    if (!name || !phone || !email || !password) {
        registerMessage.innerText = "Please fill all register fields";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/passenger/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                name: name,
                phone: phone,
                email: email,
                password: password
            })
        });

        const result = await response.text();
        registerMessage.innerText = result;

        if (result.toLowerCase().includes("successfully")) {
            document.getElementById("registerName").value = "";
            document.getElementById("registerPhone").value = "";
            document.getElementById("registerEmail").value = "";
            document.getElementById("registerPassword").value = "";
        }
    } catch (error) {
        registerMessage.innerText = "Backend connection error";
    }
}

async function loginPassenger() {
    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value.trim();

    if (!email || !password) {
        loginMessage.innerText = "Please fill login fields";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/passenger/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const result = await response.text();
        loginMessage.innerText = result;

        if (result.toLowerCase().includes("successful")) {
            sessionStorage.setItem("passengerEmail", email);
            sessionStorage.setItem("passengerLoggedIn", "true");
            window.location.href = "passenger-dashboard.html";
        }
    } catch (error) {
        loginMessage.innerText = "Backend connection error";
    }
}

if (showRegisterBtn) {
    showRegisterBtn.addEventListener("click", openRegisterSection);
}

if (showLoginBtn) {
    showLoginBtn.addEventListener("click", openLoginSection);
}

if (closeRegisterBtn) {
    closeRegisterBtn.addEventListener("click", closeRegisterSection);
}

if (closeLoginBtn) {
    closeLoginBtn.addEventListener("click", closeLoginSection);
}

if (registerBtn) {
    registerBtn.addEventListener("click", registerPassenger);
}

if (loginBtn) {
    loginBtn.addEventListener("click", loginPassenger);
}

if (passengerBackBtn) {
    passengerBackBtn.addEventListener("click", function () {
        window.location.href = "index.html";
    });
}