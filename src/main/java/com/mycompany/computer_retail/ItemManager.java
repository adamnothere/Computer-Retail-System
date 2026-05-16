package com.mycompany.computer_retail;

import java.util.*;

public class ItemManager {

    public static void displayItems(ArrayList<Item> items) {
        System.out.println("\n=== Item List ===");
        System.out.println("---------------------------------------------------------------------------------------");
        System.out.println("| No | Items         | Item ID  | Price (RM) | Category    | Warranty  | In Stock     |");
        System.out.println("---------------------------------------------------------------------------------------");

        int count = 1;
        for (Item item : items) {
            item.displayFormattedRow(count++);
        }

        System.out.println("---------------------------------------------------------------------------------------");
    }

    public static Item getItemById(ArrayList<Item> items, String id) {
        for (Item item : items) {
            if (item.getItemId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    public static void manageItemsMenu(Scanner scanner) {
        int choice = 0;
        do {
            Main.loadMenu();
            viewItems();
            System.out.println("\n=== Item Management ===");
            System.out.println("1. Add Item");
            System.out.println("2. Update Item");
            System.out.println("3. Remove Item");
            System.out.println("4. Return to Admin Menu");
            System.out.print("Choose an option: ");
            
            try {
                choice = scanner.nextInt();
            } catch (Exception e){
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); 
                continue;
            }

            switch (choice) {
                
                case 1:
                    viewItems();
                    ItemManager.addItemToStock(scanner);
                    break;
                case 2:
                    viewItems();
                    ItemManager.updateItemToStock(scanner);
                    break;
                case 3:
                    viewItems();
                    ItemManager.removeItemFromStock(scanner);
                    break;
                case 4:
                    System.out.println("Returning to Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice!");
                    manageItemsMenu(scanner);
            }
        } while (choice != 4);
    }

    private static void viewItems() {
        Main.loadMenu();
        ItemManager.displayItems(Main.storeItems);
    }

    private static void addItemToStock(Scanner in) {
        System.out.println("Enter item details: ");
        in.nextLine();
        String name = "";
        boolean valid = false;

        do {
            System.out.print("Item Name: ");
            name = in.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Item Name cannot be empty. Please try again.");
            } else {
                boolean itemExistsInFile = isItemNameExistInFile(name);
                if (itemExistsInFile) {
                    System.out.println("Item name already exists in the system. Please enter a new item name.");
                } else {
                    valid = true;
                }
            }
        } while (!valid);
    
        String itemId;
        boolean validItemId = false;
        do {
            System.out.print("Item ID: ");
            itemId = in.nextLine().trim();
            if (itemId.isEmpty()) {
                System.out.println("Item ID cannot be empty. Please try again.");
            } else {
                boolean itemExistsInFile = isItemIdExistInFile(itemId);
                if (itemExistsInFile) {
                    System.out.println("Item ID already exists in the system. Please enter a unique Item ID.");
                } else {
                    validItemId = true;
                }
            }
        } while (!validItemId);
    
        double price = 0;
        do {
            try {
                System.out.print("Price: RM");
                price = in.nextDouble();
                in.nextLine();
                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid price.");
                in.nextLine();
                valid = false;
            }
        } while (!valid);
    
        int quantity = 0;
        do {
            try {
                System.out.print("Quantity: ");
                quantity = in.nextInt();
                in.nextLine();
                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid quantity.");
                in.nextLine();
                valid = false;
            }
        } while (!valid);
    
        String category;
        do {
            System.out.print("Category: ");
            category = in.nextLine();
    
            if (category == null || category.isEmpty()) {
                System.out.println("Item category cannot be null or empty.");
            }
        } while (category == null || category.isEmpty());
    
        String warranty;
        do {
            System.out.print("Warranty: ");
            warranty = in.nextLine();
    
            if (warranty == null || warranty.isEmpty()) {
                System.out.println("Item warranty cannot be null or empty.");
            }
        } while (warranty == null || warranty.isEmpty());
    
        Main.storeItems.add(new Item(itemId, name, price, quantity, category, warranty));
        System.out.println("Item added to stock.");
    
        Main.updateItemFile();
    }
    
    private static boolean isItemNameExistInFile(String itemName) {
        for (Item item : Main.storeItems) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isItemIdExistInFile(String itemId) {
        for (Item item : Main.storeItems) {
            if (item.getItemId().equalsIgnoreCase(itemId)) {
                return true;
            }
        }
        return false;
    }
    
    private static void updateItemToStock(Scanner in) {
        in.nextLine();
        System.out.print("\nEnter the Item ID of the item you want to update: ");
        String itemId = in.nextLine().trim();
        
        // Find the item with the given Item ID
        Item itemToUpdate = null;
        for (Item item : Main.storeItems) {
            if (item.getItemId().equalsIgnoreCase(itemId)) {
                itemToUpdate = item;
                break;
            }
        }
        
        // If item not found
        if (itemToUpdate == null) {
            System.out.println("Item ID not found in the inventory.");
            return;
        }
    
        System.out.println("\nCurrent item details:");
        System.out.println("1. Name: " + itemToUpdate.getName());
        System.out.println("2. Item ID: " + itemToUpdate.getItemId());
        System.out.println("3. Price: RM" + itemToUpdate.getPrice());
        System.out.println("4. Quantity: " + itemToUpdate.getQuantityAvailable());
        System.out.println("5. Category: " + itemToUpdate.getCategory());
        System.out.println("6. Warranty: " + itemToUpdate.getWarranty());
        
        int fieldChoice = 0;
        boolean valid;
        
        do {
            try {
                System.out.print("\nEnter the field number you want to update (1-6): ");
                fieldChoice = in.nextInt(); 
                in.nextLine(); 
                valid = true;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number from the menu.");
                in.nextLine();
                valid = false;
            }
        } while (!valid);
        
        if (fieldChoice <= 0 || fieldChoice > 6) {
            System.out.println("Update cancelled.");
            return;
        }
        
        switch (fieldChoice) {
            case 1:
                String name = "";
                valid = false;

                do {
                    System.out.print("Enter new name: ");
                    name = in.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Item Name cannot be empty. Please try again.");
                    } else {
                        boolean itemExistsInFile = isItemNameExistInFile(name);
                        if (itemExistsInFile) {
                            System.out.println("Item name already exists in the system. Please enter a new item name.");
                        } else {
                            itemToUpdate.setName(name);
                            valid = true;
                        }
                    }
                } while (!valid);
                break;
            case 2:
                String id = "";
                valid = false;

                do {
                    System.out.print("Enter new Item ID: ");
                    id = in.nextLine().trim();
                    if (id.isEmpty()) {
                        System.out.println("Item ID cannot be empty. Please try again.");
                    } else {
                        boolean itemExistsInFile = isItemIdExistInFile(id);
                        if (itemExistsInFile) {
                            System.out.println("Item ID already exists in the system. Please enter a unique Item ID.");
                        } else {
                            itemToUpdate.setItemId(id);
                            valid = true;
                        }
                    }
                } while (!valid);
                break;
            case 3:
                double newPrice = 0; 
                do {
                    try {
                        System.out.print("Enter new price: RM");
                        newPrice = in.nextDouble(); 
                        in.nextLine(); 
                        valid = true;
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Please enter a valid price.");
                        in.nextLine();
                        valid = false;
                    }
                } while (!valid);
                
                itemToUpdate.setPrice(newPrice);
                break;
            case 4:
                int newQuantity = 0; 
                do {
                    try {
                        System.out.print("Enter new base stock quantity (excluding items in carts): ");
                        newQuantity = in.nextInt(); 
                        in.nextLine(); 
                        valid = true;
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Please enter a valid quantity.");
                        in.nextLine();
                        valid = false;
                    }
                } while (!valid);
                
                itemToUpdate.setQuantityAvailable(newQuantity);
                break;
            case 5:
                System.out.print("Enter new category: ");
                String newCategory = in.nextLine();
                if (!newCategory.isEmpty()) {
                    itemToUpdate.setCategory(newCategory);
                }
                break;
            case 6:
                System.out.print("Enter new warranty: ");
                String newWarranty = in.nextLine();
                if (!newWarranty.isEmpty()) {
                    itemToUpdate.setWarranty(newWarranty);
                }
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }
        
        // Update the item file
        Main.updateItemFile();
        
        System.out.println("Item updated successfully!");
    }
     
    private static void removeItemFromStock(Scanner in) {
        if (Main.storeItems.isEmpty()) {
            System.out.println("There are no items to remove.");
            return;
        }
    
        String itemId;
        in.nextLine();
        // Get valid itemId from user
        do {
            System.out.print("Enter Item ID to remove: ");
            itemId = in.nextLine().trim(); 
            if (itemId.isEmpty()) {
                System.out.println("Item ID cannot be empty. Please try again.");
            }
        } while (itemId.isEmpty());
    
        // Search for the item with the entered itemId
        Item itemToRemove = null;
        for (Item item : Main.storeItems) {
            if (item.getItemId().equalsIgnoreCase(itemId)) {
                itemToRemove = item;
                break;
            }
        }
    
        if (itemToRemove == null) {
            System.out.println("Item with the provided ID does not exist.");
            return;
        }
    
        // Display the item details that are going to be removed
        System.out.println("\nYou are about to remove this item:");
        System.out.println("Name: " + itemToRemove.getName());
        System.out.println("Price: RM" + itemToRemove.getPrice());
        System.out.println("Category: " + itemToRemove.getCategory());
    
        // Confirm removal
        System.out.print("Are you sure you want to remove this item? (Y/N): ");
        String confirm = in.next().toUpperCase();
        in.nextLine(); // Consume the reMaining newline
    
        if (confirm.equalsIgnoreCase("Y")) {
            Main.storeItems.remove(itemToRemove); // Remove the item from the list
            System.out.println("Item removed successfully!");
            Main.updateItemFile();
        }
        else {
            System.out.println("Item removal cancelled.");
        }
    }
    

}