package com.example.parking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String passengerName;
    private String passengerEmail;
    private String vehicleNumber;
    private String slotNumber;

    private LocalDateTime entryTime;
    private LocalDateTime requestedExitTime;

    private Double bookingAmount;
    private Double extraAmount;

    private String paymentStatus; // BOOKED_PAID / EXIT_PAYMENT_PENDING / EXIT_PAID / FREE_EXIT / ADMIN_EXIT
    private String status; // BOOKED / EXITED

    public Booking() {
    }

    public Long getId() {
        return id;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getRequestedExitTime() {
        return requestedExitTime;
    }

    public Double getBookingAmount() {
        return bookingAmount;
    }

    public Double getExtraAmount() {
        return extraAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getStatus() {
        return status;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public void setPassengerEmail(String passengerEmail) {
        this.passengerEmail = passengerEmail;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public void setRequestedExitTime(LocalDateTime requestedExitTime) {
        this.requestedExitTime = requestedExitTime;
    }

    public void setBookingAmount(Double bookingAmount) {
        this.bookingAmount = bookingAmount;
    }

    public void setExtraAmount(Double extraAmount) {
        this.extraAmount = extraAmount;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}