package com.example.parking;

import com.example.parking.entity.Admin;
import com.example.parking.entity.Slot;
import com.example.parking.repository.AdminRepository;
import com.example.parking.repository.ParkingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ParkingRepository parkingRepository;
    private final AdminRepository adminRepository;

    public DataLoader(ParkingRepository parkingRepository, AdminRepository adminRepository) {
        this.parkingRepository = parkingRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.findByUsername("admin").isEmpty()) {
            adminRepository.save(new Admin("admin", "admin123"));
        }

        String[] slots = {"A1", "A2", "A3", "A4", "A5", "B1", "B2", "B3", "B4", "B5"};

        for (String slotNumber : slots) {
            if (parkingRepository.findBySlotNumber(slotNumber).isEmpty()) {
                parkingRepository.save(new Slot(slotNumber, "AVAILABLE"));
            }
        }
    }
}