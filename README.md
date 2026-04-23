# 🏦 National Digital Bank of India

A full-stack **Bank Management System** built with pure Java and a premium web interface. No external frameworks — powered by JDK's built-in HTTP server.

![Java](https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=openjdk)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

## ✨ Features

- **Account Management** — Create Savings & Current accounts with unique account numbers
- **Transactions** — Deposit, withdraw, and transfer funds between accounts
- **Transaction History** — Full audit trail for every account
- **Interest Calculation** — Automatic interest for savings accounts
- **Overdraft Protection** — Configurable overdraft limits for current accounts
- **REST API** — Complete JSON API for all banking operations
- **Premium Web UI** — Dark-themed, responsive dashboard with real-time updates

## 🏗️ Architecture

```
BANK/
├── src/                    # Java source files
│   ├── Main.java           # HTTP server entry point
│   ├── BankSystem.java     # Core banking logic
│   ├── BankAccount.java    # Abstract account class
│   ├── SavingsAccount.java # Savings account implementation
│   ├── CurrentAccount.java # Current account implementation
│   ├── Transaction.java    # Transaction model
│   ├── BankAPIHandler.java # REST API endpoints
│   └── JsonHelper.java     # JSON serialization utility
├── web/                    # Frontend files
│   ├── index.html          # Main dashboard
│   ├── style.css           # Premium dark theme styles
│   └── app.js              # Client-side logic
└── out/                    # Compiled classes (gitignored)
```

## 🚀 Getting Started

### Prerequisites

- **Java 17+** (JDK)

### Run the Application

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/BANK.git
cd BANK

# Compile
javac -d out src/*.java

# Run
java -cp out Main
```

Open your browser and navigate to **http://localhost:8080**

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/accounts` | List all accounts |
| `POST` | `/api/accounts` | Create a new account |
| `GET` | `/api/accounts/{id}` | Get account details |
| `POST` | `/api/accounts/{id}/deposit` | Deposit funds |
| `POST` | `/api/accounts/{id}/withdraw` | Withdraw funds |
| `POST` | `/api/transfer` | Transfer between accounts |
| `GET` | `/api/accounts/{id}/transactions` | Transaction history |

## 🛠️ Tech Stack

- **Backend:** Pure Java (no Spring, no frameworks)
- **HTTP Server:** `com.sun.net.httpserver` (built into JDK)
- **Frontend:** Vanilla HTML, CSS, JavaScript
- **Design:** OOP principles — Abstraction, Encapsulation, Inheritance, Polymorphism

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
