package entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Drink")
public class Drink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "drinkId")
    private int drinkId;

    @Column(name = "typeId")
    private int typeId;

    @Column(name = "drinkName")
    private String drinkName;

    @Column(name = "cost")
    private BigDecimal cost;

    @Column(name = "image")
    private String image;

    @Column(name = "describe")
    private String describe;

    public Drink() {}

    public Drink(int drinkId, int typeId, String drinkName,
                 BigDecimal cost, String image, String describe) {
        this.drinkId   = drinkId;
        this.typeId    = typeId;
        this.drinkName = drinkName;
        this.cost      = cost;
        this.image     = image;
        this.describe  = describe;
    }

    public Drink(int typeId, String drinkName, BigDecimal cost,
                 String image, String describe) {
        this.typeId    = typeId;
        this.drinkName = drinkName;
        this.cost      = cost;
        this.image     = image;
        this.describe  = describe;
    }

    public int getDrinkId()                 { return drinkId; }
    public void setDrinkId(int d)           { this.drinkId = d; }
    public int getTypeId()                  { return typeId; }
    public void setTypeId(int t)            { this.typeId = t; }
    public String getDrinkName()            { return drinkName; }
    public void setDrinkName(String n)      { this.drinkName = n; }
    public BigDecimal getCost()             { return cost; }
    public void setCost(BigDecimal c)       { this.cost = c; }
    public String getImage()                { return image; }
    public void setImage(String i)          { this.image = i; }
    public String getDescribe()             { return describe; }
    public void setDescribe(String d)       { this.describe = d; }

    @Override
    public String toString() {
        return "Drink{drinkId=" + drinkId + ", drinkName='" + drinkName + "'}";
    }
}