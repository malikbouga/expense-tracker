import java.time.LocalDate;
import java.util.ArrayList;
public class App {
    public static void main(String[] args) throws Exception {
        ArrayList <Expense> expenses=new ArrayList<Expense>();
        int x=1232;
        String c="food";
        LocalDate d=LocalDate.now();
        String des="lunch";
        
        expenses.add(new Expense(x,c,d,des));

        System.out.println(expenses.get(0).getAmount()+", "+expenses.get(0).getCategory()+", "+expenses.get(0).getDate()+", "+expenses.get(0).getDescription());
    }
}
