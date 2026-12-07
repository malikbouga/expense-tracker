import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseRepository {
    public void save(Expense expense) throws SQLException{
        String sql = "INSERT INTO expenses (amount, category, expense_date, description) VALUES (?, ?, ?, ?)";
        BigDecimal amount=expense.getAmount();
        String category=expense.getCategory();
        String description=expense.getDescription();
        try (Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);) {
            ps.setBigDecimal(1, amount);
            ps.setString(2, category);
            ps.setObject(3, expense.getDate());
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    public List<Expense> findAll() throws SQLException{
        String sql = "SELECT * FROM expenses ORDER BY expense_date desc";
        ArrayList<Expense> expense=new ArrayList<Expense>();
        try(Connection conn=Database.getConnection();
            Statement stmt=conn.createStatement();
            ResultSet resultSet=stmt.executeQuery(sql);){
            while (resultSet.next()) {
                int id=resultSet.getInt("id");
                BigDecimal amount=resultSet.getBigDecimal("amount");
                String category=resultSet.getString("category");
                LocalDate expense_date=resultSet.getObject("expense_date",LocalDate.class);
                String description=resultSet.getString("description");
                expense.add(new Expense(id,amount, category, expense_date, description));
            }

        }
        return expense;
    }

    public boolean deleteById(int id) throws SQLException{
        String sql="DELETE FROM expenses WHERE id=?";
        try(Connection conn=Database.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);){
                ps.setInt(1, id);
                if(ps.executeUpdate()==0){
                    return false;
                }else{return true;}
        }
    }

    public Map<String, BigDecimal> monthlySummary(int year, int month) throws SQLException{
        String sql = "SELECT category, SUM(amount) AS total FROM expenses "
               + "WHERE expense_date >= ? AND expense_date < ? "
               + "GROUP BY category ORDER BY total DESC";

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1);
        Map<String, BigDecimal> summary = new LinkedHashMap<>();
        try(Connection conn=Database.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql);){
                ps.setObject(1, start);
                ps.setObject(2, end);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        summary.put(rs.getString("category"), rs.getBigDecimal("total"));
                    }
                }
        }
        return summary;
    }
}