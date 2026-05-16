package com.mycompany.computer_retail;

import java.io.*;
import java.text.DecimalFormat;
import java.util.*;

public class DiscountManager {
    public static void manageDiscountCodesMenu(Scanner scanner) {
        int choice = 0;
        do {
            System.out.println("\n=== Discount Code Management ===");
            System.out.println("1. Add New Discount Code");
            System.out.println("2. View Active Discount Codes");
            System.out.println("3. Remove Discount Code");
            System.out.println("4. Return to Admin Menu");
            System.out.print("Choose an option: ");
            
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); 
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
                continue;
            }
    
            switch (choice) {
                case 1:
                    addDiscountCode(scanner);
                    break;
                case 2:
                    viewDiscountCodes();
                    break;
                case 3:
                    removeDiscountCode(scanner);
                    break;
                case 4:
                    System.out.println("Returning to Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

    private static void addDiscountCode(Scanner scanner) {
        System.out.println("\n=== Add New Discount Code ===");
        
        // Get discount code
        System.out.print("Enter discount code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        
        // Check if code already exists
        if (isDiscountCodeExists(code)) {
            System.out.println("This discount code already exists!");
            return;
        }
        
        // Get discount rate
        double rate = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print("Enter discount rate (e.g., 0.15 for 15%): ");
            try {
                rate = scanner.nextDouble();
                scanner.nextLine(); 
                
                if (rate <= 0 || rate >= 1) {
                    System.out.println("Please enter a value between 0 and 1 (exclusive).");
                } else {
                    valid = true;
                }
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
            }
        }
        
        // Save to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("discounts.txt", true))) {
            writer.write(code + "," + rate);
            writer.newLine();
            System.out.println("Discount code added successfully!");
        } catch (IOException e) {
            System.out.println("Error saving discount code: " + e.getMessage());
        }
    }
    
    private static void viewDiscountCodes() {
        System.out.println("\n==== Active Discount Codes ====");
        System.out.println("----------------------------------");
        System.out.println("| Code       | Discount Rate     |");
        System.out.println("----------------------------------");
        
        DecimalFormat df = new DecimalFormat("0%");
        
        try (Scanner fileScanner = new Scanner(new File("discounts.txt"))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String code = parts[0];
                    double rate = Double.parseDouble(parts[1]);
                    System.out.printf("| %-10s | %-17s |\n", code, df.format(rate));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No discount codes found.");
        } catch (Exception e) {
            System.out.println("Error reading discount codes: " + e.getMessage());
        }
        System.out.println("----------------------------------");
    }
    
    private static void removeDiscountCode(Scanner scanner) {
        viewDiscountCodes();
        
        System.out.print("\nEnter discount code to remove: ");
        String codeToRemove = scanner.nextLine().trim().toUpperCase();
        
        if (!isDiscountCodeExists(codeToRemove)) {
            System.out.println("Discount code not found!");
            return;
        }
        
        // Read all codes and filter out the one to remove
        List<String> remainingCodes = new ArrayList<>();
        try (Scanner fileScanner = new Scanner(new File("discounts.txt"))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 2 && !parts[0].equalsIgnoreCase(codeToRemove)) {
                    remainingCodes.add(line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No discount codes found.");
            return;
        }
        
        // Write remaining codes back to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("discounts.txt"))) {
            for (String code : remainingCodes) {
                writer.write(code);
                writer.newLine();
            }
            System.out.println("Discount code removed successfully!");
        } catch (IOException e) {
            System.out.println("Error updating discount codes: " + e.getMessage());
        }
    }
    
    private static boolean isDiscountCodeExists(String code) {
        try (Scanner fileScanner = new Scanner(new File("discounts.txt"))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 2 && parts[0].equalsIgnoreCase(code)) {
                    return true;
                }
            }
        } catch (FileNotFoundException e) {
            return false;
        }
        return false;
    }
}
