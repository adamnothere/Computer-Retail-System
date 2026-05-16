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
public class Customer extends User {
    private ShoppingCart cart;

    public Customer(String username, String password, String email) {
        super(username, password, email);
        this.cart = new ShoppingCart();
    }
    
    //Getters

    public ShoppingCart getCart() {
        return cart;
    }

    
    @Override 
    public void viewMenu(Scanner in){
        int choice = -1;
        
        do{
            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. Catalogue");
            System.out.println("2. View Cart");
            System.out.println("3. Checkout");
            System.out.println("4. Order History");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");
            
            try {
                choice = in.nextInt(); 
                in.nextLine(); 
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number from the menu.");
                in.nextLine(); 
                continue; 
            }
            
            switch(choice){
                case 1:
                    Main.loadMenu();
                    cart.loadCart(getUsername());
                    viewItems(in);
                    System.out.println("Returning ...");
                    break;
                    
                case 2:
                    Main.loadMenu();
                    cart.loadCart(getUsername());
                    viewCartWithPrompt(in);
                    break;
                    
                case 3:
                    Main.loadMenu();
                    cart.loadCart(getUsername());
                    cart.checkout(in, getUsername());
                    break;
                    
                case 4: 
                    viewOrderHistory();
                    break;
                    
                case 5:
                    System.out.println("Logging out ...");
                    break;
                    
                default:
                    System.out.println("Invalid choice. Please enter a valid number.");
            }
        }while (choice != 5);
    }
        
    private void viewItems(Scanner in) {
        int sortChoice = -1;
        
        do {
            System.out.println("\n=== View Catalogue ===");
            System.out.println("1. Sort By Category");
            System.out.println("2. Sort By Price (Low to High)");
            System.out.println("3. Sort By Name (A-Z)");
            System.out.println("4. Back to Menu");
            System.out.print("Choose an option: ");
            
            try {
                sortChoice = in.nextInt();
                in.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number from the menu.");
                in.nextLine();
                continue;
            }
            
            List<Item> itemsToDisplay = new ArrayList<>(Main.storeItems);
            
            switch(sortChoice) {
                case 1:
                    itemsToDisplay.sort(Comparator.comparing(Item::getCategory));
                    break;
                case 2:
                    itemsToDisplay.sort(Comparator.comparingDouble(Item::getPrice));
                    break;
                case 3:
                    itemsToDisplay.sort(Comparator.comparing(Item::getName));
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    continue;
            }
            
            if (sortChoice >= 1 && sortChoice <= 4) {
                ItemManager.displayItems(new ArrayList<>(itemsToDisplay));
                promptAddToCart(in);
            }
            
        } while (sortChoice != 4);
    }
    
    private void promptAddToCart(Scanner in) {
        String choiceAdd;
        do {
            System.out.print("\nWould you like to add an item to your cart? (Y/N): ");
            choiceAdd = in.nextLine().toUpperCase();

            if (!choiceAdd.equals("Y") && !choiceAdd.equals("N")) {
                System.out.println("Invalid input. Please enter 'Y' or 'N'.");
            }
        } while (!choiceAdd.equals("Y") && !choiceAdd.equals("N"));

        if (choiceAdd.equals("Y")) {
            String itemId;
            int qty = 0;
            boolean valid = false;
            
            do {
                System.out.print("Enter Item ID to add: ");
                itemId = in.nextLine().trim(); 
                if (itemId.isEmpty()) {
                    System.out.println("Item ID cannot be empty. Please try again.");
                }
            } while (itemId.isEmpty());

            do {
                try {
                    for (Item item : Main.storeItems) {
                        if (item.getItemId().equalsIgnoreCase(itemId)) {
                            System.out.println("Item Name: " + item.getName());
                            break;
                        }
                    }
                    System.out.print("Enter quantity: ");
                    qty = in.nextInt(); 
                    in.nextLine(); 
                    valid = true;
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    in.nextLine(); 
                    valid = false;
                }
            } while (!valid);

            Item selectedItem = null;
            for (Item item : Main.storeItems) {
                if (item.getItemId().equalsIgnoreCase(itemId)) {
                    selectedItem = item;
                    break;
                }
            }

            if (selectedItem != null && qty <= selectedItem.getQuantityAvailable()) {
                cart.addItem(selectedItem, qty);
                selectedItem.setQuantityAvailable(selectedItem.getQuantityAvailable() - qty);
                System.out.println("Item added to cart!");
                cart.saveCart(getUsername());  
            } else {
                System.out.println("Item not found or insufficient stock.");
            }
        }
    }
    
    private void viewCartWithPrompt(Scanner in) {
        int choice = -1; 
        boolean filled = cart.viewCart();

        if(filled) {
            do{
                System.out.println("\n====== Cart ======");
                System.out.println("1. Add Items");
                System.out.println("2. Remove Items");
                System.out.println("3. Back");
                System.out.print("Choose an option: ");
                
                try {
                    choice = in.nextInt(); 
                    in.nextLine(); 
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number from the menu.");
                    in.nextLine(); 
                    continue; 
                }
                
                switch(choice){
                    case 1:
                        Main.loadMenu();
                        cart.loadCart(getUsername());
                        addItems(in);
                        break;
                        
                    case 2:
                        Main.loadMenu();
                        cart.loadCart(getUsername());
                        removeItem(in);
                        break;

                    case 3:
                        Main.loadMenu();
                        cart.loadCart(getUsername());
                        System.out.println("Back to customer menu...");
                        break;
                        
                    default:
                        System.out.println("Invalid choice. Please enter a valid number.");
                }
            }while (choice != 3);
        } else {
            return;
        }
    }
    
