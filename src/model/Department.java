package model;

/** Groups doctors (aggregation) and finds them by specialization or name. */
public class Department {
    private String departmentId;
    private String name;
    private String location;
    private String contactNo;
    private Doctor[] doctors = new Doctor[20];
    private int doctorCount = 0;

    public Department(String departmentId, String name, String location, String contactNo) {
        this.departmentId = departmentId;
        this.name = name;
        this.location = location;
        this.contactNo = contactNo;
    }

    // Constructor 2 (overloaded)
    public Department(String departmentId, String name) {
        this(departmentId, name, "Main building", "not given");
    }

    public void addDoctor(Doctor d) {
        if (doctorCount < doctors.length) {
            doctors[doctorCount++] = d;
        }
    }

    public Doctor[] getDoctors() {
        Doctor[] result = new Doctor[doctorCount];
        for (int i = 0; i < doctorCount; i++) {
            result[i] = doctors[i];
        }
        return result;
    }

    public Doctor[] findBySpecialization(String keyword) {
        String key = keyword.toLowerCase();
        int n = 0;
        for (int i = 0; i < doctorCount; i++) {
            if (matches(doctors[i], key)) {
                n++;
            }
        }
        Doctor[] result = new Doctor[n];
        int k = 0;
        for (int i = 0; i < doctorCount; i++) {
            if (matches(doctors[i], key)) {
                result[k++] = doctors[i];
            }
        }
        return result;
    }

    private boolean matches(Doctor d, String key) {
        return d.getSpecialization().toLowerCase().contains(key) || d.getName().toLowerCase().contains(key);
    }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }
}
