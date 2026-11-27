package com.example.itswear;

public class Product {
    private String name;
    private double price;
    private String description;
    private String category;
    private int drawableResId;

    public Product(String name, double price, String description, String category, int drawableResId) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.category = category;
        this.drawableResId = drawableResId;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public int getDrawableResId() { return drawableResId; }
}
