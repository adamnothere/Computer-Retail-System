package com.mycompany.computer_retail;

import java.util.InputMismatchException;
import java.util.Scanner;

public class StoreAssistant extends Employee {
    public StoreAssistant(String username, String password, String email) {
        super(username, password, email);
    }

    @Override
    public void viewMenu(Scanner in) {
        int choice = -1;
        Main.loadMenu();

        do {
            System.out.println("\n====== Store Assistant Menu ======");
            System.out.println("1. View List of Customers");
            System.out.println("2. View Orders");
            System.out.println("3. Search Orders");
            System.out.println("4. Logout");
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
                    listAllCustomers();
                    break;
                case 2:
                    viewOrders(in);
                    break;
                case 3:
                    searchOrdersMenu(in);
                    break;
                case 4:
                    System.out.println("Logging out...");
                    Main.storeItems.clear();
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

   
}