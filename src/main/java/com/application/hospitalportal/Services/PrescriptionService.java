package com.application.hospitalportal.Services;

import com.application.hospitalportal.Models.Appointment;
import com.application.hospitalportal.Models.Prescription;
import com.application.hospitalportal.Repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public Prescription save(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    public Optional<Prescription> getById(Long id) {
        return prescriptionRepository.findById(id);
    }

    public Optional<Prescription> getByAppointment(Appointment appointment) {
        return prescriptionRepository.findByAppointment(appointment);
    }
}
