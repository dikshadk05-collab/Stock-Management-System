\# Stock Management System



A Java Swing desktop application for managing products, categories, customers, suppliers, sales bills, purchase bills, and reports. It uses MySQL through JDBC.



\## Features



\- Masters: categories, products, customers, and suppliers

\- Sales bills and purchase bills, with CGST and SGST at 5% each

\- Reports: category, product, customer, supplier, sales bill, and purchase bill

\- Print support for reports



\## Technologies



\- Java (Swing)

\- JDBC

\- MySQL 8.0



\## Project Structure



```

Stock Management/

├── JStockNew.java      Main application (run this file)

├── .gitignore

└── other .java files   Older drafts, not used by the main app

```



\## Setup



\### 1. Install MySQL



\- Install \*\*MySQL Server 8.0\*\* on port \*\*3306\*\*.

\- Install \*\*MySQL Workbench\*\*.

\- Write down the \*\*root password\*\* you set during installation.



\### 2. Create the database



Open Workbench, open a new query tab, and run the script below. It creates the `stockmanagement` database and its 8 tables.



<details>

<summary>Click to show the database script</summary>



```sql

CREATE DATABASE IF NOT EXISTS stockmanagement;

USE stockmanagement;



CREATE TABLE category (

&#x20; cid INT PRIMARY KEY,

&#x20; cnm VARCHAR(100) NOT NULL

);



CREATE TABLE product (

&#x20; product\_id INT PRIMARY KEY,

&#x20; product\_name VARCHAR(150) NOT NULL,

&#x20; batch\_no INT,

&#x20; cid INT,

&#x20; expiry\_date DATE,

&#x20; quantity INT DEFAULT 0,

&#x20; cgst FLOAT,

&#x20; sgst FLOAT,

&#x20; mrp FLOAT,

&#x20; FOREIGN KEY (cid) REFERENCES category(cid)

);



CREATE TABLE customer (

&#x20; id INT PRIMARY KEY,

&#x20; name VARCHAR(150) NOT NULL,

&#x20; contact\_no VARCHAR(20),

&#x20; city VARCHAR(100),

&#x20; address VARCHAR(255),

&#x20; gst\_no VARCHAR(20)

);



CREATE TABLE supplier (

&#x20; supplier\_id INT PRIMARY KEY,

&#x20; supplier\_name VARCHAR(150) NOT NULL,

&#x20; contact\_no VARCHAR(20),

&#x20; city VARCHAR(100),

&#x20; address VARCHAR(255),

&#x20; gst\_no VARCHAR(20)

);



CREATE TABLE orders (

&#x20; bill\_no INT PRIMARY KEY,

&#x20; id INT,

&#x20; total\_amount FLOAT,

&#x20; cgst FLOAT,

&#x20; sgst FLOAT,

&#x20; FOREIGN KEY (id) REFERENCES customer(id)

);



CREATE TABLE orders2 (

&#x20; bill\_no INT PRIMARY KEY,

&#x20; supplier\_id INT,

&#x20; total\_amount FLOAT,

&#x20; cgst FLOAT,

&#x20; sgst FLOAT,

&#x20; FOREIGN KEY (supplier\_id) REFERENCES supplier(supplier\_id)

);



CREATE TABLE transaction (

&#x20; bill\_no INT,

&#x20; date DATE,

&#x20; type VARCHAR(50),

&#x20; Product\_id INT,

&#x20; quantity INT,

&#x20; rate FLOAT,

&#x20; amount FLOAT,

&#x20; FOREIGN KEY (bill\_no) REFERENCES orders(bill\_no),

&#x20; FOREIGN KEY (Product\_id) REFERENCES product(product\_id)

);



CREATE TABLE transaction2 (

&#x20; bill\_no INT,

&#x20; date DATE,

&#x20; type VARCHAR(50),

&#x20; Product\_id INT,

&#x20; quantity INT,

&#x20; rate FLOAT,

&#x20; amount FLOAT,

&#x20; FOREIGN KEY (bill\_no) REFERENCES orders2(bill\_no),

&#x20; FOREIGN KEY (Product\_id) REFERENCES product(product\_id)

);

```



</details>



\### 3. Get the MySQL connector



1\. Download \*\*MySQL Connector/J\*\* from dev.mysql.com.

2\. Extract it and copy the `.jar` file into the `Stock Management` folder.

3\. Rename it to `driver.jar`.



\### 4. Set your database password



Open `JStockNew.java` and find `YOUR\_PASSWORD` (there are two places). Replace it with your MySQL root password, keeping the quotes.



The connection line should look like this:



```java

DriverManager.getConnection("jdbc:mysql://localhost:3306/stockmanagement", "root", "YOUR\_PASSWORD");

```



> \*\*Do not commit your real password.\*\* Before you push changes, put `YOUR\_PASSWORD` back.



\### 5. Compile and run



Open a Command Prompt in the `Stock Management` folder and run:



```

javac -cp ".;driver.jar" JStockNew.java

java -cp ".;driver.jar" JStockNew

```



On Mac or Linux, use `:` instead of `;` in the classpath.



Compile only `JStockNew.java`. The other files in the folder are older drafts and may not compile.



\## Using the App



1\. Go to \*\*Masters\*\* and add \*\*Category\*\* entries first.

2\. Add \*\*Product\*\* entries. Each product needs a category ID that already exists.

3\. Add \*\*Customer\*\* and \*\*Supplier\*\* entries.

4\. For a \*\*Sales Bill\*\* or \*\*Purchase Bill\*\*, enter a bill number, date (`yyyy-MM-dd`), bill type, and customer or supplier ID. Add each item, then press \*\*Ok\*\* once.



Bill numbers must be unique, because they are the primary key in `orders` and `orders2`.



\## Backup



In MySQL Workbench, go to \*\*Server > Data Export\*\*, select `stockmanagement`, choose \*\*Export to Self-Contained File\*\*, and select \*\*Dump Structure and Data\*\*. Keep backup `.sql` files outside the repository. The `.gitignore` excludes them.



\## Known Issues



\- Sales do not reduce product stock yet. Purchases correctly increase it.

\- Some older files still use port `3307` and an empty password. They are not used by the main app.

\- The database password is typed directly in `JStockNew.java`. It should move to a separate config file.

\- Check line items before pressing \*\*Ok\*\*, since duplicate entries are possible.



\## Future Improvements



\- Login system

\- Reduce stock automatically on sales

\- Backup and restore from inside the app

\- Reports and analytics

\- Barcode support



\## Author



Diksha Kotibhaskar

