package com.mycompany.moduleproject.models;

public class Product {
    private final String id;
    private final String name;
    private final double pricePerUnit;

    public Product(String id, String name, double pricePerUnit) {
        this.id = id;
        this.name = name;
        this.pricePerUnit = pricePerUnit;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPricePerUnit() { return pricePerUnit; }
}