package models;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

@Entity
@Table(name = "invoicelineitem")
// CHECK constraint in the table: a line item amount can never be negative
@Check(constraints = "amount >= 0")
public class InvoiceLineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private int itemId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    // ON DELETE CASCADE on the foreign key: deleting an invoice also deletes its line items
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Invoice invoice;

    @Column(name = "description", nullable = false, length = 225)
    private String description;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    public InvoiceLineItem(){}
    public InvoiceLineItem(Invoice invoice, String description, BigDecimal amount){
        this.invoice = invoice;
        this.description = description;
        this.amount = amount;
    }
    public int getItemId() {
        return itemId;
    }
    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
