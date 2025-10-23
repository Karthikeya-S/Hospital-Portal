package com.application.hospitalportal.Controllers;

import com.application.hospitalportal.Models.*;
import com.application.hospitalportal.Repository.*;
import com.application.hospitalportal.Services.PrescriptionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/patient")
public class PatientController {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private PrescriptionService prescriptionService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // -------------------- PATIENT HOME --------------------
    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("patient");
        if (patient == null) return "redirect:/patient/login";

        List<String> upcomingStatuses = List.of("PENDING", "APPROVED");
        List<Appointment> upcomingAppointments = appointmentRepository.findByPatientAndStatusIn(patient, upcomingStatuses);
        System.out.println("Upcoming appointments for patient: ");
        upcomingAppointments.forEach(a -> System.out.println(a.getDate() + " " + a.getStatus()));
        // Completed appointments
        List<Appointment> completedAppointments = appointmentRepository.findByPatientAndStatus(patient, "COMPLETED");
        System.out.println("Completed appointments for patient: ");
        completedAppointments.forEach(a -> System.out.println(a.getDate() + " " + a.getStatus()));

        model.addAttribute("patient", patient);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        model.addAttribute("completedAppointments", completedAppointments);

        return "patient_home";
    }


    // -------------------- CREATE APPOINTMENT --------------------
    @GetMapping("/appointment/create")
    public String createAppointmentPage(HttpSession session, Model model) {
        if (session.getAttribute("patient") == null) return "redirect:/patient/login";

        List<String> specializations = doctorRepository.findAllSpecializations();
        model.addAttribute("specializations", specializations);

        return "appointment_create";
    }

    @PostMapping("/appointment/select")
    public String selectDoctor(@RequestParam String specialization,
                               @RequestParam String date,
                               @RequestParam String time,
                               HttpSession session,
                               Model model) {
        if (session.getAttribute("patient") == null) return "redirect:/patient/login";

        LocalDate d = LocalDate.parse(date);
        LocalTime t = LocalTime.parse(time);
        List<Doctor> doctors = doctorRepository.findBySpecialization(specialization);

        model.addAttribute("doctors", doctors);
        model.addAttribute("date", date);
        model.addAttribute("time", time);

        List<String> specializations = doctorRepository.findAllSpecializations();
        model.addAttribute("specializations", specializations);

        return "appointment_create";
    }

    @PostMapping("/appointment/save")
    public String saveAppointment(@RequestParam Long doctorId,
                                  @RequestParam String date,
                                  @RequestParam String time,
                                  HttpSession session) {
        Patient patient = (Patient) session.getAttribute("patient");
        if (patient == null) return "redirect:/patient/login";

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return "redirect:/patient/appointment/create";

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setDate(LocalDate.parse(date));
        appt.setTimeSlot(LocalTime.parse(time));
        appt.setStatus("PENDING");
        appointmentRepository.save(appt);

        return "redirect:/patient/home";
    }

    // -------------------- CANCEL APPOINTMENT --------------------
    @GetMapping("/appointment/cancel")
    public String cancelPage(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("patient");
        if (patient == null) return "redirect:/patient/login";

        List<Appointment> appointments = appointmentRepository.findByPatient(patient)
                .stream().filter(a -> "APPROVED".equals(a.getStatus())).toList();

        model.addAttribute("appointments", appointments);
        return "appointment_cancel";
    }

    @GetMapping("/appointment/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("patient") == null) return "redirect:/patient/login";

        Optional<Appointment> appt = appointmentRepository.findById(id);
        if (appt.isPresent()) {
            Appointment a = appt.get();
            a.setStatus("CANCELLED");
            appointmentRepository.save(a);
        }
        return "redirect:/patient/home";
    }

    // -------------------- VIEW PRESCRIPTION --------------------
    @GetMapping("/prescription/view/{id}")
    public String viewPrescription(@PathVariable Long id, Model model, HttpSession session) {
        Patient patient = (Patient) session.getAttribute("patient");
        if (patient == null) return "redirect:/patient/login";

        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt == null || !appt.getPatient().getId().equals(patient.getId())) {
            model.addAttribute("message", "Appointment not found!");
            return "prescription_view";
        }

        Optional<Prescription> prescriptionOpt = prescriptionService.getByAppointment(appt);
        if (prescriptionOpt.isPresent()) {
            Prescription prescription = prescriptionOpt.get();
            model.addAttribute("prescription", prescription);

            try {
                List<Map<String, Object>> tabletsList = objectMapper.readValue(
                        prescription.getTablets(),
                        new TypeReference<List<Map<String, Object>>>(){}
                );
                model.addAttribute("tabletsList", tabletsList);
            } catch (Exception e) {
                model.addAttribute("tabletsList", null);
            }
        } else {
            model.addAttribute("prescription", null);
            model.addAttribute("tabletsList", null);
            model.addAttribute("message", "Prescription not ready yet!");
        }

        return "prescription_view";
    }

    // -------------------- PATIENT HISTORY --------------------
    @GetMapping("/history")
    public String patientHistory(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("patient");
        if (patient == null) return "redirect:/patient/login";

        // Fetch completed appointments
        List<Appointment> completedAppointments = appointmentRepository.findByPatientAndStatus(patient, "COMPLETED");

        // Collect data for chart
        List<String> dates = new ArrayList<>();
        List<Double> sugarBefore = new ArrayList<>();
        List<Double> sugarAfter = new ArrayList<>();
        List<Double> bpLower = new ArrayList<>();
        List<Double> bpHigher = new ArrayList<>();

        for (Appointment appt : completedAppointments) {
            Optional<Prescription> prescriptionOpt = prescriptionRepository.findByAppointment(appt);
            if (prescriptionOpt.isPresent()) {
                Prescription p = prescriptionOpt.get();
                dates.add(appt.getDate().toString());

                try {
                    sugarBefore.add(Double.parseDouble(p.getSugarBeforeFood()));
                } catch (Exception e) { sugarBefore.add(0.0); }

                try {
                    sugarAfter.add(Double.parseDouble(p.getSugarAfterFood()));
                } catch (Exception e) { sugarAfter.add(0.0); }

                try {
                    bpLower.add(Double.parseDouble(p.getBpLower()));
                } catch (Exception e) { bpLower.add(0.0); }

                try {
                    bpHigher.add(Double.parseDouble(p.getBpHigher()));
                } catch (Exception e) { bpHigher.add(0.0); }
            }
        }

        model.addAttribute("dates", dates);
        model.addAttribute("sugarBefore", sugarBefore);
        model.addAttribute("sugarAfter", sugarAfter);
        model.addAttribute("bpLower", bpLower);
        model.addAttribute("bpHigher", bpHigher);

        return "patient_history";
    }
    // -------------------- PATIENT LOGOUT --------------------
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";  // redirect to home after logout
    }
}
