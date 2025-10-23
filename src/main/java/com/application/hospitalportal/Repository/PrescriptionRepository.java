package com.application.hospitalportal.Repository;

import com.application.hospitalportal.Models.Appointment;
import com.application.hospitalportal.Models.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    // Fetch prescription by appointment
    Optional<Prescription> findByAppointment(Appointment appointment);
}
