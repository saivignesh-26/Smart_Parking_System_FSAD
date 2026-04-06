package com.example.parking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "slots")
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String slotNumber;

    private String status; // AVAILABLE / BOOKED

    public Slot() {
    }

    public Slot(String slotNumber, String status) {
        this.slotNumber = slotNumber;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}