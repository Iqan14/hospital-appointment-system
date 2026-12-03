package service;

import model.Administrator;
import model.Appointment;
import model.Department;
import model.Doctor;
import model.Patient;
import model.Receptionist;
import model.TimeSlot;

/** SRP: creates the demo records (in Assignment 4 this was part of Main). */
public class SampleData {

    public static void load(HospitalRepository repo) {
        Department cardio = new Department("DEP1", "Cardiology", "Block A", "051-111");
        Department derma = new Department("DEP2", "Dermatology", "Block B", "051-222");
        Department paeds = new Department("DEP3", "Pediatrics", "Block C", "051-333");

        Doctor hina = new Doctor("U-D1", "Hina Malik", "hina@hospital.pk", "03001234501", "doc123",
                                 "D1", "Cardiology", "MBBS, FCPS", 2000.0);
        Doctor omar = new Doctor("U-D2", "Omar Siddiqui", "omar@hospital.pk", "03001234502", "doc123",
                                 "D2", "Dermatology", "MBBS, MD", 1500.0);
        Doctor sara = new Doctor("U-D3", "Sara Qureshi", "sara@hospital.pk", "03001234503", "doc123",
                                 "D3", "Pediatrics", "MBBS, DCH", 1800.0);
        cardio.addDoctor(hina);
        derma.addDoctor(omar);
        paeds.addDoctor(sara);
        repo.addDepartment(cardio);
        repo.addDepartment(derma);
        repo.addDepartment(paeds);
        repo.addDoctor(hina);
        repo.addDoctor(omar);
        repo.addDoctor(sara);

        Patient ali = new Patient("P1", "Ali Khan", "ali@mail.com", "03211234567", "ali123",
                                  "PT-1001", "1998-05-14", 'M', "Peshawar");
        Patient zainab = new Patient("P2", "Zainab Raza", "zainab@mail.com", "03007654321", "zain123",
                                     "PT-1002", "2001-09-02", 'F', "Islamabad");
        repo.addPatient(ali);
        repo.addPatient(zainab);

        repo.addUser(new Receptionist("U-R1", "Bilal Ahmed", "bilal@hospital.pk", "03331234567", "rec123",
                                      "E-01", "2", "Morning", "2024-01-10"));
        repo.addUser(new Administrator("U-A1", "Nida Farooq", "nida@hospital.pk", "03451234567", "admin123",
                                       "AD-1", "Hospital Administrator", 3));

        // five appointments with different statuses
        add(repo, "A1", ali, hina, "D1-S6", "Chest pain checkup", Appointment.CONFIRMED);
        add(repo, "A2", ali, omar, "D2-S1", "Skin rash", Appointment.CONFIRMED);      // 1 hour away
        Appointment done = add(repo, "A3", zainab, sara, "D3-S2", "Child fever", Appointment.COMPLETED);
        done.recordNote("N1", "Prescribed rest and fluids. Review after one week.");
        add(repo, "A4", zainab, hina, "D1-S9", "Blood pressure review", Appointment.CANCELLED);
        add(repo, "A5", zainab, omar, "D2-S6", "Skin allergy", Appointment.CONFIRMED);
    }

    private static Appointment add(HospitalRepository repo, String id, Patient p, Doctor d,
                                   String slotId, String reason, String status) {
        TimeSlot slot = d.getSchedule().findSlot(slotId);
        slot.book();
        Appointment a = new Appointment(id, p, d, slot, reason);
        if (status.equals(Appointment.CANCELLED)) {
            a.cancel();                  // releases the slot again
        } else if (status.equals(Appointment.COMPLETED)) {
            a.markCompleted();
        }
        repo.addAppointment(a);
        return a;
    }
}
