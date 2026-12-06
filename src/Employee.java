import java.math.BigDecimal;
import java.time.LocalDate;

/** All data for one employee, including address, division and job title. */
public class Employee {
    private int empID;
    private String firstName, lastName, email, ssn;
    private LocalDate dob, hireDate;
    private BigDecimal salary;
    private String mobilePhone, emergencyName, emergencyPhone;
    private String street, city, state, zip;
    private Integer divID, jobTitleID;
    private String divisionName, jobTitle;

    /** Returns an error message, or null if every field is valid. */
    public String validate() {
        if (isBlank(firstName) || isBlank(lastName)) return "First and last name are required.";
        if (isBlank(email)) return "Email is required.";
        if (ssn == null || !ssn.matches("\\d{3}-\\d{2}-\\d{4}|\\d{9}")) return "SSN must be ###-##-#### (or 9 digits).";
        if (hireDate == null) return "Hire date is required.";
        if (dob != null && !dob.isBefore(hireDate)) return "Date of birth must be before hire date.";
        if (salary == null || salary.signum() <= 0) return "Salary must be greater than 0.";
        if (salary.compareTo(new BigDecimal("99999999.99")) > 0 || salary.stripTrailingZeros().scale() > 2)
            return "Salary must fit in eight whole digits and two decimal places.";
        if (!isBlank(mobilePhone) && !mobilePhone.matches("\\d{3}-\\d{3}-\\d{4}")) return "Phone must be ###-###-####.";
        if (!isBlank(emergencyPhone) && !emergencyPhone.matches("\\d{3}-\\d{3}-\\d{4}"))
            return "Emergency phone must be ###-###-####.";
        if (!isBlank(street) || !isBlank(city) || !isBlank(state) || !isBlank(zip)) {
            if (isBlank(street) || isBlank(city) || isBlank(zip))
                return "Street, city and ZIP are required when entering an address.";
            if (state == null || !state.matches("[A-Z]{2}")) return "State must be 2 letters, e.g. GA.";
        }
        if (divID == null || jobTitleID == null) return "Division and job title are required.";
        return null;
    }

    private static String n(Object o) { return o == null ? "" : o.toString(); }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() {
        return String.format(
            "  Employee ID : %d%n  Name        : %s%n  Email       : %s%n  SSN         : %s%n"
          + "  DOB         : %s%n  Hire date   : %s%n  Job title   : %s%n  Division    : %s%n"
          + "  Salary      : $%,.2f%n  Mobile      : %s%n  Address     : %s%n"
          + "  Emergency   : %s (%s)",
            empID, getFullName(), email, ssn, dob, hireDate, jobTitle, divisionName,
            salary, n(mobilePhone), street == null ? "" : street + ", " + city + ", " + state + " " + zip,
            n(emergencyName), n(emergencyPhone));
    }

    public int getEmpID() { return empID; }
    public void setEmpID(int v) { empID = v; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { lastName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getSsn() { return ssn; }
    public void setSsn(String v) { ssn = v; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate v) { dob = v; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate v) { hireDate = v; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal v) { salary = v; }
    public String getMobilePhone() { return mobilePhone; }
    public void setMobilePhone(String v) { mobilePhone = v; }
    public String getEmergencyName() { return emergencyName; }
    public void setEmergencyName(String v) { emergencyName = v; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String v) { emergencyPhone = v; }
    public String getStreet() { return street; }
    public void setStreet(String v) { street = v; }
    public String getCity() { return city; }
    public void setCity(String v) { city = v; }
    public String getState() { return state; }
    public void setState(String v) { state = v; }
    public String getZip() { return zip; }
    public void setZip(String v) { zip = v; }
    public Integer getDivID() { return divID; }
    public void setDivID(Integer v) { divID = v; }
    public Integer getJobTitleID() { return jobTitleID; }
    public void setJobTitleID(Integer v) { jobTitleID = v; }
    public String getDivisionName() { return divisionName; }
    public void setDivisionName(String v) { divisionName = v; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String v) { jobTitle = v; }
}
