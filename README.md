# 🏦 Mini Banking System

A clean, professional full-stack Banking Application built with **Spring Boot**, **Java**, and **Thymeleaf**. This project demonstrates a robust implementation of core banking functionalities with a focus on clean architecture and atomic transactions.

![Dashboard Preview](https://via.placeholder.com/800x450?text=Dashboard+Preview)

## 🌟 Key Features

- **Account Management**: Create new accounts with unique account numbers and holder details.
- **Deposit & Withdrawal**: Fast and secure fund management with instant balance updates.
- **Money Transfers**: Atomic transfer system ensuring data consistency between sender and receiver.
- **Transaction History**: Comprehensive ledger for every account with color-coded badges for different transaction types.
- **Modern UI**: Professional Dashboard built with Vanilla CSS and Font Awesome icons.
- **Validation**: Strict server-side checks for insufficient balance, negative amounts, and duplicate emails.

## 🛠️ Technical Stack

- **Backend**: Spring Boot 3.2, Spring Data JPA
- **Database**: H2 (In-Memory for easy testing)
- **Frontend**: Thymeleaf, Vanilla CSS
- **Icons**: Font Awesome 6
- **Build Tool**: Maven

## 🚀 How to Run Locally

### Prerequisites
- **Java 17** or higher installed.
- **Maven** installed (or use the provided `mvnw` wrapper).

### Steps
1. **Clone the repository**:
   ```bash
   git clone https://github.com/YOUR_USERNAME/mini-banking-system.git
   cd mini-banking-system
   ```

2. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Access the app**:
   Open your browser and navigate to:
   `http://localhost:8080`

## 📁 Project Structure

```text
src/main/java/com/banking/system/
├── controller/    # Web request handling
├── service/       # Business logic & Transactions
├── model/         # Database entities (Account & Transaction)
└── repository/    # Data access layer (JPA)
```

## 📝 License
This project is open-source and available under the [MIT License](LICENSE).
