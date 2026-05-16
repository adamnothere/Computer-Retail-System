/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.computer_retail;
import java.io.*;
import java.util.*;

/**
 *
 * @author user
 */
public abstract class Employee extends User{

    public Employee(String username, String password, String email) {
        super(username, password, email);
    }

    protected void listAllCustomers() {
        try (Scanner fileScanner = new Scanner(new File("users.txt"))) {
            int customerCount = 0;
            System.out.println("\n=== List of All Customers ===");
            System.out.printf("%-10s | %-20s | %-30s\n", "No.", "Username", "Email");
    
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.startsWith("Customer|")) {
                    customerCount++;
                    String[] parts = line.split("\\|");
                    String username = parts[1];
                    String email = parts[3];
                    System.out.println("-----------------------------------------------------------");
                    System.out.printf("%-10s | %-20s | %-30s\n", customerCount, username, email);
                }
            }
    
            if (customerCount == 0) {
                System.out.println("No customers found in the system.");
            } else {
                System.out.println("\nTotal customers: " + customerCount);
            }
    
        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not read users file.");
        }
    }
    
    protected void viewOrders(Scanner in) {
        int choice = 0;
        do {
            System.out.println("\n=== View Orders ===");
            System.out.println("1. View All Orders");
            System.out.println("2. Sort by Order Date");
            System.out.println("3. Sort by Total Amount");
            System.out.println("4. Return to Admin Menu");
            System.out.print("Choose an option: ");
            
            try {
                choice = in.nextInt();
                in.nextLine(); 
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                in.nextLine();
                continue;
            }
            
            switch (choice) {
                case 1:
                    viewAllOrders();
                    break;
                case 2:
                    sortOrdersByDate();
                    break;
                case 3:
                    sortOrdersByTotalAmount();
                    break;
                case 4:
                    System.out.println("Returning to Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }
    
    protected void viewAllOrders() {
        System.out.println("\n=== All Orders ===");
    
        File orderFile = new File("orders.txt");
    
        try (Scanner fileScanner = new Scanner(orderFile)) {
            ArrayList<String[]> allOrders = new ArrayList<>();
            ArrayList<String> displayedOrderIds = new ArrayList<>();
    
            // Read all orders
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (!line.isEmpty()) {
                    allOrders.add(line.split(","));
                }
            }
    
            printOrderTableHeader();
    
            // Print each unique order
            for (String[] order : allOrders) {
                printOrderAsTableRow(order, allOrders, displayedOrderIds);
            }
    
            System.out.println("+------------+--------------+-----------------+----------------------+-----------------+-----------------+-----------------+");
    
        } catch (FileNotFoundException e) {
            System.out.println("Error reading orders file");
        } catch (Exception e) {
            System.out.println("Error processing orders: " + e.getMessage());
        }
    }
    
    protected void sortOrdersByDate() {
        System.out.println("\n=== Orders Sorted by Date ===");
    
        try {
            List<String> orders = new ArrayList<>();
            try (Scanner fileScanner = new Scanner(new File("orders.txt"))) {
                while (fileScanner.hasNextLine()) {
                    orders.add(fileScanner.nextLine());
                }
            }
            
            // lexical sort
            orders.sort((o1, o2) -> {
                String[] parts1 = o1.split(",");
                String[] parts2 = o2.split(",");
                return parts1[2].compareTo(parts2[2]); // Compare by date
            });
    
            printOrderTableHeader();
    
            ArrayList<String> displayedOrderIds = new ArrayList<>(); 
            
            for (String order : orders) {
                String[] parts = order.split(",");
                String orderId = parts[1];
                
                // Skip if orderId has already been displayed
                if (displayedOrderIds.contains(orderId)) {
                    continue;
                }
    
                // Now that the order is not yet displayed, process it
                double subtotalSum = 0;
                double discountSum = 0;
                double totalSum = 0;
                String username = parts[0]; 
                String payment = parts[6];
                String date = parts[2];
    
                // Sum up the values for the grouped orders with the same orderId
                for (String groupedOrder : orders) {
                    String[] groupedParts = groupedOrder.split(",");
                    if (groupedParts[1].equals(orderId)) {
                        double subtotal = Double.parseDouble(groupedParts[5]);
                        double discount = calcdiscount(groupedParts);
                        double total = calculateOrderTotal(groupedParts);
                        
                        subtotalSum += subtotal;
                        discountSum += discount;
                        totalSum += total;
                    }
                }
    
                System.out.printf("| %-10s | %-12s | %-15s | %-20s | %-15.2f | %-15.2f | %-15.2f |\n",
                        orderId, date, username.length() > 15 ? username.substring(0, 12) + "..." : username,
                        payment, subtotalSum, discountSum, totalSum);
    
                // Mark this orderId as displayed
                displayedOrderIds.add(orderId);
            }
    
            System.out.println("+------------+--------------+-----------------+----------------------+-----------------+-----------------+-----------------+");
    
        } catch (FileNotFoundException e) {
            System.out.println("Error reading orders file");
        }
    }
     
    protected void sortOrdersByTotalAmount() {
        System.out.println("\n=== Orders Sorted by Grand Total ===");
    
        try {
            List<String[]> allOrders = new ArrayList<>();
            try (Scanner fileScanner = new Scanner(new File("orders.txt"))) {
                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine().trim();
                    if (!line.isEmpty()) {
                        allOrders.add(line.split(","));
                    }
                }
            }
    
            // Group orders by unique orderId
            ArrayList<String> uniqueOrderIds = new ArrayList<>();
            ArrayList<Double> grandTotals = new ArrayList<>();
    
            for (String[] order : allOrders) {
                String orderId = order[1];
                if (!uniqueOrderIds.contains(orderId)) {
                    uniqueOrderIds.add(orderId);
    
                    // Calculate grand total for this group
                    double totalSum = 0;
                    for (String[] o : allOrders) {
                        if (o[1].equals(orderId)) {
                            totalSum += calculateOrderTotal(o);
                        }
                    }
                    grandTotals.add(totalSum);
                }
            }
    
            // Sort both lists by grandTotal using simple bubble sort 
            for (int i = 0; i < grandTotals.size() - 1; i++) {
                for (int j = i + 1; j < grandTotals.size(); j++) {
                    if (grandTotals.get(i) > grandTotals.get(j)) {
                        // Swap totals
                        double tempTotal = grandTotals.get(i);
                        grandTotals.set(i, grandTotals.get(j));
                        grandTotals.set(j, tempTotal);
    
                        // Swap corresponding orderIds
                        String tempId = uniqueOrderIds.get(i);
                        uniqueOrderIds.set(i, uniqueOrderIds.get(j));
                        uniqueOrderIds.set(j, tempId);
                    }
                }
            }
    
            // Print
            printOrderTableHeader();
    
            for (String orderId : uniqueOrderIds) {
                double subtotalSum = 0;
                double discountSum = 0;
                double totalSum = 0;
                String username = "";
                String date = "";
                String payment = "";
    
                for (String[] o : allOrders) {
                    if (o[1].equals(orderId)) {
                        if (username.isEmpty()) {
                            username = o[0];
                            date = o[2];
                            payment = o[6];
                        }
                        subtotalSum += Double.parseDouble(o[5]);
                        discountSum += calcdiscount(o);
                        totalSum += calculateOrderTotal(o);
                    }
                }
    
                System.out.printf("| %-10s | %-12s | %-15s | %-20s | %-15.2f | %-15.2f | %-15.2f |\n",
                        orderId, date, username.length() > 15 ? username.substring(0, 12) + "..." : username,
                        payment, subtotalSum, discountSum, totalSum);
            }
    
            System.out.println("+------------+--------------+-----------------+----------------------+-----------------+-----------------+-----------------+");
    
        } catch (FileNotFoundException e) {
            System.out.println("Error reading orders file");
        }
    }
    
    protected double calculateOrderTotal(String[] parts) {
        double subtotal = Double.parseDouble(parts[5]);
        double grandtotal = subtotal * 1.06;
        
        if (parts.length > 7 && !parts[7].equals("None")) {
            double discount = subtotal * (Double.parseDouble(parts[8]) / 100);
            grandtotal = (subtotal - discount) * 1.06;
            
        }
        
        return grandtotal;
    }

    protected double calcdiscount(String[] parts){
        double subtotal = Double.parseDouble(parts[5]);
        double discount = 0;
        
        if (parts.length > 7 && !parts[7].equals("None")) {
            discount = subtotal * Double.parseDouble(parts[8]) / 100;
        }
        return discount;
    }
    
    protected void searchOrdersMenu(Scanner in) {
        int choice = 0;
        do {
            System.out.println("\n=== Search Orders ===");
            System.out.println("1. Search by Username");
            System.out.println("2. Search by Item Name");
            System.out.println("3. Return to Admin Menu");
            System.out.print("Choose an option: ");
            
            try {
                choice = in.nextInt();
                in.nextLine(); 
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                in.nextLine();
                continue;
            }
    
            switch (choice) {
                case 1:
                    searchOrdersByName(in);
                    break;
                case 2:
                    searchOrdersByItem(in);
                    break;
                case 3:
                    System.out.println("Returning to Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 3);
    }
    
    protected void searchOrdersByName(Scanner in) {
        System.out.print("\nEnter username to search for orders: ");
        String username = in.nextLine().trim();
        
        File orderFile = new File(username + "_orders.txt");
        
        if (!orderFile.exists()) {
            System.out.println("No orders found for user: " + username);
            return;
        }
        
        System.out.println("\n=== Order History for " + username + " ===");
        try (Scanner fileScanner = new Scanner(orderFile)) {
            while (fileScanner.hasNextLine()) {
                System.out.println(fileScanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error reading order history for " + username);
        }
    }

    protected void searchOrdersByItem(Scanner in) {
        System.out.print("\nEnter item name to search for (e.g., Computer, Keyboard, Mouse): ");
        String itemName = in.nextLine().trim();
    
        System.out.println("\n=== Orders for " + itemName + " ===");
    
        try (Scanner fileScanner = new Scanner(new File("orders.txt"))) {
            boolean found = false;
            int orderCount = 0;
            double totalRevenue = 0.0;
    
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
    
                if (parts.length >= 4 && parts[3].equalsIgnoreCase(itemName)) {
                    if (!found) {
                        // Print table header only once when first match is found
                        System.out.println("+-------+--------------+--------------+-----------------+----------+-----------------+----------------------+--------------+--------------+");
                        System.out.printf("| %-5s | %-12s | %-12s | %-15s | %-8s | %-15s | %-20s | %-12s | %-12s |\n",
                            "No", "Order ID", "Date", "Customer", "Qty", "Subtotal(RM)", "Payment", "Discount(RM)", "Total(RM)"
                        );
                        System.out.println("+-------+--------------+--------------+-----------------+----------+-----------------+----------------------+--------------+--------------+");
                        found = true;
                    }
    
                    orderCount++;
    
                    String orderId = parts[1];
                    String date = parts[2];
                    String customer = parts[0];
                    String quantity = parts[4];
                    String subtotal = parts[5];
                    String payment = (parts.length > 6 ? parts[6] : "N/A");
                    String discountStr = (parts.length > 7 && !parts[7].equals("None") ?
                                          String.format("%.2f", calcdiscount(parts)) : "-");
                    double totalPrice = calculateOrderTotal(parts);
                    totalRevenue += totalPrice;
    
                    System.out.printf(
                        "| %-5s | %-12s | %-12s | %-15s | %-8s | %-15s | %-20s | %-12s | %-12.2f |\n",
                        orderCount, orderId, date, customer, quantity, subtotal, payment, discountStr, totalPrice
                    );
                }
            }
    
            if (!found) {
                System.out.println("No orders found for item: " + itemName);
            } else {
                System.out.println("+--------------------------------------------------------------------------------------------------------------------------+--------------+");
                System.out.printf("| %-120s   %-12d |\n", "Total Orders", orderCount);
                System.out.printf("| %-120s   %-12.2f |\n", "Total Revenue(RM)", totalRevenue);
                System.out.println("+--------------------------------------------------------------------------------------------------------------------------+--------------+");
            }
    
        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not read orders file.");
        } catch (Exception e) {
            System.out.println("Error processing orders: " + e.getMessage());
        }
    }
    
    protected void printOrderTableHeader() {
        System.out.println("+------------+--------------+-----------------+----------------------+-----------------+-----------------+-----------------+");
        System.out.printf("| %-10s | %-12s | %-15s | %-20s | %-15s | %-15s | %-15s |\n", 
                "Order ID", "Date", "Customer", "Payment", "SubTotal(RM)","Discount(RM)", "GrandTotal(RM)");
        System.out.println("+------------+--------------+-----------------+----------------------+-----------------+-----------------+-----------------+");
    }

    protected void printOrderAsTableRow(String[] parts, ArrayList<String[]> allOrders, ArrayList<String> displayedOrderIds) {
        String orderId = parts[1];
    
        // Skip if already displayed
        if (displayedOrderIds.contains(orderId)) {
            return;
        }
    
        String username = parts[0];
        String date = parts[2];
        String payment = parts[6];
    
        double subtotalSum = 0;
        double discountSum = 0;
        double totalSum = 0;
    
        for (String[] order : allOrders) {
            if (order[1].equals(orderId)) {
                double subtotal = Double.parseDouble(order[5]);
                double discount = calcdiscount(order);
                double total = calculateOrderTotal(order);
    
                subtotalSum += subtotal;
                discountSum += discount;
                totalSum += total;
            }
        }
    
        System.out.printf("| %-10s | %-12s | %-15s | %-20s | %-15.2f | %-15.2f | %-15.2f |\n",
                orderId, date, username.length() > 15 ? username.substring(0, 12) + "..." : username,
                payment, subtotalSum, discountSum, totalSum);
    
        displayedOrderIds.add(orderId);
    }
    
}