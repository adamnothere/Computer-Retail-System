/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.computer_retail;
import java.util.* ;
import java.io.*;
/**
 *
 * @author user
 */
public class UserManager {
    
    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-zA-Z])\\S{8,}$";
    private static final String EMAIL_REGEX = "^(?!.*\\.\\.)[A-Za-z0-9](?!.*\\.\\.)[A-Za-z0-9._%+-]*@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final String USER_REGEX = "^[a-zA-Z0-9._]{4,20}$";
    private ArrayList<User> users = new ArrayList<>();
    private final String FILE_NAME = "users.txt";

    public ArrayList<User> getUsers() {
        return users;
    }

    public UserManager() {
        loadUsersFromFile();

        if(!assistantExists()){
            users.add(new StoreAssistant("assist", "assist123", "assist@gmail.com"));
            saveUsersToFile();
        }

        if(!managerExists()){
            users.add(new Manager("manager", "manager123", "manager@gmail.com"));
            saveUsersToFile();
        }
    }

    public boolean managerExists(){
        for (User u : users){
            if (u instanceof Manager) return true;
        }
        return false;
    }

    public boolean assistantExists(){
        for (User u : users){
            if (u instanceof StoreAssistant) return true;
        }
        return false;
    }
    
    public void registerCustomer(Scanner in) {
        System.out.println("\n=== REGISTER CUSTOMER ===");
    
        String username = getValidInput(in, "username", USER_REGEX, 
            "Username must be 4-20 characters, only letters, numbers, dot or underscore.");
        if (username == null) return;  
    
        
        String password = getValidInput(in, "password", PASSWORD_REGEX,
            "Password must be at least 8 characters with letters and numbers.");
        if (password == null) return;  
    
        String email = getValidInput(in, "email", EMAIL_REGEX,
            "Invalid email format. Please use format: name@example.com.");
        if (email == null) return;  
    
        Customer newCustomer = new Customer(username, password, email);
        users.add(newCustomer);
        saveUsersToFile();
        System.out.println("Customer registration successful!");
    }
       
    public void registerAssistant(Scanner in) {
        System.out.println("\n=== REGISTER STORE ASSISTANT ===");
    
        String username = getValidInput(in, "username", USER_REGEX, 
            "Username must be 4-20 characters, only letters, numbers, dot or underscore.");
        if (username == null) return;  
    
        
        String password = getValidInput(in, "password", PASSWORD_REGEX,
            "Password must be at least 8 characters with letters and numbers.");
        if (password == null) return;  

        String email = getValidInput(in, "email", EMAIL_REGEX,
            "Invalid email format. Please use format: name@example.com.");
        if (email == null) return;  
    
        StoreAssistant newAssitant = new StoreAssistant(username, password, email);
        users.add(newAssitant);
        saveUsersToFile();
        System.out.println("Store assistant registration successful!");
    }   
    
    public User login(Scanner in){
        System.out.println("\n=== LOGIN ===");        
        System.out.print("Enter username: ");
        String username = in.nextLine().trim();

        if(username.isEmpty()){
            System.out.println("Username cannot be empty.");
            return null;
        }
        
        System.out.print("Enter password: ");
        String password = in.nextLine().trim();

        if(password.isEmpty()){
            System.out.println("Password cannot be empty.");
            return null;
        }
        
        for (User u : users){
            if (u.getUsername().equals(username) && u.getPassword().equals(password)){
                System.out.println("Login successful. Welcome, " + u.getUsername() + "!");
                return u;
            }
        }
        
        System.out.println("Login failed. Invalid credentials.");
        return null;
    }

    private void loadUsersFromFile(){
        File file = new File(FILE_NAME);
        if(!file.exists()){
            try{
                file.createNewFile();
                System.out.println("Created new users.txt file");
            }catch (IOException e){
                System.out.println("Could not create users.txt");
            }
            return;
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    String role = parts[0];
                    String username = parts[1];
                    String password = parts[2];
                    String email = parts[3];
                    
                    switch(role) {
                        case "Manager":
                            users.add(new Manager(username, password, email));
                            break;
                        case "StoreAssistant":
                            users.add(new StoreAssistant(username, password, email));
                            break;
                        default: 
                            users.add(new Customer(username, password, email));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading user file: " + e.getMessage());
        }
    }
    
    private void saveUsersToFile() {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (User u : users) {
                String role;
                if (u instanceof Manager) {
                    role = "Manager";
                } else if (u instanceof StoreAssistant) {
                    role = "StoreAssistant";
                } else {
                    role = "Customer";
                }
                
                writer.write(role + "|" + u.getUsername() + "|" + u.getPassword() + "|" + u.getEmail());
                writer.newLine();
            }
            writer.flush();
        } catch (IOException e) {
            System.out.println("Failed to save users to file.");
        }
    }
    
    private String getValidInput(Scanner in, String field, String regex, String errorMsg) {
        while (true) {
            System.out.printf("Enter %s (or press Enter to cancel): ", field);
            String input = in.nextLine().trim();
    
            // If user presses Enter without typing, cancel the process
            if (input.isEmpty()) return null;
    
            // Validate input based on regex
            if (!input.matches(regex)) {
                System.out.println(errorMsg);
                continue;
            }
    
            // If username is being entered, check if it already exists
            if (field.equals("username") && users.stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(input))) {
                System.out.println("Username already exists!");
                continue;
            }
    
            return input;
        }
    }
}
