package model;

/** Department groups doctors (aggregation) (Assignment 3: Department). */
public class Department {
    private String departmentId;
    private String name;
    private String location;
    private String contactNo;
    private Doctor[] doctors = new Doctor[10];   // array of Doctor objects
    private int doctorCount = 0;

    public Department(String departmentId, String name, String location, String contactNo) {
        this.departmentId = departmentId;
        this.name = name;
        this.location = location;
        this.contactNo = contactNo;
    }

    public Department(String departmentId, String name) {
        this(departmentId, name, "Main building", "not given");
    }

    public void addDoctor(Doctor d) {
        if (d != null && doctorCount < doctors.length) {
            doctors[doctorCount] = d;
            doctorCount++;
        }
    }

    public Doctor[] getDoctors() {
        Doctor[] result = new Doctor[doctorCount];
        for (int i = 0; i < doctorCount; i++) {
            result[i] = doctors[i];
        }
        return result;
    }

    public Doctor[] findBySpecialization(String spec) {
        int matches = 0;
        for (int i = 0; i < doctorCount; i++) {
            if (doctors[i].getSpecialization().toLowerCase().contains(spec.toLowerCase())) {
                matches++;
            }
        }
        Doctor[] result = new Doctor[matches];
        int k = 0;
        for (int i = 0; i < doctorCount; i++) {
            if (doctors[i].getSpecialization().toLowerCase().contains(spec.toLowerCase())) {
                result[k] = doctors[i];
                k++;
            }
        }
        return result;
    }

    public String getDepartmentId() { return departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }
    public int getDoctorCount() { return doctorCount; }
}
