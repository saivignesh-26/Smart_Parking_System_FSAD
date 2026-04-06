const adminLogoutBtn = document.getElementById("adminLogoutBtn");

function checkAdminLogin() {
    const loggedIn = sessionStorage.getItem("adminLoggedIn");
    if (loggedIn !== "true") {
        window.location.href = "admin-login.html";
    }
}

function logoutAdmin() {
    sessionStorage.removeItem("adminLoggedIn");
    window.location.href = "index.html";
}

function formatDateTime(value) {
    if (!value) return "";
    const date = new Date(value);
    return date.toLocaleString();
}

async function loadAdminSlots() {
    try {
        const response = await fetch("http://localhost:8080/api/slots");
        const slots = await response.json();

        const total = slots.length;
        const available = slots.filter(slot => slot.status === "AVAILABLE").length;
        const booked = slots.filter(slot => slot.status === "BOOKED").length;

        document.getElementById("adminTotalSlots").innerText = total;
        document.getElementById("adminAvailableSlots").innerText = available;
        document.getElementById("adminBookedSlots").innerText = booked;

        if (available === 0) {
            document.getElementById("parkingStatusText").innerText = "Parking is FULL";
        } else {
            document.getElementById("parkingStatusText").innerText = "Parking is NOT full";
        }
    } catch (error) {
        document.getElementById("parkingStatusText").innerText = "Could not load parking status";
    }
}

async function loadBookings() {
    const container = document.getElementById("bookingsTableContainer");

    try {
        const response = await fetch("http://localhost:8080/api/bookings");
        const bookings = await response.json();

        if (bookings.length === 0) {
            container.innerHTML = "No active bookings";
            return;
        }

        let html = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Passenger</th>
                        <th>Email</th>
                        <th>Vehicle</th>
                        <th>Slot</th>
                        <th>Entry Time</th>
                        <th>Exit Request Time</th>
                        <th>Booking Paid</th>
                        <th>Extra Due</th>
                        <th>Payment Status</th>
                        <th>Status</th>
                        <th>Admin Exit</th>
                        <th>Admin Early Exit</th>
                    </tr>
                </thead>
                <tbody>
        `;

        bookings.forEach(booking => {
            html += `
                <tr>
                    <td>${booking.id}</td>
                    <td>${booking.passengerName}</td>
                    <td>${booking.passengerEmail}</td>
                    <td>${booking.vehicleNumber}</td>
                    <td>${booking.slotNumber}</td>
                    <td>${formatDateTime(booking.entryTime)}</td>
                    <td>${formatDateTime(booking.requestedExitTime)}</td>
                    <td>₹${booking.bookingAmount}</td>
                    <td>₹${booking.extraAmount}</td>
                    <td>${booking.paymentStatus}</td>
                    <td>${booking.status}</td>
                    <td><button class="small-btn" onclick="adminExitPassenger(${booking.id}, 'ADMIN_EXIT')">Exit</button></td>
                    <td><button class="small-btn danger-btn" onclick="adminExitPassenger(${booking.id}, 'ADMIN_EARLY_EXIT')">Early Exit</button></td>
                </tr>
            `;
        });

        html += `</tbody></table>`;
        container.innerHTML = html;
    } catch (error) {
        container.innerHTML = "Could not load bookings";
    }
}

async function loadHistory() {
    const container = document.getElementById("historyTableContainer");

    try {
        const response = await fetch("http://localhost:8080/api/history");
        const history = await response.json();

        if (history.length === 0) {
            container.innerHTML = "No history available";
            return;
        }

        let html = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Passenger</th>
                        <th>Email</th>
                        <th>Vehicle</th>
                        <th>Slot</th>
                        <th>Entry Time</th>
                        <th>Exit Time</th>
                        <th>Exit Type</th>
                        <th>Total Paid</th>
                    </tr>
                </thead>
                <tbody>
        `;

        history.forEach(item => {
            html += `
                <tr>
                    <td>${item.id}</td>
                    <td>${item.passengerName}</td>
                    <td>${item.passengerEmail}</td>
                    <td>${item.vehicleNumber}</td>
                    <td>${item.slotNumber}</td>
                    <td>${formatDateTime(item.entryTime)}</td>
                    <td>${formatDateTime(item.exitTime)}</td>
                    <td>${item.exitType}</td>
                    <td>₹${item.totalPaid}</td>
                </tr>
            `;
        });

        html += `</tbody></table>`;
        container.innerHTML = html;
    } catch (error) {
        container.innerHTML = "Could not load history";
    }
}

async function adminExitPassenger(id, exitType) {
    try {
        const response = await fetch(`http://localhost:8080/api/bookings/exit/${id}?exitType=${exitType}`, {
            method: "PUT"
        });

        const result = await response.text();
        alert(result);

        loadAdminSlots();
        loadBookings();
        loadHistory();
    } catch (error) {
        alert("Could not update exit");
    }
}

checkAdminLogin();
loadAdminSlots();
loadBookings();
loadHistory();

if (adminLogoutBtn) {
    adminLogoutBtn.addEventListener("click", logoutAdmin);
}

setInterval(function () {
    loadAdminSlots();
    loadBookings();
    loadHistory();
}, 5000);