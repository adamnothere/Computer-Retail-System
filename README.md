# Computer Retail System

A Java-based console application designed to manage a computer retail store's daily operations. Built using robust Object-Oriented Programming (OOP) principles, this system handles user authentication, multi-tier user role menus, inventory management, dynamic shopping carts, file-based persistence, and checkout operations.

---

## 👥 User Roles & Access Control

The application implements a strict role-based access control system using an inheritance hierarchy:

1. **Customer**: Can browse the component catalog, add/remove items in their cart, view order history, apply promotional discount codes, and process payments.
2. **Store Assistant**: An employee role capable of viewing all registered customer profiles, inspecting orders, and searching order histories.
3. **Manager**: An administrative employee role with all privileges of a Store Assistant, plus the authority to manage stock levels (Add/Update/Remove items), manage promotional discount codes, and generate comprehensive sales reports.

---

## 🚀 Key Features

### 🔐 Authentication & Security
* **Regex Verification**: Enforces secure data entry for usernames, emails, and complex passwords during registration.
* **Persistent User Storage**: Automatically loads and saves user accounts to a flat file database (`users.txt`).
* **Default Admin Provisions**: Auto-generates default fallback manager (`manager`) and assistant (`assist`) accounts if none exist.

### 📦 Inventory & Item Management
* **Dynamic Catalog Tracking**: Monitors core hardware product lines using details like item ID, name, price, category, warranty info, and live stock quantities.
* **File Synced Stock Control**: Modifying or removing products automatically updates the backend system state storage (`items.txt`).

### 🛒 Shopping Cart & Checkout Flow
* **Interactive Cart Sessions**: Tracks items and quantities safely inside custom user sessions. 
* **Live Calculations**: Instantly sums sub-totals, deducts validated promotional savings, and computes final transaction values.
* **Payment Processing Simulation**: Processes financial checking through multiple mediums: Credit Card, Debit Card, and interactive **Touch 'n Go eWallet** simulation with mock QR codes.

---

## 📂 Architecture & Project Structure

The project code is fully modular, adhering to clean OOP design principles:

### Core System Management
* **`Main.java`**: The primary engine containing the main interactive console execution loop and central file synchronization utilities.
* **`UserManager.java`**: Controls user signups, sign-ins, verification matching, and `users.txt` state management.
* **`ItemManager.java`**: Hosts administrative inventory manipulation menus and catalog rendering logic.
* **`DiscountManager.java`**: Validates code allocations, markdown percentage matches, and manages `discounts.txt`.

### Data Models & Classes
* **`User.java`**: The abstract root class establishing credentials and forcing menu polymorphism.
* **`Customer.java`**: Manages personal shopping cart instances, order histories, and client interaction rules.
* **`Employee.java`**: An abstract extension of `User` providing common administrative viewing utilities.
* **`StoreAssistant.java`**: Implements specialized assistant dashboard menus.
* **`Manager.java`**: Extends employee functions with exclusive reports generation and database manipulation controls.
* **`Item.java` / `CartItem.java`**: Represents standalone products and active cart line items respectively.
* **`ShoppingCart.java`**: Manages operational logic for changing quantities and handling local persistence (`[username]_cart.txt`).
* **`PaymentMethod.java`**: Contains logic for card processing and generation of eWallet QR codes.

---

## 🛠️ Prerequisites & Setup

### Requirements
* **Java Development Kit (JDK)**: Version 8 or higher (JDK 11 / 17 or higher recommended).
* **IDE**: NetBeans, IntelliJ IDEA, Eclipse, or any terminal environment.

### How to Run via Command Line

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/adamnothere/Computer-Retail-System.git](https://github.com/adamnothere/Computer-Retail-System.git)
   cd Computer-Retail-System