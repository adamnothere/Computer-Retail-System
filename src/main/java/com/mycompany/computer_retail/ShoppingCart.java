/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.computer_retail;
import java.util.*;
import java.io.*;

/**
 *
 * @author user
 */
public class ShoppingCart {
    
    private ArrayList <CartItem> cartItems = new ArrayList<>();
    
    public void addItem(Item item, int quantity){
        for (CartItem cartItem : cartItems){
            if (cartItem.getItem().getItemId().equalsIgnoreCase(item.getItemId())){
                cartItem.setQuantity(cartItem.getQuantity() + quantity);
                return;
            }
        }
        cartItems.add(new CartItem(item, quantity));
    }
    
    public void removeItem(String itemId){
        cartItems.removeIf(cartItem -> cartItem.getItem().getItemId().equalsIgnoreCase(itemId));
    }
    
    public boolean viewCart() {
        if (cartItems.isEmpty()) {
            System.out.println("\n=== Cart Contents ===");
            System.out.println("===========================================");
            System.out.println("|              CART IS EMPTY!             |");
            System.out.println("|   Add some items to start shopping!     |");
            System.out.println("===========================================");
            return false;
        }

        System.out.println("\n=== Cart Contents ===");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("| No | Items          | Item ID  | Price(RM)  | Quantity | Subtotal(RM)        |");
        System.out.println("--------------------------------------------------------------------------------");

        int count = 1;
        for (CartItem cartItem : cartItems) {
            cartItem.displayFormattedRow(count++);
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("Total Amount: RM %.2f\n", getTotalAmount());
        return true;
    }

    
    public double getTotalAmount(){
        double total = 0;
        for (CartItem cartItem : cartItems){
            total += cartItem.getTotalPrice();
        }
        return total;
    }
    
    public void clearCart(){
        cartItems.clear();
    }
    
    public void checkout(Scanner in, String username){
        if(cartItems.isEmpty()){
            System.out.println("Your cart is empty. Add some items!");
            return;
        }
        
        System.out.println("\n===CHECKOUT===");
        viewCart();
        
        final double TAX_RATE = 0.06;
        double subtotal = getTotalAmount();
        double tax = subtotal * TAX_RATE;
        double grandtotal = subtotal + tax;
        System.out.println("===================================");
        System.out.print("Enter discount code if any (or leave blank to skip): ");
        String discountCode = in.nextLine().trim().toUpperCase();

        double discount = applyDiscountCode(discountCode);
        while (discount < 0) {
            System.out.println("===================================");
            System.out.print("Enter discount code if any (or leave blank to skip): ");
            discountCode = in.nextLine().trim().toUpperCase(); // Retry discount code input
            discount = applyDiscountCode(discountCode); // Retry discount code application
        } 
         
        if (discount > 0) {
            double afterDiscount = subtotal - (subtotal * discount);
            tax = afterDiscount * TAX_RATE;
            grandtotal = afterDiscount + tax;
            System.out.println("===================================");
            System.out.printf("Subtotal         : RM %.2f\n", subtotal);
            System.out.printf("Discount Applied : %.0f%%\n", discount * 100);
            System.out.printf("After Discount   : RM %.2f\n", afterDiscount);
            System.out.printf("Service Tax (6%%) : RM %.2f\n", tax);
            System.out.printf("Total to Pay     : RM %.2f\n", grandtotal);
            System.out.println("===================================");
        } else {
            System.out.println("No discount applied.");
            System.out.println("===================================");
            System.out.printf("Subtotal         : RM %.2f\n", subtotal);
            System.out.printf("Service Tax (6%%) : RM %.2f\n", tax);
            System.out.printf("Total to Pay     : RM %.2f\n", grandtotal);
            System.out.println("===================================");
        }

        System.out.print("Confirm payment? (Y/N): ");
        String confirm = in.next();
        
        if(confirm.equalsIgnoreCase("Y")){
            String paymentMethod = PaymentMethod.handlePayment(in, grandtotal); //Call payment methods
            System.out.println("Order placed! Thank you for your purchase."); //Need further update payment methods such as tng,cc,db
            saveReceipt(username, subtotal, tax, grandtotal, paymentMethod, discountCode, discount);

            File cartFile = new File(username + "_cart.txt");
            if (cartFile.exists()) {
                cartFile.delete(); 
            }
            clearCart();
            Main.updateItemFile();
        }else{
            System.out.println("Checkout canceled.");
        }
    }

    private double applyDiscountCode(String discountCode) {
        if (discountCode.isEmpty()) {
            return 0; // No discount applied
        }
    
        try (Scanner scanner = new Scanner(new File("discounts.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 2 && parts[0].equalsIgnoreCase(discountCode)) {
                    return Double.parseDouble(parts[1]); 
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error reading discount codes.");
        }
    
        System.out.println("Invalid discount code. Please try again.");
        return -1; // Invalid discount code
    }
    
    private void saveReceipt(String username, double subtotal, double tax, double grandtotal, String paymentMethod, String discountCode, double discount){
        String filename = username + "_orders.txt";
        String centralOrderFile = "orders.txt"; 
        String orderId = UUID.randomUUID().toString().substring(0,8);
        String timestamp = java.time.LocalDate.now().toString();

        try(PrintWriter writer = new PrintWriter(new FileOutputStream(filename, true))){ 
            writer.println("==================================================");
            writer.println("              COMPUTER RETAIL SYSTEM           ");
            writer.println("==================================================");
            writer.println("Order ID   : " + orderId);
            writer.println("Username   : " + username);
            writer.println("Date       : " + timestamp);
            writer.println("Payment Method: "+ paymentMethod);
            writer.println("Discount Code: " + (discountCode.isEmpty() ? "None" : discountCode)); 
            writer.println("Discount Applied: " + (discount > 0 ? String.format("%d%%", (int)(discount * 100)) : "0%")); 
            writer.println("--------------------------------------------------");
            writer.printf("%-20s %-10s %-10s\n", "Item", "Qty", "Total (RM)");
            writer.println("--------------------------------------------------");
            
            for(CartItem item : cartItems){
                writer.printf("%-20s %-10d %-10.2f\n", item.getItem().getName(), item.getQuantity(), item.getTotalPrice());
            }
            writer.println("--------------------------------------------------");
            writer.printf("Subtotal    : RM %.2f\n", subtotal);
            writer.printf("Service Tax : RM %.2f\n", tax);
            writer.printf("Total       : RM %.2f\n", grandtotal);
            writer.println("==================================================\n\n");
            
            
        } catch (IOException e){
            System.out.println("Error saving receipt.");
        }

        try (PrintWriter centralWriter = new PrintWriter(new FileOutputStream(centralOrderFile, true))) {
            for (CartItem item : cartItems) {
                centralWriter.printf("%s,%s,%s,%s,%d,%.2f,%s,%s,%d\n", username, orderId, timestamp, 
                item.getItem().getName(),item.getQuantity(), item.getTotalPrice(), paymentMethod, (discountCode.isEmpty() ? "None" : discountCode), (discount > 0 ? (int)(discount * 100) : 0));;
            }
        } catch (IOException e) {
            System.out.println("Error saving to central order log.");
        }
    }
    
    public boolean isEmpty(){
        return cartItems.isEmpty();
    }
    
    public void saveCart(String username) {
        String filename = username + "_cart.txt";
    
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (CartItem cartItem : cartItems) {
                Item item = cartItem.getItem();
                writer.printf("%s,%d\n", item.getItemId(), cartItem.getQuantity());
            }
        } catch (IOException e) {
            System.out.println("Error saving cart: " + e.getMessage());
        }
    }
    
    public void loadCart(String username) {
        cartItems.clear(); 
        String filename = username + "_cart.txt";
        File file = new File(filename);
    
        if (!file.exists()) {
            return; 
        }
    
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] parts = reader.nextLine().split(",");
                String itemId = parts[0];
                int quantity = Integer.parseInt(parts[1]);
    
                for (Item item : Main.storeItems) {
                    if (item.getItemId().equalsIgnoreCase(itemId) && quantity <= item.getQuantityAvailable() + quantity) {
                        this.addItem(item, quantity);
                        break;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading cart: " + e.getMessage());
        }
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

}