    private void viewOrderHistory(){
        String filename = getUsername() + "_orders.txt";
        System.out.println("\n=== ORDER HISTORY ===");
        
        try(Scanner filescan = new Scanner(new File(filename))){
            while (filescan.hasNextLine()){
                System.out.println(filescan.nextLine());
            }
        } catch (FileNotFoundException e){
            System.out.println("No order history found.");
        }
    }

    private void addItems(Scanner in){
        viewItems(in);

        if (!cart.isEmpty()) {
            String proceedCheckout;
            do {
                System.out.print("Would you like to proceed to checkout? (Y/N): ");
                proceedCheckout = in.next().toUpperCase();

                if (!proceedCheckout.equals("Y") && !proceedCheckout.equals("N")) {
                    System.out.println("Invalid input. Please enter 'Y' or 'N'");
                }
            } while (!proceedCheckout.equals("Y") && !proceedCheckout.equals("N"));

            if (proceedCheckout.equals("Y")) {
                in.nextLine();
                cart.checkout(in, getUsername());
            } else {
                System.out.println("Returning ...");
            }
        }
    }

    public void removeItem(Scanner in) {
        if (cart.getCartItems().isEmpty()) {
            System.out.println("\n=== Cart Contents ===");
            System.out.println("===========================================");
            System.out.println("|              CART IS EMPTY!             |");
            System.out.println("|   Add some items to start shopping!     |");
            System.out.println("===========================================");
            viewCartWithPrompt(in);
            return;
        }
    
        System.out.println("\n=== Cart Contents ===");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("| Item Id | Item Name      | Price (RM) | Quantity | Subtotal (RM)             |");
        System.out.println("--------------------------------------------------------------------------------");
    
        for (CartItem cartItem : cart.getCartItems()) {
            System.out.printf("| %-7s | %-14s | %-10.2f | %-8d | %-25.2f |\n",
                cartItem.getItem().getItemId(),
                cartItem.getItem().getName(),
                cartItem.getItem().getPrice(),
                cartItem.getQuantity(),
                cartItem.getTotalPrice()
            );
        }
    
        System.out.println("--------------------------------------------------------------------------------");
    
        String choiceAdd;
        do {
            System.out.print("Would you like to remove an item from your cart? (Y/N): ");
            choiceAdd = in.next().toUpperCase();
    
            if (!choiceAdd.equals("Y") && !choiceAdd.equals("N")) {
                System.out.println("Invalid input. Please enter 'Y' or 'N'.");
            }
        } while (!choiceAdd.equals("Y") && !choiceAdd.equals("N"));
    
        if (choiceAdd.equals("Y")) {
            in.nextLine(); 
            String itemId = "";
            boolean valid = false;
            do {
                System.out.print("Enter Item ID to remove: ");
                itemId = in.nextLine().trim();
                if (itemId.isEmpty()) {
                    System.out.println("Item ID cannot be empty. Please try again.");
                } else {
                    valid = true;
                }
            } while (!valid);
    
            CartItem targetCartItem = null;
            for (CartItem cartItem : cart.getCartItems()) {
                if (cartItem.getItem().getItemId().equalsIgnoreCase(itemId)) {
                    targetCartItem = cartItem;
                    break;
                }
            }
    
            if (targetCartItem == null) {
                System.out.println("Item not found in your cart.");
                return;
            }
    
            int qtyToRemove = 0;
            do {
                try {
                    System.out.print("Enter quantity to remove (max " + targetCartItem.getQuantity() + "): ");
                    qtyToRemove = in.nextInt();
                    in.nextLine(); 
    
                    if (qtyToRemove <= 0) {
                        System.out.println("Quantity must be greater than 0.");
                    } else if (qtyToRemove > targetCartItem.getQuantity()) {
                        System.out.println("You only have " + targetCartItem.getQuantity() + " in your cart.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    in.nextLine();
                    qtyToRemove = 0; 
                }
            } while (qtyToRemove <= 0 || qtyToRemove > targetCartItem.getQuantity());
    
            
            if (qtyToRemove == targetCartItem.getQuantity()) {
                cart.removeItem(itemId); 
            } else {
                targetCartItem.setQuantity(targetCartItem.getQuantity() - qtyToRemove);
            }
    
            for (Item item : Main.storeItems) {
                if (item.getItemId().equalsIgnoreCase(itemId)) {
                    item.setQuantityAvailable(item.getQuantityAvailable() + qtyToRemove);
                    break;
                }
            }
    
            cart.saveCart(getUsername());
            Main.updateItemFile();
            System.out.println("Item successfully updated in cart.");
        }
    }
}