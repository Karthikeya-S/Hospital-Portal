package com.application.hospitalportal.Services;

import com.application.hospitalportal.Models.Appointment;
import com.application.hospitalportal.Models.Doctor;
import com.application.hospitalportal.Repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<Appointment> getAppointmentsByDoctor(Doctor doctor) {
        return appointmentRepository.findByDoctor(doctor);
    }

    public boolean isSlotAvailable(Doctor doctor, LocalDate date, LocalTime time) {
        return appointmentRepository.findByDoctorAndDateAndTimeSlot(doctor, date, time).isEmpty();
    }

    public Appointment save(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
}
