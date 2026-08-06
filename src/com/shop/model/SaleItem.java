package com.shop.model;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "sale_items")
public class SaleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int quantity;
    private double subtotal;

    @ManyToOne
    @JoinColumn(name = "sale_id")
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    public SaleItem() {}

    // --- THESE ARE THE METHODS THAT WERE MISSING ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public Sale getSale() { return sale; }
    public void setSale(Sale sale) { this.sale = sale; }  // <--- Fixing setSale error

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; } // <--- Fixing setProduct error
}