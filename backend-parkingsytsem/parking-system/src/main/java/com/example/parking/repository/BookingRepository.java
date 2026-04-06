package com.example.parking.repository;

import com.example.parking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStatus(String status);
    List<Booking> findByPassengerEmailAndStatus(String passengerEmail, String status);
}