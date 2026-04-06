const passengerBtn = document.getElementById("passengerBtn");
const adminBtn = document.getElementById("adminBtn");

if (passengerBtn) {
    passengerBtn.addEventListener("click", function () {
        window.location.href = "passenger-auth.html";
    });
}

if (adminBtn) {
    adminBtn.addEventListener("click", function () {
        window.location.href = "admin-login.html";
    });
}