# 🏦 Mini Banking System: Interview & Architecture Guide

This document is your "cheat sheet" for explaining this project in an interview. It covers the technical flow from A to Z, design decisions, and the "why" behind every layer.

---

## 1. Project Overview
A full-stack banking application built with **Spring Boot**, **Thymeleaf**, and **H2 Database**. It allows users to create accounts, deposit/withdraw money, and perform atomic transfers between accounts.

### **Tech Stack**
- **Java 17+**: Core backend language.
- **Spring Boot 3.2**: Framework for rapid development and "zero-config" setup.
- **Spring Data JPA**: To interact with the database without writing raw SQL.
- **H2 Database**: An in-memory database used for development (fast, no installation required).
- **Thymeleaf**: Server-side template engine for rendering HTML.
- **Bootstrap-style CSS & Font Awesome**: For a professional, icon-rich UI.

---

## 2. The Thought Process (Architecture)
We used a **Layered Architecture** (Standard Industry Practice). Here is how a single request (like "Deposit") flows through the system:

### **Step A: The User (Browser)**
The user enters an account number and amount in an HTML form and clicks "Submit".

### **Step B: The Controller (`AccountController.java`)**
- **Role:** The "Traffic Cop". 
- It receives the request, extracts the data (Account Number, Amount).
- It doesn't do "math" or "logic" — it just calls the Service layer.
- **Key Decision:** We used the **Post-Redirect-Get (PRG)** pattern. After a deposit, we redirect the user to a "success" page. This prevents "double-spending" if the user refreshes their browser.

### **Step C: The Service Layer (`AccountService.java`)**
- **Role:** The "Brain" (Business Logic).
- This is where the magic happens. Before updating a balance, the service checks:
  - Does the account exist?
  - Is the amount positive?
  - Is there enough balance (for withdrawals/transfers)?
- **Key Decision:** We used the `@Transactional` annotation. This ensures that in a **Transfer**, if the money is deducted from Account A but fails to reach Account B, the whole transaction "rolls back" automatically. No money is lost.

### **Step D: The Repository Layer (`AccountRepository.java`)**
- **Role:** The "Librarian".
- It talks to the database. We don't write SQL queries; instead, Spring Data JPA creates them automatically based on method names (e.g., `findByAccountNumber`).

### **Step E: The Database (H2)**
- **Role:** The "Storage".
- Data is saved in two tables: `account` and `transaction`.

---

## 3. Database Design (Entity Relationships)

We have two main **Entities**:
1.  **Account:** Stores `accountNumber`, `holderName`, `email`, and `balance`.
2.  **Transaction:** Stores `amount`, `type` (DEPOSIT/WITHDRAW), `date`, and a link to the Account.

### **Relationship: One-to-Many**
One `Account` can have many `Transactions`. In the code, we used `@ManyToOne` inside the `Transaction` class to link it back to its specific `Account`.

---

## 4. Key Java/Spring Features We Used
If an interviewer asks "What Spring features did you use?", tell them these:

1.  **Dependency Injection (`@Autowired`):** We let Spring manage the creation of our objects. We don't use `new AccountService()`; Spring "injects" it for us.
2.  **JPA & Hibernate:** Hibernate automatically created the database tables for us based on our Java classes.
3.  **Lombok:** We used `@Data` and `@NoArgsConstructor` to avoid writing hundreds of lines of Getter/Setter methods.
4.  **Java 8 Streams/Locals:** Used `LocalDateTime` for precise transaction timestamps.

---

## 5. Potential Interview Questions

**Q: Why use H2 instead of MySQL for this demo?**
*A: H2 is an in-memory database. It requires no setup, no installation, and no passwords for the interviewer to run the project. It makes the code portable. However, I can switch to MySQL by just changing 5 lines in `application.properties`.*

**Q: How do you handle security/validation?**
*A: I implemented server-side validation. For example, in `AccountService.java`, I check if `amount < 0` or if `balance < withdrawalAmount`. If any check fails, I throw a `RuntimeException` which the Controller catches to show an error message to the user.*

**Q: How do you generate unique Account Numbers?**
*A: I used a custom logic in the `Account` constructor that takes "ACC" + the current timestamp digits. This ensures that every account opened has a unique, professional-looking number like `ACC170823...`.*

**Q: What is the benefit of `@Transactional`?**
*A: It ensures **Atomicity**. In a bank transfer, you have two steps: (1) Subtract from Sender, (2) Add to Receiver. If step 2 fails (e.g., database crash), `@Transactional` rolls back step 1 so the sender doesn't lose their money into thin air.*

---

## 6. Project Sitemap (A to Z File List)
- `pom.xml`: Dependency manager.
- `src/main/java/.../model/`: Database Entities (Account, Transaction).
- `src/main/java/.../repository/`: Data Access (JPA Interfaces).
- `src/main/java/.../service/`: The "Brain" (Business Logic).
- `src/main/java/.../controller/`: The "Manager" (Web Routes).
- `src/main/resources/templates/`: The "Eyes" (HTML/UI).
- `src/main/resources/static/css/`: The "Clothes" (Styling).
