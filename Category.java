package entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
@Table(name = "Category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "typeId")
    private int typeId;

    @Column(name = "typeName")
    private String typeName;

    @Temporal(TemporalType.DATE)
    @Column(name = "createDate")
    private Date createDate;

    @Column(name = "describe")
    private String describe;

    @Column(name = "status")
    private boolean status;

    public Category() {}

    public Category(int typeId, String typeName, Date createDate,
                    String describe, boolean status) {
        this.typeId     = typeId;
        this.typeName   = typeName;
        this.createDate = createDate;
        this.describe   = describe;
        this.status     = status;
    }

    public Category(String typeName, Date createDate,
                    String describe, boolean status) {
        this.typeName   = typeName;
        this.createDate = createDate;
        this.describe   = describe;
        this.status     = status;
    }

    public int getTypeId()                  { return typeId; }
    public void setTypeId(int typeId)       { this.typeId = typeId; }
    public String getTypeName()             { return typeName; }
    public void setTypeName(String t)       { this.typeName = t; }
    public Date getCreateDate()             { return createDate; }
    public void setCreateDate(Date d)       { this.createDate = d; }
    public String getDescribe()             { return describe; }
    public void setDescribe(String d)       { this.describe = d; }
    public boolean isStatus()               { return status; }
    public void setStatus(boolean s)        { this.status = s; }

    @Override
    public String toString() {
        return "Category{typeId=" + typeId + ", typeName='" + typeName + "'}";
    }
}