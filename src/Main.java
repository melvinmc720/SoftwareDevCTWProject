import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console user interface: logon, then the HR Admin menu or the Employee menu. */
public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static EmployeeDAO employees;
    private static PayrollDAO payroll;

    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Connected to database: " + conn.getCatalog());
            employees = new EmployeeDAO(conn);
            payroll = new PayrollDAO(conn);
            Auth auth = new Auth(conn);
            while (true) {
                System.out.println("\n===== COMPANY Z - EMPLOYEE MANAGEMENT SYSTEM =====");
                String user = ask("Username (or 'exit'): ");
                if (user.equalsIgnoreCase("exit")) break;
                Auth.User u = auth.login(user, ask("Password: "));
                if (u == null) { System.out.println("Invalid username or password."); continue; }
                if (u.isAdmin()) adminMenu(); else employeeMenu(u);
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            System.exit(1);
        }
    }

    // ==================================================== HR ADMIN
    private static void adminMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- HR ADMIN MENU ---");
            System.out.println("1) Search employee (then edit)   2) Add new employee   3) Delete employee");
            System.out.println("4) Raise salary % in a range     5) Raise salary % below an amount");
            System.out.println("6) Pay history for an employee   7) Total pay by job title   8) Total pay by division");
            System.out.println("9) New hires in a date range     0) Log out");
            try {
                switch (ask("Choose: ")) {
                    case "1" -> searchAndEdit();
                    case "2" -> addEmployee();
                    case "3" -> deleteEmployee();
                    case "4" -> System.out.println(employees.updateSalaryInRange(askDouble("Percent: "),
                                    askDouble("Minimum salary: "), askDouble("Maximum salary: ")) + " salaries updated.");
                    case "5" -> System.out.println(employees.updateSalaryBelow(askDouble("Percent: "),
                                    askDouble("Raise salaries less than: ")) + " salaries updated.");
                    case "6" -> printPayHistory(askInt("Employee ID: "));
                    case "7" -> printTotals(payroll.totalByJobTitle(YearMonth.parse(ask("Month (YYYY-MM): "))));
                    case "8" -> printTotals(payroll.totalByDivision(YearMonth.parse(ask("Month (YYYY-MM): "))));
                    case "9" -> {
                        List<String[]> hires = payroll.newHires(askDate("From (YYYY-MM-DD): "), askDate("To (YYYY-MM-DD): "));
                        hires.forEach(h -> System.out.printf("  %-5s %-25s %s%n", h[0], h[1], h[2]));
                        System.out.println(hires.size() + " new hire(s).");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | java.time.DateTimeException | SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void searchAndEdit() throws SQLException {
        List<Employee> results = search();
        if (results.isEmpty()) { System.out.println("No match for employee."); return; }
        results.forEach(e -> System.out.printf("  %-5d %-25s DOB %s  SSN %s%n", e.getEmpID(), e.getFullName(), e.getDob(), e.getSsn()));
        int id = askInt("Employee ID to edit (0 = cancel): ");
        Employee e = results.stream().filter(x -> x.getEmpID() == id).findFirst().orElse(null);
        if (id == 0) return;
        if (e == null) { System.out.println("Choose an employee ID from the search results."); return; }
        System.out.println(e);
        System.out.println("Press Enter to keep the current value. Enter - to clear optional fields.");
        fillForm(e);
        System.out.println(employees.updateEmployee(e) ? "Employee updated." : "Update failed.");
    }

    private static void addEmployee() throws SQLException {
        Employee e = new Employee();
        fillForm(e);
        System.out.println("New employee added with Employee ID " + employees.insertEmployee(e));
    }

    private static void deleteEmployee() throws SQLException {
        Employee e = employees.findByEmpID(askInt("Employee ID to delete: "));
        if (e == null) { System.out.println("No match for employee."); return; }
        System.out.println(e);
        if (ask("Confirm delete? (Y/N): ").equalsIgnoreCase("Y")) {
            System.out.println(employees.deleteEmployee(e.getEmpID()) ? "Employee deleted." : "Delete failed.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    /** Same form for add and edit: shows the current value, Enter keeps it. */
    private static void fillForm(Employee e) throws SQLException {
        e.setFirstName(edit("First name", e.getFirstName()));
        e.setLastName(edit("Last name", e.getLastName()));
        e.setEmail(edit("Email", e.getEmail()));
        e.setSsn(edit("SSN (###-##-####)", e.getSsn()));
        e.setDob(dateOrNull(editOptional("DOB (YYYY-MM-DD)", str(e.getDob()))));
        e.setHireDate(dateOrNull(edit("Hire date (YYYY-MM-DD)", str(e.getHireDate()))));
        e.setSalary(new BigDecimal(str(edit("Salary", e.getSalary() == null ? "" : e.getSalary().toPlainString()))));
        e.setMobilePhone(editOptional("Mobile (###-###-####)", e.getMobilePhone()));
        e.setEmergencyName(editOptional("Emergency contact name", e.getEmergencyName()));
        e.setEmergencyPhone(editOptional("Emergency contact phone", e.getEmergencyPhone()));
        e.setStreet(editOptional("Street", e.getStreet()));
        e.setCity(editOptional("City", e.getCity()));
        e.setState(str(editOptional("State (2 letters)", e.getState())).toUpperCase(Locale.ROOT));
        e.setZip(editOptional("ZIP", e.getZip()));
        employees.listDivisions().forEach(d -> System.out.println("   " + d[0] + ") " + d[1]));
        e.setDivID(Integer.parseInt(str(edit("Division #", str(e.getDivID())))));
        employees.listJobTitles().forEach(j -> System.out.println("   " + j[0] + ") " + j[1]));
        e.setJobTitleID(Integer.parseInt(str(edit("Job title #", str(e.getJobTitleID())))));
    }

    // ==================================================== GENERAL EMPLOYEE
    private static void employeeMenu(Auth.User u) throws SQLException {
        while (true) {
            System.out.println("\n--- EMPLOYEE MENU ---");
            System.out.println("1) Search/view my data   2) My pay statement history   0) Log out");
            try {
                switch (ask("Choose: ")) {
                case "1" -> {
                    int id = askInt("Employee ID: ");
                    List<Employee> mine = employees.search(null, null, null, id, u.empID());
                    if (mine.isEmpty()) System.out.println("Error: employee not found.");
                    else System.out.println(mine.get(0));
                }
                case "2" -> printPayHistory(u.empID());
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | java.time.DateTimeException | SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ==================================================== shared screens
    private static List<Employee> search() throws SQLException {
        System.out.println("Search - fill in any fields, Enter to skip:");
        String id = ask("  Employee ID: ");
        String name = ask("  Name: ");
        String dob = ask("  DOB (YYYY-MM-DD): ");
        String ssn = ask("  SSN: ");
        return employees.search(name, dob.isEmpty() ? null : LocalDate.parse(dob), ssn,
                id.isEmpty() ? null : Integer.valueOf(id), null);
    }

    private static void printPayHistory(int empID) throws SQLException {
        List<PayrollDAO.PayStatement> rows = payroll.payHistory(empID);
        System.out.printf("  %-12s %12s %12s %12s%n", "Pay date", "Gross", "Deductions", "Net");
        rows.forEach(r -> System.out.printf("  %-12s %,12.2f %,12.2f %,12.2f%n", r.payDate(), r.gross(), r.deductions(), r.net()));
        System.out.println(rows.size() + " pay statement(s).");
    }

    private static void printTotals(List<PayrollDAO.PayTotal> rows) {
        System.out.printf("  %-30s %10s %15s%n", "Group", "Employees", "Total pay");
        rows.forEach(r -> System.out.printf("  %-30s %10d %,15.2f%n", r.group(), r.employees(), r.total()));
    }

    // ==================================================== input helpers
    private static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static String edit(String label, String current) {
        String s = ask("  " + label + " [" + (current == null ? "" : current) + "]: ");
        return s.isEmpty() ? current : s;
    }

    private static String editOptional(String label, String current) {
        String value = edit(label, current);
        return "-".equals(value) ? null : value;
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }

    private static int askInt(String p) {
        while (true) { try { return Integer.parseInt(ask(p)); } catch (NumberFormatException e) { System.out.println("Enter a number."); } }
    }

    private static double askDouble(String p) {
        while (true) { try { return Double.parseDouble(ask(p)); } catch (NumberFormatException e) { System.out.println("Enter a number."); } }
    }

    private static LocalDate askDate(String p) { return LocalDate.parse(ask(p)); }

    private static LocalDate dateOrNull(String s) { return s == null || s.isBlank() ? null : LocalDate.parse(s); }
}
