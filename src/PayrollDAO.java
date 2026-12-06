import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Pay history and the HR reports. */
public class PayrollDAO {

    public record PayStatement(LocalDate payDate, BigDecimal gross, BigDecimal deductions, BigDecimal net) { }
    public record PayTotal(String group, int employees, BigDecimal total) { }

    private final Connection conn;

    public PayrollDAO(Connection conn) { this.conn = conn; }

    /** One employee's pay statements, most recent pay date first. */
    public List<PayStatement> payHistory(int empID) throws SQLException {
        String sql = "SELECT pay_date, earnings, "
                   + "(fed_tax + fed_med + fed_SS + state_tax + retire_401k + health_care) AS deductions "
                   + "FROM payroll WHERE empid = ? ORDER BY pay_date DESC";
        List<PayStatement> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal gross = rs.getBigDecimal("earnings"), ded = rs.getBigDecimal("deductions");
                    list.add(new PayStatement(rs.getDate("pay_date").toLocalDate(), gross, ded, gross.subtract(ded)));
                }
            }
        }
        return list;
    }

    /** Total pay for a month grouped by job title. */
    public List<PayTotal> totalByJobTitle(YearMonth month) throws SQLException {
        return totals("SELECT jt.job_title, COUNT(DISTINCT p.empid), SUM(p.earnings) FROM payroll p "
                + "JOIN employee_job_titles ejt ON ejt.empid = p.empid "
                + "JOIN job_titles jt ON jt.job_title_id = ejt.job_title_id "
                + "WHERE p.pay_date >= ? AND p.pay_date < ? GROUP BY jt.job_title_id, jt.job_title ORDER BY jt.job_title", month);
    }

    /** Total pay for a month grouped by division. */
    public List<PayTotal> totalByDivision(YearMonth month) throws SQLException {
        return totals("SELECT d.Name, COUNT(DISTINCT p.empid), SUM(p.earnings) FROM payroll p "
                + "JOIN employee_division ed ON ed.empid = p.empid "
                + "JOIN division d ON d.ID = ed.div_ID "
                + "WHERE p.pay_date >= ? AND p.pay_date < ? GROUP BY d.ID, d.Name ORDER BY d.Name", month);
    }

    /** Employees hired between from and to (inclusive). Returns empID, name, hire date. */
    public List<String[]> newHires(LocalDate from, LocalDate to) throws SQLException {
        if (from.isAfter(to)) throw new IllegalArgumentException("Start date must be on or before the end date.");
        String sql = "SELECT empid, CONCAT(Fname,' ',Lname), HireDate FROM employees "
                   + "WHERE HireDate BETWEEN ? AND ? ORDER BY HireDate";
        List<String[]> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new String[] {rs.getString(1), rs.getString(2), rs.getString(3)});
            }
        }
        return list;
    }

    private List<PayTotal> totals(String sql, YearMonth month) throws SQLException {
        List<PayTotal> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.plusMonths(1).atDay(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new PayTotal(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)));
            }
        }
        return list;
    }
}
