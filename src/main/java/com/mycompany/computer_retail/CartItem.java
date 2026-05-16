/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.computer_retail;

/**
 *
 * @author user
 */
public class CartItem {
    private Item item;
    private int quantity;

    public CartItem() {
    }

    public CartItem(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    //Getters
    
    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }
    
    public double getTotalPrice(){
        return item.getPrice() * quantity;
    }

    //Setters

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public void displayCartItem(){
        System.out.printf("%s x%d = RM %.2f\n", item.getName(), quantity, getTotalPrice());
    }
    
    public void displayFormattedRow(int number) {
    System.out.printf("| %-3d| %-15s| %-8s | %-11.2f| %-9d| %-20.2f|\n",
        number, item.getName(), item.getItemId(), item.getPrice(), quantity, getTotalPrice());
    }
}
