package com.example.parking.controller;

import com.example.parking.dto.BookingRequest;
import com.example.parking.dto.ExitResponseDto;
import com.example.parking.dto.LoginRequest;
import com.example.parking.dto.PassengerRegisterRequest;
import com.example.parking.entity.Booking;
import com.example.parking.entity.History;
import com.example.parking.entity.Slot;
import com.example.parking.service.ParkingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/passenger/register")
    public String registerPassenger(@RequestBody PassengerRegisterRequest request) {
        return parkingService.registerPassenger(request);
    }

    @PostMapping("/passenger/login")
    public String passengerLogin(@RequestBody LoginRequest request) {
        return parkingService.passengerLogin(request);
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestBody LoginRequest request) {
        return parkingService.adminLogin(request);
    }

    @GetMapping("/slots")
    public List<Slot> getAllSlots() {
        return parkingService.getAllSlots();
    }

    @GetMapping("/slots/available")
    public List<Slot> getAvailableSlots() {
        return parkingService.getAvailableSlots();
    }

    @PostMapping("/bookings/book")
    public String bookSlot(@RequestBody BookingRequest request) {
        return parkingService.bookSlot(request);
    }

    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return parkingService.getAllActiveBookings();
    }

    @PostMapping("/bookings/request-exit/{id}")
    public ExitResponseDto requestExit(@PathVariable Long id) {
        return parkingService.requestExit(id);
    }

    @PostMapping("/bookings/pay-exit/{id}")
    public String payExit(@PathVariable Long id) {
        return parkingService.payForExit(id);
    }

    @PutMapping("/bookings/exit/{id}")
    public String adminExitPassenger(@PathVariable Long id,
                                     @RequestParam(defaultValue = "ADMIN_EXIT") String exitType) {
        return parkingService.adminExitPassenger(id, exitType);
    }

    @GetMapping("/history")
    public List<History> getHistory() {
        return parkingService.getHistory();
    }
}