package com.example.parking.service;

import com.example.parking.dto.BookingRequest;
import com.example.parking.dto.ExitResponseDto;
import com.example.parking.dto.LoginRequest;
import com.example.parking.dto.PassengerRegisterRequest;
import com.example.parking.entity.Admin;
import com.example.parking.entity.Booking;
import com.example.parking.entity.History;
import com.example.parking.entity.Passenger;
import com.example.parking.entity.Slot;
import com.example.parking.repository.AdminRepository;
import com.example.parking.repository.BookingRepository;
import com.example.parking.repository.HistoryRepository;
import com.example.parking.repository.ParkingRepository;
import com.example.parking.repository.PassengerRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParkingService {

    private final ParkingRepository parkingRepository;
    private final PassengerRepository passengerRepository;
    private final AdminRepository adminRepository;
    private final BookingRepository bookingRepository;
    private final HistoryRepository historyRepository;

    public ParkingService(ParkingRepository parkingRepository,
                          PassengerRepository passengerRepository,
                          AdminRepository adminRepository,
                          BookingRepository bookingRepository,
                          HistoryRepository historyRepository) {
        this.parkingRepository = parkingRepository;
        this.passengerRepository = passengerRepository;
        this.adminRepository = adminRepository;
        this.bookingRepository = bookingRepository;
        this.historyRepository = historyRepository;
    }

    public String registerPassenger(PassengerRegisterRequest request) {
        if (passengerRepository.existsByEmail(request.getEmail())) {
            return "Passenger already registered";
        }

        Passenger passenger = new Passenger(
                request.getName(),
                request.getPhone(),
                request.getEmail(),
                request.getPassword()
        );

        passengerRepository.save(passenger);
        return "Passenger registered successfully";
    }

    public String passengerLogin(LoginRequest request) {
        Passenger passenger = passengerRepository.findByEmail(request.getEmail()).orElse(null);

        if (passenger == null) {
            return "Passenger not found";
        }

        if (!passenger.getPassword().equals(request.getPassword())) {
            return "Invalid password";
        }

        return "Passenger login successful";
    }

    public String adminLogin(LoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername()).orElse(null);

        if (admin == null) {
            return "Admin not found";
        }

        if (!admin.getPassword().equals(request.getPassword())) {
            return "Invalid password";
        }

        return "Admin login successful";
    }

    public List<Slot> getAllSlots() {
        return parkingRepository.findAll();
    }

    public List<Slot> getAvailableSlots() {
        return parkingRepository.findByStatus("AVAILABLE");
    }

    public List<Booking> getAllActiveBookings() {
        return bookingRepository.findByStatus("BOOKED");
    }

    public List<History> getHistory() {
        return historyRepository.findAll();
    }

    public String bookSlot(BookingRequest request) {
        Slot slot = parkingRepository.findBySlotNumber(request.getSlotNumber()).orElse(null);

        if (slot == null) {
            return "Slot not found";
        }

        if (!"AVAILABLE".equalsIgnoreCase(slot.getStatus())) {
            return "Slot already booked";
        }

        if (request.getEntryTime() == null) {
            return "Entry time is required";
        }

        if (request.getEntryTime().isAfter(LocalDateTime.now())) {
            return "Entry time cannot be in the future";
        }

        List<Booking> existingBookings = bookingRepository.findByPassengerEmailAndStatus(request.getPassengerEmail(), "BOOKED");
        if (!existingBookings.isEmpty()) {
            return "Passenger already has an active booking";
        }

        Booking booking = new Booking();
        booking.setPassengerName(request.getPassengerName());
        booking.setPassengerEmail(request.getPassengerEmail());
        booking.setVehicleNumber(request.getVehicleNumber());
        booking.setSlotNumber(request.getSlotNumber());
        booking.setEntryTime(request.getEntryTime());
        booking.setRequestedExitTime(null);
        booking.setBookingAmount(50.0);
        booking.setExtraAmount(0.0);
        booking.setPaymentStatus("BOOKED_PAID");
        booking.setStatus("BOOKED");

        bookingRepository.save(booking);

        slot.setStatus("BOOKED");
        parkingRepository.save(slot);

        return "Slot booked successfully. Booking payment ₹50 received.";
    }

    public ExitResponseDto requestExit(Long bookingId) {
        ExitResponseDto response = new ExitResponseDto();

        Booking booking = bookingRepository.findById(bookingId).orElse(null);

        if (booking == null) {
            response.setMessage("Booking not found");
            return response;
        }

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            response.setMessage("Booking is not active");
            return response;
        }

        LocalDateTime now = LocalDateTime.now();

        long minutes = Duration.between(booking.getEntryTime(), now).toMinutes();
        if (minutes < 0) {
            response.setMessage("Invalid booking time");
            return response;
        }

        long roundedUpHours = (long) Math.ceil(minutes / 60.0);
        if (roundedUpHours == 0) {
            roundedUpHours = 1;
        }

        double amountDue = 0.0;

        response.setBookingId(booking.getId());
        response.setPassengerName(booking.getPassengerName());
        response.setSlotNumber(booking.getSlotNumber());
        response.setRoundedUpHours(roundedUpHours);

        if (roundedUpHours > 1) {
            amountDue = roundedUpHours * 2.0;

            booking.setRequestedExitTime(now);
            booking.setExtraAmount(amountDue);
            booking.setPaymentStatus("EXIT_PAYMENT_PENDING");
            bookingRepository.save(booking);

            response.setAmountDue(amountDue);
            response.setPaymentRequired(true);
            response.setMessage("Extra payment required before exit. Please pay ₹" + amountDue);
            return response;
        }

        booking.setRequestedExitTime(now);
        booking.setExtraAmount(0.0);
        booking.setPaymentStatus("FREE_EXIT");
        bookingRepository.save(booking);

        finalizeExit(booking, now, "FREE_EXIT", 0.0);

        response.setAmountDue(0.0);
        response.setPaymentRequired(false);
        response.setMessage("No extra payment needed. Slot released successfully.");
        return response;
    }

    public String payForExit(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);

        if (booking == null) {
            return "Booking not found";
        }

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            return "Booking is not active";
        }

        if (!"EXIT_PAYMENT_PENDING".equalsIgnoreCase(booking.getPaymentStatus())) {
            return "No pending exit payment for this booking";
        }

        LocalDateTime actualExitTime = booking.getRequestedExitTime() != null
                ? booking.getRequestedExitTime()
                : LocalDateTime.now();

        booking.setPaymentStatus("EXIT_PAID");
        bookingRepository.save(booking);

        finalizeExit(booking, actualExitTime, "PAID_EXIT", booking.getExtraAmount());

        return "Payment successful. Acknowledgement: PAID. Slot is now free.";
    }

    public String adminExitPassenger(Long bookingId, String exitType) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);

        if (booking == null) {
            return "Booking not found";
        }

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            return "Booking is not active";
        }

        booking.setPaymentStatus("ADMIN_EXIT");
        booking.setRequestedExitTime(LocalDateTime.now());
        bookingRepository.save(booking);

        finalizeExit(booking, LocalDateTime.now(), exitType, 0.0);

        return "Admin exit completed successfully";
    }

    private void finalizeExit(Booking booking, LocalDateTime exitTime, String exitType, Double extraPaid) {
        booking.setStatus("EXITED");
        booking.setRequestedExitTime(exitTime);
        bookingRepository.save(booking);

        Slot slot = parkingRepository.findBySlotNumber(booking.getSlotNumber()).orElse(null);
        if (slot != null) {
            slot.setStatus("AVAILABLE");
            parkingRepository.save(slot);
        }

        History history = new History();
        history.setPassengerName(booking.getPassengerName());
        history.setPassengerEmail(booking.getPassengerEmail());
        history.setVehicleNumber(booking.getVehicleNumber());
        history.setSlotNumber(booking.getSlotNumber());
        history.setEntryTime(booking.getEntryTime());
        history.setExitTime(exitTime);
        history.setExitType(exitType);
        history.setTotalPaid(booking.getBookingAmount() + extraPaid);

        historyRepository.save(history);
    }
}