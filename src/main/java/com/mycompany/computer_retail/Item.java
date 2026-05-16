/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.computer_retail;

/**
 *
 * @author user
 */
public class Item {
    private String itemId;
    private String name;
    private double price;
    private int quantityAvailable;
    private String category;
    private String warranty;

    
    public Item(String itemId, String name, double price, int quantityAvailable, String category, String warranty) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.quantityAvailable = quantityAvailable;
        this.category = category;
        this.warranty = warranty;
    }
    
    //Getters

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getWarranty() {
        return warranty;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }
    
    //Setters
    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setWarranty(String warranty) {
        this.warranty = warranty;
    }

    public void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }
    
    
    public void displayFormattedRow(int number) {
    System.out.printf("| %-3d| %-14s| %-8s | %-11.2f| %-12s| %-10s| %-13d|\n",
        number, name, itemId, price, category, warranty, quantityAvailable);
    }
}
