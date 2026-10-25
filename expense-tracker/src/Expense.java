import java.time.LocalDate;
public class Expense{
    private int amount;
    private String category;
    private LocalDate date;
    private String description;

    public Expense(int amount, String category, LocalDate date, String description){
        this.amount=amount;
        this.category=category;
        this.date=date;
        this.description=description;
    }

    public void setAmount(int amount){
        this.amount=amount;
    }

    public int getAmount(){
        return this.amount;
    }

    public void setCategory(String category){
        this.category=category;
    }

    public String getCategory(){
        return this.category;
    }

    public void setDate(LocalDate date){
        this.date=date;
    }

    public LocalDate getDate(){
        return this.date;
    }

    public void setDescription(String description){
        this.description=description;
    }

    public String getDescription(){
        return this.description;
    }

    @Override
    public String toString(){
        return amount+", "+category+", "+date+", "+description;
    }


}