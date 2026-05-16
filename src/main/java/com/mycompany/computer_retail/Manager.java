package com.mycompany.computer_retail;

import java.io.*;
import java.util.*;

public class Manager extends Employee {
    public Manager(String username, String password, String email) {
        super(username, password, email);
    }

    @Override
    public void viewMenu(Scanner in) {
        int choice = -1;
        Main.loadMenu();

        do {
            System.out.println("\n====== Manager Menu ======");
            System.out.println("1. Manage Items");
            System.out.println("2. Manage Discount Codes");
            System.out.println("3. View List of Customers");
            System.out.println("4. View Orders");
            System.out.println("5. Search Orders");
            System.out.println("6. Generate Sales Report");
            System.out.println("7. Create Store Assistant Account");
            System.out.println("8. Logout"); 
            System.out.print("Choose an option: ");

            try {
                choice = in.nextInt(); 
                in.nextLine(); 
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number from the menu.");
                in.nextLine(); 
                continue; 
            }

            switch (choice) {
                case 1:
                    ItemManager.manageItemsMenu(in);
                    break;
                case 3:
                    listAllCustomers();
                    break;
                case 4:
                    viewOrders(in);
                    break;
                case 5:
                    searchOrdersMenu(in);
                    break;
                case 2:
                    DiscountManager.manageDiscountCodesMenu(in);
                    break;
                case 6:
                    generateSalesReport();
                    break;
                case 7:
                    Main.userManager.registerAssistant(in);
                    break;
                case 8:
                    System.out.println("Logging out...");
                    Main.storeItems.clear();
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 8);
    }

    private void generateSalesReport() {
        System.out.println("\n=== Sales Report ===");
        
        ArrayList<String> itemNames = new ArrayList<>();
        ArrayList<Integer> itemQuantities = new ArrayList<>();
        ArrayList<Double> itemSubtotals = new ArrayList<>();
        ArrayList<Double> itemDiscounts = new ArrayList<>();
        ArrayList<Double> itemGrandTotals = new ArrayList<>();
        
        double totalRevenue = 0.0;

        try (Scanner fileScanner = new Scanner(new File("orders.txt"))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length < 9) {
                    System.out.println("Skipping invalid line: " + line);
                    continue;
                }

                String itemName = parts[3];
                int quantity = Integer.parseInt(parts[4]);
                double subtotal = Double.parseDouble(parts[5]);
                double discount = calcdiscount(parts);
                double grandTotal = calculateOrderTotal(parts);

                // Check if item already exists
                boolean found = false;
                for (int i = 0; i < itemNames.size(); i++) {
                    if (itemNames.get(i).equals(itemName)) {
                        // Update existing item
                        itemQuantities.set(i, itemQuantities.get(i) + quantity);
                        itemSubtotals.set(i, itemSubtotals.get(i) + subtotal);
                        itemDiscounts.set(i, itemDiscounts.get(i) + discount);
                        itemGrandTotals.set(i, itemGrandTotals.get(i) + grandTotal);
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    // New item
                    itemNames.add(itemName);
                    itemQuantities.add(quantity);
                    itemSubtotals.add(subtotal);
                    itemDiscounts.add(discount);
                    itemGrandTotals.add(grandTotal);
                }

                totalRevenue += grandTotal;
            }

            System.out.println("+----------------+------------+--------------+--------------+-----------------+");
            System.out.printf("| %-14s | %-10s | %-11s | %-11s | %-12s |\n", "Product", "Quantity", "Subtotal(RM)", "Discount(RM)", "Grand Total(RM)");
            System.out.println("+----------------+------------+--------------+--------------+-----------------+");

            for (int i = 0; i < itemNames.size(); i++) {
                System.out.printf("| %-14s | %-10d | %-12.2f | %-12.2f | %-15.2f |\n",
                        itemNames.get(i),
                        itemQuantities.get(i),
                        itemSubtotals.get(i),
                        itemDiscounts.get(i),
                        itemGrandTotals.get(i));
            }
            
            System.out.println("+----------------+------------+--------------+--------------+-----------------+");
            System.out.printf("| %-53s       %-15.2f |\n", "Total Sales(RM)", totalRevenue);
            System.out.println("+-----------------------------------------------------------+-----------------+");

        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not read orders file.");
        } catch (Exception e) {
            System.out.println("Error processing orders: " + e.getMessage());
        }
    }
}