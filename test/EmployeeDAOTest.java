import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pass/fail test cases T1-T9 (tasks a, b, c) plus T10-T11.
 *
 * Runs against your real database but changes NOTHING permanently: everything happens inside
 * one transaction that is rolled back at the end. Before each test the data is reset to:
 *   test employee A salary 40000, B salary 60000, C salary 90000 (A and C share an address).
 */
public class EmployeeDAOTest {

    private static Connection conn;
    private static EmployeeDAO dao;
    private static int a, b, c;   // empIDs of the three test employees
    private static final List<String> results = new ArrayList<>();
    private static int passed, failed;

    interface Check { boolean run() throws Exception; }

    public static void main(String[] args) throws Exception {
        conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        dao = new EmployeeDAO(conn);
        try {
            createTestEmployees();
            Savepoint clean = conn.setSavepoint();

            // ---------- (a) Update employee data
            test(clean, "T1", "a", "Update A's mobile to 404-555-0100", () -> {
                Employee e = dao.findByEmpID(a);
                e.setMobilePhone("404-555-0100");
                Employee after = dao.updateEmployee(e) ? dao.findByEmpID(a) : null;
                return after != null && after.getMobilePhone().equals("404-555-0100")
                        && after.getLastName().equals("TestA") && same(after.getSalary(), "40000");
            });
            test(clean, "T2", "a", "Update A with invalid SSN is rejected, row unchanged", () -> {
                Employee e = dao.findByEmpID(a);
                String oldSsn = e.getSsn();
                e.setSsn("12345");
                try { dao.updateEmployee(e); return false; }
                catch (IllegalArgumentException expected) { return dao.findByEmpID(a).getSsn().equals(oldSsn); }
            });
            test(clean, "T3", "a", "Update A's street; roommate C's address unchanged", () -> {
                if (addressID(a) != addressID(c)) return false;
                Employee e = dao.findByEmpID(a);
                e.setStreet("999 New Street");
                dao.updateEmployee(e);
                return dao.findByEmpID(a).getStreet().equals("999 New Street")
                        && dao.findByEmpID(c).getStreet().equals("1 Unit Test Way");
            });

            // ---------- (b) Search by empID for deletion
            test(clean, "T4", "b", "Search a non-existent empID -> no match", () ->
                    dao.findByEmpID(-1) == null);
            test(clean, "T5", "b", "Find B, answer N -> B still in employees and payroll", () -> {
                Employee found = dao.findByEmpID(b);
                String answer = "N";
                if (found != null && answer.equals("Y")) dao.deleteEmployee(b);
                return found != null && count("employees", b) == 1 && count("payroll", b) == 2;
            });
            test(clean, "T6", "b", "Find B, answer Y -> removed from all tables, no FK error", () -> {
                boolean ok = dao.findByEmpID(b) != null && dao.deleteEmployee(b);
                return ok && count("employees", b) == 0 && count("payroll", b) == 0
                        && count("employee_division", b) == 0 && count("employee_job_titles", b) == 0;
            });

            // ---------- (c) Raise salary by % when salary below an amount
            test(clean, "T7", "c", "10% for salary < 50000 -> A = 44000, B and C unchanged", () -> {
                int expected = countSalaryBelow(50000);
                int n = dao.updateSalaryBelow(10, 50000);
                return n == expected && same(salary(a), "44000")
                        && same(salary(b), "60000") && same(salary(c), "90000");
            });
            test(clean, "T8", "c", "10% for salary < 1 -> nobody qualifies, returns 0", () ->
                    dao.updateSalaryBelow(10, 1) == 0 && same(salary(a), "40000"));
            test(clean, "T9", "c", "percent = -5 -> rejected, no change", () -> {
                try { dao.updateSalaryBelow(-5, 50000); return false; }
                catch (IllegalArgumentException expected) { return same(salary(a), "40000"); }
            });

            // ---------- extra
            test(clean, "T10", "PT4", "5% for range 59999-60001 -> B = 63000", () ->
                    dao.updateSalaryInRange(5, 59999, 60001) >= 1 && same(salary(b), "63000") && same(salary(a), "40000"));
            test(clean, "T11", "PT2", "Employee A searching for B's empID sees nothing", () ->
                    dao.search(null, null, null, b, a).isEmpty() && dao.search(null, null, null, a, a).size() == 1);
        } finally {
            conn.rollback();   // leave the database exactly as it was
            conn.close();
        }

        System.out.printf("%n%-5s %-5s %-58s %s%n", "Test", "Task", "Description", "Result");
        System.out.println("-".repeat(80));
        results.forEach(System.out::println);
        System.out.println("-".repeat(80));
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------ helpers

    private static void test(Savepoint clean, String id, String task, String desc, Check check) throws SQLException {
        String outcome;
        try {
            if (check.run()) { passed++; outcome = "PASS"; } else { failed++; outcome = "FAIL"; }
        } catch (Exception e) {
            failed++;
            outcome = "FAIL (" + e.getMessage() + ")";
        }
        conn.rollback(clean);   // undo this test's changes before the next test
        results.add(String.format("%-5s %-5s %-58s %s", id, task, desc, outcome));
    }

    private static void createTestEmployees() throws SQLException {
        int div = firstID("SELECT MIN(ID) FROM division");
        int job = firstID("SELECT MIN(job_title_id) FROM job_titles");
        a = dao.insertEmployee(testEmployee("A", "900-00-0001", "40000", "1 Unit Test Way", div, job));
        b = dao.insertEmployee(testEmployee("B", "900-00-0002", "60000", "2 Unit Test Way", div, job));
        c = dao.insertEmployee(testEmployee("C", "900-00-0003", "90000", "1 Unit Test Way", div, job));
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO payroll (empid, pay_date, earnings, fed_tax, fed_med, fed_SS, state_tax, retire_401k, health_care) "
              + "VALUES (?, '2026-11-15', 2500, 300, 36.25, 155, 125, 100, 150), (?, '2026-11-30', 2500, 300, 36.25, 155, 125, 100, 150)")) {
            ps.setInt(1, b);
            ps.setInt(2, b);
            ps.executeUpdate();
        }
    }

    private static Employee testEmployee(String n, String ssn, String salary, String street, int div, int job) {
        Employee e = new Employee();
        e.setFirstName("Unit");
        e.setLastName("Test" + n);
        e.setEmail("test" + n + "@companyz.com");
        e.setSsn(ssn);
        e.setDob(LocalDate.of(1990, 1, 1));
        e.setHireDate(LocalDate.of(2020, 1, 1));
        e.setSalary(new BigDecimal(salary));
        e.setMobilePhone("404-555-0000");
        e.setStreet(street);
        e.setCity("Atlanta");
        e.setState("GA");
        e.setZip("30303");
        e.setDivID(div);
        e.setJobTitleID(job);
        return e;
    }

    private static int firstID(String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static int count(String table, int empID) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + table + " WHERE empid = ?")) {
            ps.setInt(1, empID);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private static int countSalaryBelow(double amount) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM employees WHERE Salary < ?")) {
            ps.setDouble(1, amount);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private static int addressID(int empID) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT addressID FROM employees WHERE empid = ?")) {
            ps.setInt(1, empID);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Missing employee fixture " + empID);
                return rs.getInt(1);
            }
        }
    }

    private static BigDecimal salary(int empID) throws SQLException { return dao.findByEmpID(empID).getSalary(); }

    private static boolean same(BigDecimal x, String y) { return x != null && x.compareTo(new BigDecimal(y)) == 0; }
}
