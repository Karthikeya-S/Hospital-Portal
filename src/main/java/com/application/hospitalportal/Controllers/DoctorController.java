package com.application.hospitalportal.Controllers;

import com.application.hospitalportal.Models.*;
import com.application.hospitalportal.Repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;

    // -------------------- DOCTOR HOME --------------------
    @GetMapping("/home")
    public String doctorHome(HttpSession session, Model model) {
        Doctor doctor = (Doctor) session.getAttribute("doctor");
        if (doctor == null) return "redirect:/doctor/login";

        List<Appointment> all = appointmentRepository.findByDoctor(doctor);
        List<Appointment> pending = all.stream().filter(a -> "PENDING".equals(a.getStatus())).toList();
        List<Appointment> approved = all.stream().filter(a -> "APPROVED".equals(a.getStatus())).toList();

        model.addAttribute("doctor", doctor);
        model.addAttribute("pendingAppointments", pending);
        model.addAttribute("approvedAppointments", approved);
        return "doctor_home";
    }

    // -------------------- APPROVE APPOINTMENT --------------------
    @GetMapping("/approve/{id}")
    public String approveAppointment(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("doctor") == null) return "redirect:/doctor/login";

        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt == null) return "redirect:/doctor/home";

        appt.setStatus("APPROVED");
        appointmentRepository.save(appt);

        List<Appointment> sameTime = appointmentRepository.findByDoctorAndDateAndTimeSlot(
                appt.getDoctor(), appt.getDate(), appt.getTimeSlot());

        for (Appointment a : sameTime) {
            if (!a.getId().equals(appt.getId())) {
                a.setStatus("REJECTED");
                appointmentRepository.save(a);
            }
        }

        return "redirect:/doctor/home";
    }

    // -------------------- REJECT APPOINTMENT --------------------
    @GetMapping("/reject/{id}")
    public String rejectAppointment(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("doctor") == null) return "redirect:/doctor/login";

        Optional<Appointment> a = appointmentRepository.findById(id);
        a.ifPresent(appt -> {
            appt.setStatus("REJECTED");
            appointmentRepository.save(appt);
        });
        return "redirect:/doctor/home";
    }

    // -------------------- CANCEL APPOINTMENT --------------------
    @GetMapping("/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id, HttpSession session) {
        Doctor doctor = (Doctor) session.getAttribute("doctor");
        if (doctor == null) return "redirect:/doctor/login";

        Optional<Appointment> apptOpt = appointmentRepository.findById(id);
        if (apptOpt.isPresent()) {
            Appointment appt = apptOpt.get();
            // Only allow cancel if this appointment belongs to the doctor
            if (appt.getDoctor().getId().equals(doctor.getId()) &&
                    ("PENDING".equals(appt.getStatus()) || "APPROVED".equals(appt.getStatus()))) {
                appt.setStatus("CANCELLED");
                appointmentRepository.save(appt);
            }
        }
        return "redirect:/doctor/home";
    }

    // -------------------- FILL PRESCRIPTION --------------------
    @GetMapping("/prescription/{appointmentId}")
    public String fillPrescriptionPage(@PathVariable Long appointmentId,
                                       HttpSession session,
                                       Model model) {
        if (session.getAttribute("doctor") == null) return "redirect:/doctor/login";

        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) return "redirect:/doctor/home";

        model.addAttribute("appointment", appointment);
        return "prescription_fill";
    }

    @PostMapping("/prescription/save")
    public String savePrescription(@RequestParam Long appointmentId,
                                   @RequestParam String sugarBeforeFood,
                                   @RequestParam String sugarAfterFood,
                                   @RequestParam String bpLower,
                                   @RequestParam String bpHigher,
                                   @RequestParam String tablets,
                                   HttpSession session) {
        if (session.getAttribute("doctor") == null) return "redirect:/doctor/login";

        Appointment appt = appointmentRepository.findById(appointmentId).orElse(null);
        if (appt == null) return "redirect:/doctor/home";

        // Check if prescription already exists
        Optional<Prescription> existing = prescriptionRepository.findByAppointment(appt);
        Prescription p = existing.orElse(new Prescription());

        p.setAppointment(appt);
        p.setSugarBeforeFood(sugarBeforeFood);
        p.setSugarAfterFood(sugarAfterFood);
        p.setBpLower(bpLower);
        p.setBpHigher(bpHigher);
        p.setTablets(tablets); // JSON string from form

        prescriptionRepository.save(p);

        // Mark the appointment as COMPLETED
        appt.setStatus("COMPLETED");
        appointmentRepository.save(appt);

        return "redirect:/doctor/home";
    }

}
