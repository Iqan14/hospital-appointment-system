package service;

import model.Department;
import model.Doctor;
import model.TimeSlot;

/** SRP: searching doctors and checking their availability (Use Case: Search Doctor). */
public class DoctorService {
    private HospitalRepository repo;

    public DoctorService(HospitalRepository repo) {
        this.repo = repo;
    }

    public Doctor[] searchDoctors(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        Doctor[] all = repo.getDoctors();
        int n = 0;
        for (int i = 0; i < all.length; i++) {
            if (matches(all[i], key)) { n++; }
        }
        Doctor[] result = new Doctor[n];
        int k = 0;
        for (int i = 0; i < all.length; i++) {
            if (matches(all[i], key)) { result[k++] = all[i]; }
        }
        return result;
    }

    // overloaded: search inside one department
    public Doctor[] searchDoctors(String keyword, String departmentName) {
        Department d = repo.findDepartmentByName(departmentName);
        if (d == null) {
            return new Doctor[0];
        }
        return d.findBySpecialization(keyword == null ? "" : keyword.trim());
    }

    private boolean matches(Doctor d, String key) {
        return d.getName().toLowerCase().contains(key) || d.getSpecialization().toLowerCase().contains(key);
    }

    public TimeSlot[] checkAvailability(String doctorId, String date) {
        Doctor d = repo.findDoctorById(doctorId);
        if (d == null) {
            return new TimeSlot[0];
        }
        return d.getAvailableSlots(date);
    }

    public String[] getDepartmentNames() {
        Department[] deps = repo.getDepartments();
        String[] names = new String[deps.length];
        for (int i = 0; i < deps.length; i++) {
            names[i] = deps[i].getName();
        }
        return names;
    }

    public Doctor findDoctorByUserId(String userId) {
        return repo.findDoctorByUserId(userId);
    }

    public Doctor[] getAllDoctors() {
        return repo.getDoctors();
    }
}
