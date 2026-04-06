const bookingForm = document.getElementById("bookingForm");
const passengerLogoutBtn = document.getElementById("passengerLogoutBtn");
const bookingMessage = document.getElementById("bookingMessage");
const exitMessage = document.getElementById("exitMessage");

function checkPassengerLogin() {
    const loggedIn = sessionStorage.getItem("passengerLoggedIn");
    if (loggedIn !== "true") {
        window.location.href = "passenger-auth.html";
    }
}

function logoutPassenger() {
    sessionStorage.removeItem("passengerLoggedIn");
    sessionStorage.removeItem("passengerEmail");
    window.location.href = "index.html";
}

function setDefaultEntryTime() {
    const entryInput = document.getElementById("entryTime");
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    entryInput.value = now.toISOString().slice(0, 16);
}

function formatDateTime(value) {
    if (!value) return "";
    const date = new Date(value);
    return date.toLocaleString();
}

async function loadSlots() {
    try {
        const response = await fetch("http://localhost:8080/api/slots");
        const slots = await response.json();

        const total = slots.length;
        const available = slots.filter(slot => slot.status === "AVAILABLE").length;
        const booked = slots.filter(slot => slot.status === "BOOKED").length;

        document.getElementById("totalSlots").innerText = total;
        document.getElementById("availableSlots").innerText = available;
        document.getElementById("bookedSlots").innerText = booked;

        renderSlots(slots);
        fillAvailableDropdown(slots);
    } catch (error) {
        console.log("Error loading slots");
    }
}

function renderSlots(slots) {
    const container = document.getElementById("slotsContainer");
    container.innerHTML = "";

    slots.forEach(slot => {
        const card = document.createElement("div");
        card.classList.add("slot-card");

        if (slot.status === "AVAILABLE") {
            card.classList.add("available");
            card.innerHTML = `
                <h3>${slot.slotNumber}</h3>
                <span class="status available-status">Available</span>
            `;
        } else {
            card.classList.add("booked");
            card.innerHTML = `
                <h3>${slot.slotNumber}</h3>
                <span class="status booked-status">Booked</span>
            `;
        }

        container.appendChild(card);
    });
}

function fillAvailableDropdown(slots) {
    const select = document.getElementById("slotSelect");
    select.innerHTML = "";

    const availableSlots = slots.filter(slot => slot.status === "AVAILABLE");

    if (availableSlots.length === 0) {
        const option = document.createElement("option");
        option.value = "";
        option.textContent = "No slots available";
        select.appendChild(option);
        return;
    }

    availableSlots.forEach(slot => {
        const option = document.createElement("option");
        option.value = slot.slotNumber;
        option.textContent = slot.slotNumber;
        select.appendChild(option);
    });
}

async function loadMyBooking() {
    const email = sessionStorage.getItem("passengerEmail");
    const bookingCard = document.getElementById("myBookingCard");

    try {
        const response = await fetch("http://localhost:8080/api/bookings");
        const bookings = await response.json();

        const myBooking = bookings.find(booking => booking.passengerEmail === email);

        if (!myBooking) {
            bookingCard.innerHTML = "No active booking found";
            return;
        }

        let actionButtons = "";

        if (myBooking.paymentStatus === "EXIT_PAYMENT_PENDING") {
            actionButtons = `
                <div class="action-box">
                    <p><strong>Extra Amount Due:</strong> ₹${myBooking.extraAmount}</p>
                    <button class="small-btn pay-btn" onclick="payExit(${myBooking.id})">Pay & Exit</button>
                </div>
            `;
        } else {
            actionButtons = `
                <div class="action-box">
                    <button class="small-btn exit-btn" onclick="requestExit(${myBooking.id})">Exit</button>
                </div>
            `;
        }

        bookingCard.innerHTML = `
            <p><strong>Name:</strong> ${myBooking.passengerName}</p>
            <p><strong>Email:</strong> ${myBooking.passengerEmail}</p>
            <p><strong>Vehicle Number:</strong> ${myBooking.vehicleNumber}</p>
            <p><strong>Slot:</strong> ${myBooking.slotNumber}</p>
            <p><strong>Entry Time:</strong> ${formatDateTime(myBooking.entryTime)}</p>
            <p><strong>Exit Requested Time:</strong> ${formatDateTime(myBooking.requestedExitTime)}</p>
            <p><strong>Booking Amount Paid:</strong> ₹${myBooking.bookingAmount}</p>
            <p><strong>Payment Status:</strong> ${myBooking.paymentStatus}</p>
            ${actionButtons}
        `;
    } catch (error) {
        bookingCard.innerHTML = "Could not load booking";
    }
}

async function bookSlot(event) {
    event.preventDefault();

    const slotNumber = document.getElementById("slotSelect").value;
    const passengerName = document.getElementById("passengerName").value.trim();
    const passengerEmail = document.getElementById("passengerEmail").value.trim();
    const vehicleNumber = document.getElementById("vehicleNumber").value.trim();
    const entryTime = document.getElementById("entryTime").value;

    if (!slotNumber || !passengerName || !passengerEmail || !vehicleNumber || !entryTime) {
        bookingMessage.innerText = "Please fill all booking fields";
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/api/bookings/book", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                passengerName: passengerName,
                passengerEmail: passengerEmail,
                vehicleNumber: vehicleNumber,
                slotNumber: slotNumber,
                entryTime: entryTime
            })
        });

        const result = await response.text();
        bookingMessage.innerText = result;

        if (result.toLowerCase().includes("successfully")) {
            bookingForm.reset();
            document.getElementById("passengerEmail").value = sessionStorage.getItem("passengerEmail") || "";
            setDefaultEntryTime();
            loadSlots();
            loadMyBooking();
        }
    } catch (error) {
        bookingMessage.innerText = "Booking failed. Backend connection error";
    }
}

async function requestExit(bookingId) {
    exitMessage.innerText = "";

    try {
        const response = await fetch(`http://localhost:8080/api/bookings/request-exit/${bookingId}`, {
            method: "POST"
        });

        const result = await response.json();

        if (result.paymentRequired) {
            exitMessage.innerText = `Exit requested. Parked hours: ${result.roundedUpHours}. Extra payment required: ₹${result.amountDue}`;
        } else {
            exitMessage.innerText = result.message;
        }

        loadSlots();
        loadMyBooking();
    } catch (error) {
        exitMessage.innerText = "Could not request exit";
    }
}

async function payExit(bookingId) {
    exitMessage.innerText = "";

    try {
        const response = await fetch(`http://localhost:8080/api/bookings/pay-exit/${bookingId}`, {
            method: "POST"
        });

        const result = await response.text();
        exitMessage.innerText = result;

        loadSlots();
        loadMyBooking();
    } catch (error) {
        exitMessage.innerText = "Payment failed";
    }
}

checkPassengerLogin();

document.getElementById("passengerEmail").value = sessionStorage.getItem("passengerEmail") || "";
setDefaultEntryTime();
loadSlots();
loadMyBooking();

if (bookingForm) {
    bookingForm.addEventListener("submit", bookSlot);
}

if (passengerLogoutBtn) {
    passengerLogoutBtn.addEventListener("click", logoutPassenger);
}

setInterval(function () {
    loadSlots();
    loadMyBooking();
}, 5000);