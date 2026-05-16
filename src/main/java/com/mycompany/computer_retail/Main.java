/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

 package com.mycompany.computer_retail;
 import java.io.*;
 import java.util.*;
 /**
  *
  * @author user
  */
 public class Main {
     public static UserManager userManager = new UserManager();
     public static ArrayList<Item> storeItems = new ArrayList<>();
 
     public static void main(String[] args) {
         try(Scanner in = new Scanner(System.in)){
             User currentUser;
             
             int choice;
             do {
                 System.out.println("\n=== WELCOME TO COMPUTER RETAIL SYSTEM ===");
                 System.out.println("1. Login");
                 System.out.println("2. Register");
                 System.out.println("3. Exit");
                 System.out.print("Choose an option: ");
 
                 try{
                     choice = in.nextInt();
                     in.nextLine();
 
                     switch (choice) {
                         case 1:
                             currentUser = userManager.login(in);
                             if(currentUser != null){
                                 currentUser.viewMenu(in);
                             }
                             break;
 
                         case 2:
                             userManager.registerCustomer(in);
                             break;
 
                         case 3:
                             System.out.println("Thank you for visiting!");
                             break;
 
                         default:
                             System.out.println("Invalid choice!");
                     }
                 }catch (InputMismatchException e){
                     System.out.println("Invalid input. Please enter a number.");
                     in.nextLine(); 
                     choice = -1;
                 }
             }while (choice != 3);
         } 
     }
     
     public static void loadMenu() {
         String filename = "items.txt";
         File file = new File(filename);
         storeItems.clear();
     
         // If file doesn't exist, create it and add default items
         if (!file.exists()) {
             try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                 writer.println("P1001,Laptop,2500.00,10,Electronics,1 Year");
                 writer.println("P1002,Keyboard,120.50,15,Accessories,6 Months");
                 writer.println("P1003,Mouse,60.00,20,Accessories,6 Months");
             } catch (IOException e) {
                 System.out.println("Error creating file: " + e.getMessage());
             }
         }
     
         // Load items from file
         try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
             String line;
             while ((line = reader.readLine()) != null) {
                 String[] parts = line.split(",", 6); // limit to 6 parts
                 String id = parts[0].trim();
                 String name = parts[1].trim();
                 double price = Double.parseDouble(parts[2].trim());
                 int quantity = Integer.parseInt(parts[3].trim());
                 String category = parts[4].trim();
                 String warranty = parts[5].trim();
                 
                 storeItems.add(new Item(id, name, price, quantity, category, warranty));
             }
         } catch (IOException e) {
             System.out.println("Error reading file: " + e.getMessage());
         }
 
         adjustStockBasedOnAllCarts();
     }
     
     // stock (excluded item in user cart)
     public static void adjustStockBasedOnAllCarts() {
         File folder = new File(".");
         File[] cartFiles = folder.listFiles((dir, name) -> name.endsWith("_cart.txt"));
         if (cartFiles == null) return;
     
         for (File file : cartFiles) {
             try (Scanner reader = new Scanner(file)) {
                 while (reader.hasNextLine()) {
                     String[] parts = reader.nextLine().split(",");
                     String itemId = parts[0];
                     int quantity = Integer.parseInt(parts[1]);         
     
                     for (Item item : storeItems) {
                         if (item.getItemId().equals(itemId)){
                             item.setQuantityAvailable(item.getQuantityAvailable() - quantity);
                             break;
                         }
                     }
                 }
             } catch (Exception e) {
                 System.out.println("Error reading cart file: " + file.getName());
             }
         }
     }
     
     
     public static void updateItemFile() {
         File folder = new File(".");
         File[] cartFiles = folder.listFiles((dir, name) -> name.endsWith("_cart.txt"));
         if (cartFiles == null) return;
     
         // stock (involved item in user cart)
         for (File file : cartFiles) {
             try (Scanner reader = new Scanner(file)) {
                 while (reader.hasNextLine()) {
                     String[] parts = reader.nextLine().split(",");
                     String itemId = parts[0];
                     int quantity = Integer.parseInt(parts[1]);         
     
                     for (Item item : storeItems) {
                         if (item.getItemId().equalsIgnoreCase(itemId)) {
                             item.setQuantityAvailable(item.getQuantityAvailable() + quantity);
                             break;
                         }
                     }
                 }
             } catch (Exception e) {
                 System.out.println("Error reading cart file: " + file.getName());
             }
         }
 
         try (BufferedWriter writer = new BufferedWriter(new FileWriter("items.txt"))) {
             for (Item item : Main.storeItems) {
                 String line = item.getItemId() + "," + item.getName() + "," + item.getPrice() + "," +
                               item.getQuantityAvailable() + "," + item.getCategory() + "," + item.getWarranty();
                 writer.write(line);
                 writer.newLine();
             }
         } 
         catch (IOException e) {
             System.out.println("Error writing to file: " + e.getMessage());
         }
     }
 }