package com.clinicconnect.config;

import com.clinicconnect.entity.*;
import com.clinicconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClinicRepository clinicRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private WaitlistRepository waitlistRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) return; // Prevent duplicate initialization

        System.out.println(">>> Initializing ClinicConnect Demo Seed Data...");

        // 1. Create Admin
        User admin = new User("System Admin", "admin@clinicconnect.com", "admin123", "9999988888", Role.ADMIN);
        userRepository.save(admin);

        // 2. Create Patients
        User patient1 = new User("Rahul Verma", "rahul@gmail.com", "patient123", "9876543210", Role.PATIENT);
        User patient2 = new User("Sneha Reddy", "sneha@gmail.com", "patient123", "9876543211", Role.PATIENT);
        userRepository.save(patient1);
        userRepository.save(patient2);

        // 3. Create Clinics
        Clinic clinic1 = new Clinic("Apollo Health Clinic", "12 Park Street", "Mumbai", "022-24901111");
        Clinic clinic2 = new Clinic("Fortis Medical Hub", "45 MG Road", "Bengaluru", "080-41122334");
        Clinic clinic3 = new Clinic("Care Specialty Clinic", "88 Sector 18", "Noida", "0120-2554433");
        clinicRepository.save(clinic1);
        clinicRepository.save(clinic2);
        clinicRepository.save(clinic3);

        // 4. Create Doctors
        User docUser1 = new User("Dr. Rajesh Sharma", "dr.sharma@clinicconnect.com", "doctor123", "9123456780", Role.DOCTOR);
        User docUser2 = new User("Dr. Priya Patel", "dr.patel@clinicconnect.com", "doctor123", "9123456781", Role.DOCTOR);
        User docUser3 = new User("Dr. Ananya Sen", "dr.sen@clinicconnect.com", "doctor123", "9123456782", Role.DOCTOR);
        userRepository.save(docUser1);
        userRepository.save(docUser2);
        userRepository.save(docUser3);

        Doctor doctor1 = new Doctor(docUser1, clinic1, "Cardiology", 800.0, "Senior Cardiologist with 12+ years experience in interventional cardiology.");
        Doctor doctor2 = new Doctor(docUser2, clinic2, "Dermatology", 600.0, "Specialist in clinical dermatology and aesthetic skincare treatments.");
        Doctor doctor3 = new Doctor(docUser3, clinic3, "Pediatrics", 500.0, "Pediatrician specializing in child growth & immunization.");
        doctorRepository.save(doctor1);
        doctorRepository.save(doctor2);
        doctorRepository.save(doctor3);

        // 5. Create Available Slots for Doctor 1 (Dr. Sharma) for Today & Tomorrow
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        Slot slot1 = slotRepository.save(new Slot(doctor1, today, LocalTime.of(10, 0), LocalTime.of(10, 30)));
        Slot slot2 = slotRepository.save(new Slot(doctor1, today, LocalTime.of(10, 30), LocalTime.of(11, 0)));
        Slot slot3 = slotRepository.save(new Slot(doctor1, today, LocalTime.of(11, 0), LocalTime.of(11, 30)));
        Slot slot4 = slotRepository.save(new Slot(doctor1, today, LocalTime.of(11, 30), LocalTime.of(12, 0)));

        slotRepository.save(new Slot(doctor1, tomorrow, LocalTime.of(14, 0), LocalTime.of(14, 30)));
        slotRepository.save(new Slot(doctor1, tomorrow, LocalTime.of(14, 30), LocalTime.of(15, 0)));

        // Slots for Doctor 2 & 3
        slotRepository.save(new Slot(doctor2, today, LocalTime.of(11, 0), LocalTime.of(11, 30)));
        slotRepository.save(new Slot(doctor2, today, LocalTime.of(11, 30), LocalTime.of(12, 0)));
        slotRepository.save(new Slot(doctor3, today, LocalTime.of(15, 0), LocalTime.of(15, 30)));

        // 6. Book an Appointment for Patient 1 with Doctor 1 at 10:30
        slot2.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot2);

        Appointment appointment = new Appointment(patient1, doctor1, slot2, "Experiencing chest tightness.");
        appointmentRepository.save(appointment);

        // 7. Add Patient 2 to Waitlist for Doctor 1
        WaitlistEntry waitlistEntry = new WaitlistEntry(patient2, doctor1, today, slot2);
        waitlistRepository.save(waitlistEntry);

        System.out.println(">>> ClinicConnect Seed Data Initialized Successfully!");
    }
}
