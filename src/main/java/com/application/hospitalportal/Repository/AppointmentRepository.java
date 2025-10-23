package com.application.hospitalportal.Repository;

import com.application.hospitalportal.Models.Appointment;
import com.application.hospitalportal.Models.Doctor;
import com.application.hospitalportal.Models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientAndStatus(Patient patient, String status);
    List<Appointment> findByPatient(Patient patient);
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByPatientAndStatusIn(Patient patient, List<String> statuses);
    List<Appointment> findByDoctorAndDateAndTimeSlot(Doctor doctor, LocalDate date, LocalTime time);
}
