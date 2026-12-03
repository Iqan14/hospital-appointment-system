package service;

import model.Appointment;
import model.Department;
import model.Doctor;
import model.Patient;
import model.User;

/** SRP: the only job of this class is to store and find the system data (in memory, in arrays). */
public class HospitalRepository {
    private User[] users = new User[100];
    private int userCount = 0;
    private Patient[] patients = new Patient[100];
    private int patientCount = 0;
    private Doctor[] doctors = new Doctor[50];
    private int doctorCount = 0;
    private Department[] departments = new Department[20];
    private int departmentCount = 0;
    private Appointment[] appointments = new Appointment[300];
    private int appointmentCount = 0;

    // ----- adding -----
    public boolean addUser(User u) {
        if (userCount >= users.length) {
            return false;
        }
        users[userCount++] = u;
        return true;
    }

    public boolean addPatient(Patient p) {
        if (patientCount >= patients.length || !addUser(p)) {
            return false;
        }
        patients[patientCount++] = p;
        return true;
    }

    public boolean addDoctor(Doctor d) {
        if (doctorCount >= doctors.length || !addUser(d)) {
            return false;
        }
        doctors[doctorCount++] = d;
        return true;
    }

    public void addDepartment(Department d) {
        if (departmentCount < departments.length) {
            departments[departmentCount++] = d;
        }
    }

    public boolean addAppointment(Appointment a) {
        if (appointmentCount >= appointments.length) {
            return false;
        }
        appointments[appointmentCount++] = a;
        return true;
    }

    // ----- lists (copies of the used part of each array) -----
    public User[] getUsers() {
        User[] r = new User[userCount];
        for (int i = 0; i < userCount; i++) { r[i] = users[i]; }
        return r;
    }

    public Patient[] getPatients() {
        Patient[] r = new Patient[patientCount];
        for (int i = 0; i < patientCount; i++) { r[i] = patients[i]; }
        return r;
    }

    public Doctor[] getDoctors() {
        Doctor[] r = new Doctor[doctorCount];
        for (int i = 0; i < doctorCount; i++) { r[i] = doctors[i]; }
        return r;
    }

    public Department[] getDepartments() {
        Department[] r = new Department[departmentCount];
        for (int i = 0; i < departmentCount; i++) { r[i] = departments[i]; }
        return r;
    }

    public Appointment[] getAppointments() {
        Appointment[] r = new Appointment[appointmentCount];
        for (int i = 0; i < appointmentCount; i++) { r[i] = appointments[i]; }
        return r;
    }

    // ----- finding -----
    public User findUserByEmail(String email) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getEmail().equalsIgnoreCase(email)) {
                return users[i];
            }
        }
        return null;
    }

    public User findUserById(String userId) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUserId().equalsIgnoreCase(userId)) {
                return users[i];
            }
        }
        return null;
    }

    public Patient findPatientById(String patientId) {
        for (int i = 0; i < patientCount; i++) {
            if (patients[i].getUserId().equalsIgnoreCase(patientId)) {
                return patients[i];
            }
        }
        return null;
    }

    public Doctor findDoctorById(String doctorId) {
        for (int i = 0; i < doctorCount; i++) {
            if (doctors[i].getDoctorId().equalsIgnoreCase(doctorId)) {
                return doctors[i];
            }
        }
        return null;
    }

    public Doctor findDoctorByUserId(String userId) {
        for (int i = 0; i < doctorCount; i++) {
            if (doctors[i].getUserId().equalsIgnoreCase(userId)) {
                return doctors[i];
            }
        }
        return null;
    }

    public Department findDepartmentByName(String name) {
        for (int i = 0; i < departmentCount; i++) {
            if (departments[i].getName().equalsIgnoreCase(name)) {
                return departments[i];
            }
        }
        return null;
    }

    public Appointment findAppointmentById(String id) {
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getAppointmentId().equalsIgnoreCase(id)) {
                return appointments[i];
            }
        }
        return null;
    }

    public Appointment[] getAppointmentsOfPatient(String patientId) {
        int n = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getPatient().getUserId().equalsIgnoreCase(patientId)) { n++; }
        }
        Appointment[] r = new Appointment[n];
        int k = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getPatient().getUserId().equalsIgnoreCase(patientId)) { r[k++] = appointments[i]; }
        }
        return r;
    }

    // ----- id generators -----
    public String nextAppointmentId() { return "A" + (appointmentCount + 1); }

    public String nextPatientId() { return "P" + (patientCount + 1); }

    public String nextPatientNo() { return "PT-" + (1001 + patientCount); }
}
