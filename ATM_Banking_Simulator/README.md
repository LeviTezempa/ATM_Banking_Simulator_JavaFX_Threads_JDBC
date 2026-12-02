# ATM_Banking_Simulator_JavaFX_Threads_JDBC
A multi-threaded Campus Bank ATM Simulator built with JavaFX, JDBC, and MySQL featuring secure PIN authentication, transaction history, and row-level concurrency control.

# Campus Bank — ATM Banking Simulator

## Software Used
* **Java:** JDK 21 / 25
* **UI Framework:** JavaFX SDK 21+
* **Database:** MySQL 8.0+
* **Database Driver:** MySQL Connector/J JAR

---

## Step 1: Database Setup
1. Start your local **MySQL** server.
2. Open MySQL Workbench and run the `atm_db.sql` file to create the database, tables, and test accounts.
3. Open `DatabaseConnection.java` and update `USER` and `PASSWORD` to match your local MySQL login:
   ```java
   private static final String URL = "jdbc:mysql://localhost:3306/atm_db";
   private static final String USER = "root";
   private static final String PASSWORD = "your_mysql_password";
   ```

---

## Step 2: How to Run the App
1. Open the project in your Java IDE (Eclipse or IntelliJ).
2. Add the **JavaFX `lib` JARs** and the **MySQL Connector/J JAR** to your project's Build Path / Libraries.
3. Add the JavaFX VM arguments in your Run Configuration:
   ```text
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls
   ```
4. Run `MainApp.java`.

---

## Test Login Accounts
Use any of these sample accounts to log in:

| Account Number | PIN | Customer Name | Starting Balance |

| `101` | `1234` | Free Bro | `$500.00` |

---

## Main Features
* **Login:** Checks account number and SHA-256 hashed PIN.
* **Deposit & Withdraw:** Updates your balance and saves each transaction in MySQL.
* **Transaction History:** Shows your latest transactions in a table.
* **Responsive UI:** Uses background threads (`Task`) so the window never freezes during database calls.
* **Concurrency Protection:** Uses SQL transactions and `SELECT ... FOR UPDATE` so two simultaneous withdrawals cannot make the balance negative.
