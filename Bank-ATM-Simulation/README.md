# Bank Account & ATM Simulation Engine (Java Swing Desktop App)

A modern, beginner-friendly **desktop banking application** built with **Core Java, Swing, AWT**, and **Object-Oriented Programming (OOP)**. It preserves the underlying banking domain engine while providing a sleek **navy-blue and white** graphical interface powered by `CardLayout`.

> **Desktop Application Only:** Built strictly with Java Swing and AWT — no HTML, CSS, JavaScript, React, or Node.js.

---

## Key Features

1. **Login Screen**
   - Sign in with Account Number and 4-digit PIN (`JPasswordField` with Show PIN toggle).
   - Tracks consecutive failed PIN attempts and locks the account after **3 failed attempts**.
2. **New Customer Registration**
   - Register **Checking** (overdraft limit, default `$500.00`) or **Savings** (annual interest rate, default `4.00%`) accounts.
   - Enter Customer ID, Full Name, custom or auto-suggested unique Account Number (`ACC100001`, ...), 4-digit PIN with confirmation, and initial deposit.
3. **Modern Banking Dashboard**
   - Displays Account Holder Name, Account Number, Account Type, Account Status (`ACTIVE`/`LOCKED`), Current Balance hero card, Available Funds, Overdraft Limit / Interest Rate, Total Transactions, Quick Actions, and a live Recent Transactions `JTable`.
4. **Deposit Money**
   - Validates positive finite amounts (rejects zero, negative, non-numeric, `NaN`, `Infinity`, and amounts over `$1,000,000,000.00`).
   - Quick-amount preset chips (`+$50`, `+$100`, `+$250`, `+$500`).
5. **Withdraw Money**
   - Requires 4-digit PIN confirmation before authorizing withdrawals.
   - Enforces `InsufficientFundsException` (supports overdraft limits for Checking accounts; forbids overdrafts for Savings accounts).
6. **Transfer Money Between Accounts**
   - Atomic account-to-account transfers (`TRANSFER OUT` / `TRANSFER IN`) with PIN authorization and optional dropdown selector for other registered accounts.
   - Rejects self-transfers, unknown recipient accounts, invalid amounts, and insufficient available funds.
7. **Transaction History (`JTable`)**
   - Full styled `JTable` with navy header, alternating rows, right-aligned currency columns, and color-coded transaction types.
   - Live type filter (`ALL`, `DEPOSIT`, `WITHDRAWAL`, `TRANSFER IN`, `TRANSFER OUT`, `INTEREST`) and summary totals footer.
8. **Savings Interest Calculator**
   - Preview simple interest for 1–120 months and optionally credit it directly to a Savings account balance.
9. **Change PIN**
   - Verifies the current 4-digit PIN before updating to a new unique 4-digit PIN (enforces 3-attempt lockout protection).
10. **Activity History Management System (Persistent)**
    - Tracks all 8 required history modules (`LOGIN`, `LOGOUT`, `REGISTRATION`, `DEPOSIT`, `WITHDRAWAL`, `TRANSFER`, `PIN_CHANGE`, `FAILED_LOGIN`) with both `SUCCESS` and `FAILED` statuses.
    - Dedicated **Activity History** screen (`CardLayout`) accessible from both the sidebar and dashboard quick actions, with a **Back to Dashboard** button.
    - Styled `JTable` displaying `ID`, `Date & Time`, `Account #`, `Activity Type`, `Amount`, `Status`, and `Description`.
    - Live filtering by **Activity Type**, **Date (`yyyy-MM-dd`)**, and **Account Number search**, plus **Refresh** (reloads from disk) and **Clear** buttons.
    - Persists automatically to `data/activity_history.log` (UTF-8 escaped pipe-delimited format) so records survive closing and reopening the application.
    - Never stores PINs or passwords, uses unique monotonic IDs (`ACT00001`, ...), and prevents duplicate IDs on reload.
11. **Logout & Exit Confirmation**
    - Logout clears the active session and sensitive fields.
    - Exit button and window close button (`X`) both show a Yes/No confirmation dialog.

---

## Technologies Used

- **Language:** Java (Java 8 or later; verified with `--release 8` on JDK 26)
- **GUI Framework:** Java Swing (`javax.swing.*`) & AWT (`java.awt.*`)
- **Standard Library:** `java.math.BigDecimal` (`HALF_UP` currency rounding), `java.time`, `java.util`
- **IDE:** Visual Studio Code (or any Java IDE / terminal)

---

## Design & Architecture

- **Theme:** Navy Blue (`#0B1F3A`, `#16325B`), Accent Blue (`#1D63B8`), Crisp White (`#FFFFFF`), Soft Gray Background (`#F4F7FB`)
- **Layout:** Root `CardLayout` (`LOGIN` → `REGISTER` → `APP`) + inner `CardLayout` (`DASHBOARD`, `DEPOSIT`, `WITHDRAW`, `TRANSFER`, `HISTORY`, `INTEREST`, `CHANGE_PIN`)
- **No Fake Data:** Starts with a fresh empty `Bank` repository — every balance, transfer, and `JTable` row reflects real user transactions.

### Project Structure

```text
Bank-ATM-Simulation/
├── src/
│   ├── ActivityHistoryManager.java    # Persistent UTF-8 file repository, reload & multi-filter query engine
│   ├── ActivityRecord.java            # Immutable audit record (never stores PINs/passwords)
│   ├── ATMTheme.java                  # Navy/white palette, rounded cards, styled buttons & JTable renderers
│   ├── Bank.java                      # Account registry, unique IDs/account numbers, transfers & auth
│   ├── BankAccount.java               # Abstract base account class (deposit, transfer, BigDecimal rounding)
│   ├── BankATMFrame.java              # Full Swing JFrame with CardLayout navigation & Activity History UI
│   ├── CheckingAccount.java           # Overdraft-enabled account subclass
│   ├── Customer.java                  # Customer details, PIN validation, changePin & 3-attempt lockout
│   ├── InsufficientFundsException.java
│   ├── InvalidPINException.java
│   ├── Main.java                      # Loads persistent history & launches the Swing GUI on the EDT
│   ├── SavingsAccount.java            # Interest-bearing account subclass
│   └── Transaction.java               # Immutable transaction record
├── data/
│   └── activity_history.log           # Auto-created persistent activity history log
├── bin/                               # Compiled .class files
└── README.md
```

---

## How to Compile and Run in VS Code

Open the `Bank-ATM-Simulation` folder in VS Code, open the integrated terminal (`Ctrl + `` ` ``), and run:

### Compile

```powershell
javac -d bin src/*.java
```

*(If `javac` is not on your Windows `PATH`, use your JDK path directly, e.g., `& "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe" -d bin src\*.java`.)*

### Run

```powershell
java -cp bin Main
```

*(Or with full JDK path: `& "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" -cp bin Main`.)*

You can also open `src/Main.java` in VS Code and click **Run** above `main`.
