# Stock Management System

## Overview
The Stock Management System is a Java-based desktop application designed to manage inventory, customer information, and billing. It helps users keep track of products, stock quantities, and sales efficiently.

## Features
- Add, update, delete, and search products
- Manage customer records
- Generate bills
- Automatic bill number generation
- Stock quantity management
- GST (CGST & SGST) calculation
- MySQL database connectivity using JDBC

## Technologies Used
- Java
- JDBC
- MySQL

## Project Structure
```
src/
├── Main.java
├── Product.java
├── Customer.java
├── Order.java
```

## Database
The project uses MySQL with the following tables:
- Product
- Category
- Customer
- Supplier
- Orders(Sales)
- Orders2(Purchase)
- Transactions(Sales)
- Transactions2(Purchase)

## How to Run
1. Clone this repository.
2. Create the MySQL database.
3. Import the SQL tables.
4. Update the database connection details (username and password) in the Java code.
5. Compile the Java files:
   ```
   javac *.java
   ```
6. Run the application:
   ```
   java Main
   ```

## Future Improvements
- Login system
- Reports and analytics
- Data backup and restore
- Barcode support

## Author
Diksha Kotibhaskar
