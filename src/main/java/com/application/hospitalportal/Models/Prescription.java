package com.application.hospitalportal.Models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Appointment appointment;

    private String sugarBeforeFood;
    private String sugarAfterFood;
    private String bpLower;
    private String bpHigher;

    @Column(columnDefinition = "TEXT") // To allow long JSON
    private String tablets; // JSON string containing array of medicines
}
