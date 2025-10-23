package com.application.hospitalportal.Controllers;

import com.application.hospitalportal.Models.Patient;
import com.application.hospitalportal.Models.Doctor;
import com.application.hospitalportal.Repository.PatientRepository;
import com.application.hospitalportal.Repository.DoctorRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    // -------------------- HOME PAGE --------------------
    @GetMapping("/")
    public String showHome() {
        return "home";
    }

    // -------------------- PATIENT REGISTRATION --------------------
    @GetMapping("/patient/register")
    public String showPatientRegister() {
        return "patient_register";
    }

    @PostMapping("/patient/register")
    public String registerPatient(@ModelAttribute Patient patient) {
        patientRepository.save(patient);
        return "redirect:/";  // redirect to home after registration
    }

    // -------------------- DOCTOR REGISTRATION --------------------
    @GetMapping("/doctor/register")
    public String showDoctorRegister() {
        return "doctor_register";
    }

    @PostMapping("/doctor/register")
    public String registerDoctor(@ModelAttribute Doctor doctor) {
        doctorRepository.save(doctor);
        return "redirect:/";  // redirect to home after registration
    }

    // -------------------- PATIENT LOGIN --------------------
    @GetMapping("/patient/login")
    public String showPatientLogin() {
        return "patient_login";
    }

    @PostMapping("/patient/login")
    public String loginPatient(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session) {
        Optional<Patient> patient = patientRepository.findByEmailAndPassword(email, password);
        if (patient.isPresent()) {
            session.setAttribute("patient", patient.get());
            return "redirect:/patient/home";
        }
        return "redirect:/patient/login?error=true";
    }

    // -------------------- DOCTOR LOGIN --------------------
    @GetMapping("/doctor/login")
    public String showDoctorLogin() {
        return "doctor_login";
    }

    @PostMapping("/doctor/login")
    public String loginDoctor(@RequestParam String email,
                              @RequestParam String password,
                              HttpSession session) {
        Optional<Doctor> doctor = doctorRepository.findByEmailAndPassword(email, password);
        if (doctor.isPresent()) {
            session.setAttribute("doctor", doctor.get());
            return "redirect:/doctor/home";
        }
        return "redirect:/doctor/login?error=true";
    }

    // -------------------- DOCTOR LOGOUT --------------------
    @GetMapping("/doctor/logout")
    public String logoutDoctor(HttpSession session) {
        session.invalidate();
        return "redirect:/";  // redirect to home after logout
    }
}

