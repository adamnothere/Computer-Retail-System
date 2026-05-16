package com.mycompany.computer_retail;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PaymentMethod {
    public static String handlePayment(Scanner in, double grandtotal) {
        String paymentMethod = "";
        while (true){
            System.out.println("\nPlease select a payment method:");
            System.out.println("1. Debit Card");
            System.out.println("2. Credit Card");
            System.out.println("3. Touch 'n Go eWallet");
            System.out.print("Select preffered payment method: ");
            
            int choice = in.nextInt();
            in.nextLine(); 

            switch (choice) {
                case 1:
                    paymentMethod = "Debit Card";
                    processCardPayment(paymentMethod, in);
                    return paymentMethod;
                case 2:
                    paymentMethod = "Credit Card";
                    processCardPayment(paymentMethod, in);
                    return paymentMethod;
                case 3:
                    paymentMethod = "Touch 'n Go eWallet";
                    processTngPayment(grandtotal, in);
                    return paymentMethod;
                default:
                    System.out.println("Invalid option.");
                    break;
            }
    }
} 

    private static void processCardPayment(String cardType, Scanner in) {
        System.out.print("\nEnter your " + cardType + " details");

        System.out.print("\nCard Number: ");
        String cardNumber = in.nextLine();
        while (!isValidCardNumber(cardNumber)) {
            System.out.print("Invalid card number. Please try again: ");
            cardNumber = in.nextLine();
        }

        String expiryDate = "";
        while (true) {
            System.out.print("Expiry Date (MM/YY): ");
            expiryDate = in.nextLine();
            if (isValidExpiryDate(expiryDate)) {
                break;
            } else {
                System.out.println("Invalid expiry date. Please try again.");
            }
        }

        String cvv = "";
        while (true) {
            System.out.print("CVV:");
            cvv = in.nextLine();
            if (isValidCVV(cvv)) {
                break;
            } else {
                System.out.println("Invalid CVV. Please try again.");
            }
        }

        System.out.println("\n" + cardType + " payment processed successfully!");
    }

    private static boolean isValidCardNumber(String cardNumber) {
        String regex = "^(\\d{4}[- ]?){3}\\d{4}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(cardNumber);
        return matcher.matches();
    }

    private static boolean isValidExpiryDate(String expiryDate) {
        // Check if the expiry date matches MM/YY format
        String regex = "^(0[1-9]|1[0-2])/[0-9]{2}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(expiryDate);
    
        if (!matcher.matches()) {
            return false; 
        }
    
        String[] parts = expiryDate.split("/"); 
        int month = Integer.parseInt(parts[0]);
        int year = Integer.parseInt(parts[1]);
    
        year += 2000;
    
        LocalDate expiry = LocalDate.of(year, month, 1);
                
        LocalDate currentDate = LocalDate.now();
        
        if (expiry.isBefore(currentDate)) {
            return false; // Expiry date is in the past
        }
    
        if (expiry.getYear() == currentDate.getYear() && expiry.getMonthValue() < currentDate.getMonthValue()) {
            return false; // Expiry month is in the past
        }
    
        return true; // Valid expiry date
    }

    private static boolean isValidCVV(String cvv) {
        String regex = "^\\d{3}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(cvv);
        return matcher.matches();
    }

    private static void processTngPayment(double grandtotal, Scanner in) {
        String transactionId = UUID.randomUUID().toString();
        
        String totalAmount = String.format("Total Amount RM: %.2f", grandtotal);
        
        System.out.println("===============================================");
        System.out.println("Touch 'n Go eWallet Payment");
        System.out.println("===============================================");
        System.out.println("Scan the QR code with your Touch 'n Go eWallet app to complete your purchse.\n");
        
        printAsciiQRCode(totalAmount, transactionId);
        
        String userInput = "";
        do {
            System.out.print("\nOnce you have completed the payment, please enter 'done' to confirm: ");
            userInput = in.nextLine().trim().toLowerCase();  

            if ("done".equals(userInput)) {
                System.out.println("Payment successfully received!");
                break;  
            }
            else {
                System.out.println("Invalid input. Please enter 'done' when payment is complete.");
            }
        }while (true);
    }

    private static void printAsciiQRCode(String data, String transactionId) {
        String[] qrCode = {
            "----------- xxxxx   x   xx ------------",
            "|xx  xxxx |xxx       xx xx |xxxx  xxxx|",
            "|xx  xxxxx|  x   x    x  xx|xxxx  xxxx|",
            "|xx  xx  x|  xxxxxx   xxxx |xxxxx  xxx|",
            "----------- x   xx xxx xx  ------------",
            "xx  xxxxx            xx  xxxxx  xxxxx x",
            "xxx     xx|    xxxxxx            xx  xx",
            "xx  |xx xx      xxx  xx  x     x    xxx",
            "xxx              xxxxxxxx  xxxx     xxx",
            "xx  xxxxx  xxxxxxx | xx  xxxxx  xxxxx x",
            "xxxxxx|xx          x     xxxxxxx    X  ",
            "-----------   xx-xxx|xx    --------  xx",
            "|xx  xxxxx| xxx  xx  xx  xx|x xxxx|x xx",
            "|xx  xx  x|  xx  xxx  xx xx|xxx  x|xxxx",
            "|xx  xxxxx|xxx  xx  xx  xx |xx x x|  xx",
            "-----------    xxx       xx-------xx  x"
        };
    
        for (String line : qrCode) {
            System.out.println(line);
        }
        
        System.out.println("-----------------------------------------------------");
        System.out.println("\nTransaction ID: " + transactionId);
        System.out.printf("Total Amount RM: %.2f\n", Double.parseDouble(data.split(":")[1].trim()));  
        System.out.println("=====================================================");
        System.out.println("Please confirm your payment using the app.");
    }             
}
