# Digital Library Inventory & Checkout Management System

Datheon Java Programming Internship — **Task 4**  
A complete Java Swing desktop application for managing book inventory, library members, checkouts, returns, overdue fines, live dashboard statistics, CSV report exports, and permanent CSV file storage.

> **Demonstration Sample Data:** The `data/` folder is pre-populated with realistic, internally consistent sample records (`BK-0001`–`BK-0010`, `MB-0001`–`MB-0005`, `TX-0001`–`TX-0008`), clearly labeled in the Dashboard and Reports screens. `SampleDataLoader` never overwrites existing user records—it only seeds when all CSV files are empty.

## Included Demonstration Dataset (`data/*.csv`)

- **10 Books** across **8 categories** (`BK-0001`–`BK-0010`, 28 total copies, 23 available, 5 borrowed)
- **5 Members** across Student, Faculty, Standard, and Premium tiers (`MB-0001`–`MB-0005`, fictional `example.edu`/`example.com` emails and `555-01xx` phone numbers)
- **5 Active Checkouts** (`TX-0004`–`TX-0008`), including **2 Overdue Transactions**:
  - `TX-0007`: *Introduction to Algorithms* → *Daniel Perera* (7 days overdue, `$7.00` fine at `$1.00/day`)
  - `TX-0008`: *Database System Concepts* → *Ethan Brooks* (4 days overdue, `$4.00` fine at `$1.00/day`)
- **3 Completed Returns** (`TX-0001`–`TX-0003`, all returned on time)
- **8 Total Transactions** reflected live in Dashboard KPIs, Return History, Overdue & Fines, and CSV Reports.

## Features

1. **Book Inventory** — Add, View, Update, Delete, and live Search (by ID, title, author, ISBN, category, publisher, or shelf), plus category filtering and CSV export.
2. **Member Management** — Register, View, Update, Renew membership, Delete, and live Search (by ID, name, email, phone, or type), with status filtering (`Active`, `Expired`, `Inactive`) and CSV export.
3. **Book Checkout** — Issue books to eligible members with automatic `LocalDate` due date calculation, live copy availability checks, borrow-limit enforcement, duplicate-loan protection, and active-loan table.
4. **Book Return** — Return issued books, automatically increment available copies, compute overdue days and assessed fines as of the return date, record optional fine payments, and toggle returned history.
5. **Overdue & Fines Management** — Dedicated view of active overdue loans and returned loans with unpaid balances, configurable daily fine rate (persisted in `data/settings.csv`), partial/full fine payment recording, direct jump to Return Books, and overdue CSV export.
6. **Dashboard** — Live KPI cards covering total book titles, total copies, available copies, borrowed copies, out-of-stock titles, total/active/expired/inactive members, active checkouts, returned books, overdue loans, unpaid returned loans, outstanding fines, fines collected, category breakdown table, and recent transactions table.
7. **Reports & CSV Storage** — Export Inventory, Members, Transactions, Overdue & Unpaid Fines, or all 4 reports at once using a file chooser; preview datasets live; save all, reload from CSV, create timestamped backups, or open the `data/` folder.
8. **Permanent CSV Storage** — RFC 4180-compliant CSV reader/writer with atomic writes (`books.csv`, `members.csv`, `transactions.csv`, `settings.csv`). All mutations auto-save immediately to disk.

## OOP Architecture

```
src/
  Main.java                             Entry point (Swing EDT startup)
  library/
    exception/                          Custom checked exception hierarchy
      LibraryException.java
      ValidationException.java
      DuplicateRecordException.java
      RecordNotFoundException.java
      CheckoutException.java
      StorageException.java
    model/                              Encapsulation, inheritance & polymorphism
      LibraryEntity.java                (abstract base class)
      Person.java                       (abstract class extending LibraryEntity)
      Book.java
      Member.java                       (extends Person)
      MemberType.java                   (enum defining limits & loan periods)
      Transaction.java
      TransactionStatus.java
      LibraryStatistics.java
    storage/                            Abstraction & CSV persistence
      DataStorage.java                  (interface)
      CsvHelper.java                    (RFC 4180 escaping/parsing & atomic writes)
      CsvStorageManager.java            (HashMap, ArrayList & LocalDate CSV storage)
    service/                            Business logic & strategy pattern
      FineCalculator.java               (interface)
      StandardFineCalculator.java
      LibraryManager.java               (HashMap indexing, ArrayList queries, LocalDate)
    util/
      InputValidator.java               Centralized input validation & formatting
    ui/                                 Modular Swing UI panels
      RefreshablePanel.java             (interface)
      UITheme.java
      LibraryFrame.java
      DashboardPanel.java
      BooksPanel.java
      MembersPanel.java
      CheckoutPanel.java
      ReturnPanel.java
      OverduePanel.java
      ReportsPanel.java
tests/
  LibrarySystemTest.java                Automated end-to-end verification suite
```

## Membership Tiers

| Type | Max Books Borrowed | Default Loan Period |
|------|-------------------:|--------------------:|
| Standard | 3 | 14 days |
| Student | 5 | 21 days |
| Premium | 8 | 28 days |
| Faculty | 10 | 30 days |

*(Loan period can also be customized per checkout from 1 to 180 days.)*

## How to Run in VS Code

1. Open the folder `Digital-Library-Innventory-Checkout-Management-System` in **VS Code** (`File -> Open Folder...`).
2. Make sure the **Extension Pack for Java** (by Microsoft) is installed and a JDK (17 or newer, tested on JDK 26.0.1) is configured.
3. Either:
   - Press **F5** (uses `.vscode/launch.json` -> `Run Digital Library System`), **or**
   - Open `src/Main.java` and click **Run** above the `main` method, **or**
   - Run manually in the VS Code terminal (PowerShell):

```powershell
# Compile
javac -d bin -sourcepath src src/Main.java

# Run
java -cp bin Main
```

To use a custom data folder, pass it as an argument:

```powershell
java -cp bin Main path\to\custom-data
```

## How to Run the Automated Tests

```powershell
javac -d test-bin -cp bin -sourcepath tests tests/LibrarySystemTest.java
java -cp "bin;test-bin" LibrarySystemTest
```
