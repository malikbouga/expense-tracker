import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class App {
    public static void main(String[] args) throws Exception {
        //to save (insert)
        /*ExpenseRepository ex=new ExpenseRepository();
        Expense expense=new Expense(new BigDecimal("364.75"), "Miete", LocalDate.now(), "einfach miete");
        ex.save(expense);
    }*/

   //to findAll(select, alle anzeigen mit Sortierung vom Datum)
        ExpenseRepository resp=new ExpenseRepository();
        /*List<Expense> expenses=resp.findAll();
        for(Expense e: expenses){
        System.out.println(e);
        }*/
    

    //monthlySummary

        Map<String, BigDecimal> summary=resp.monthlySummary(2026,12);
        for (Map.Entry<String, BigDecimal> entry : summary.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " EUR");
        }
    }
}
