package com.example.itswear;

public class CartItem {
    private Product product;
    private String selectedSize;
    private int quantity;

    public CartItem(Product product, String selectedSize, int quantity) {
        this.product = product;
        this.selectedSize = selectedSize;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public String getSelectedSize() { return selectedSize; }
    public void setSelectedSize(String selectedSize) { this.selectedSize = selectedSize; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
