package com.jaskarn.orderflow.inventory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity @Table(name = "stock_item")
public class StockItem {
    @Id @Column(length = 40) private String sku;
    @Column(nullable = false) private int available;
    protected StockItem() { }
    public String getSku() { return sku; }
    public int getAvailable() { return available; }
    public boolean reserve(int quantity) { if (available < quantity) return false; available -= quantity; return true; }
}
