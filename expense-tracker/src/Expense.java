import java.math.BigDecimal;
import java.time.LocalDate;
public class Expense{
    private Integer id;
    private BigDecimal amount;
    private String category;
    private LocalDate date;
    private String description;

    public Expense(Integer id,BigDecimal amount, String category, LocalDate date, String description){
        this.id=id;
        this.amount=amount;
        this.category=category;
        this.date=date;
        this.description=description;
    }

    public Expense(BigDecimal amount, String category, LocalDate date, String description){
        this(null,amount, category,date, description);
    }

    public Integer getId(){
        return this.id;
    }

    public void setAmount(BigDecimal amount){
        this.amount=amount;
    }

    public BigDecimal getAmount(){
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
        return id+","+amount+", "+category+", "+date+", "+description;
    }


}