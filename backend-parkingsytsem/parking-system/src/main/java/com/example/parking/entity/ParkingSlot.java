package com.example.parking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_slot")
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "slot_number", nullable = false)
    private String slotNumber;

    @Column(name = "is_booked")
    private boolean isBooked;

    @Column(name = "entry_time")
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    public ParkingSlot() {}

    // Getters
    public int getId() { return id; }
    public String getSlotNumber() { return slotNumber; }
    public boolean isBooked() { return isBooked; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }
    public void setBooked(boolean booked) { isBooked = booked; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }
}