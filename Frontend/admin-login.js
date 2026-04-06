const adminLoginBtn = document.getElementById("adminLoginBtn");
const adminBackBtn = document.getElementById("adminBackBtn");
const adminMessage = document.getElementById("adminMessage");

async function adminLogin() {
    const username = document.getElementById("adminUsername").value.trim();
    const password = document.getElementById("adminPassword").value.trim();

    if (!username || !password) {
        adminMessage.innerText = "Please enter username and password";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/admin/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                username: username,
                password: password
            })
        });

        const result = await response.text();
        adminMessage.innerText = result;

        if (result.toLowerCase().includes("successful")) {
            sessionStorage.setItem("adminLoggedIn", "true");
            window.location.href = "admin-dashboard.html";
        }
    } catch (error) {
        adminMessage.innerText = "Backend connection error";
    }
}

if (adminLoginBtn) {
    adminLoginBtn.addEventListener("click", adminLogin);
}

if (adminBackBtn) {
    adminBackBtn.addEventListener("click", function () {
        window.location.href = "index.html";
    });
}