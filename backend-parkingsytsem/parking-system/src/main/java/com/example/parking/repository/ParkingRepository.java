package com.example.parking.repository;

import com.example.parking.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingRepository extends JpaRepository<Slot, Long> {
    Optional<Slot> findBySlotNumber(String slotNumber);
    List<Slot> findByStatus(String status);
}