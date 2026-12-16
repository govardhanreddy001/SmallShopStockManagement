# Small Shop Stock Management System

A console-based inventory management application developed using Core Java to help small shop owners and staff manage products, track stock movements, monitor inventory levels, and generate stock reports.

The application demonstrates practical implementation of Object-Oriented Programming, Java Collections, and File Handling without requiring an external database.

## Features

- Owner and Staff role-based login menus.
- Add and view products.
- Add stock and remove stock.
- Duplicate product code validation.
- Support for four product categories.
- Low-stock alerts for inventory monitoring.
- Stock movement tracking.
- Inventory and stock reports.
- Persistent data storage using text files.
- Automatic loading of previously saved records.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Maven | Project and build management |
| ArrayList | Managing product and stock records |
| HashSet | Duplicate product code validation |
| Java File I/O | Persistent data storage |
| IntelliJ IDEA | Development environment |
| Git & GitHub | Version control |

## Project Structure

```text
SmallShopStockManagement/
│
├── pom.xml
├── README.md
├── .gitignore
│
├── src/
│   └── main/
│       └── java/
│           ├── Main.java
│           ├── User.java
│           ├── Owner.java
│           ├── Staff.java
│           ├── Product.java
│           ├── StockMovement.java
│           ├── MovementType.java
│           ├── InventoryService.java
│           └── FileManager.java
│
└── data/
    ├── products.txt
    └── movements.txt
```

## Class Responsibilities

| Class | Description |
|---|---|
| `Main` | Application entry point and menu navigation |
| `User` | Common user abstraction |
| `Owner` | Owner-specific operations |
| `Staff` | Staff-specific operations |
| `Product` | Represents product details and stock information |
| `StockMovement` | Represents stock movement records |
| `MovementType` | Defines stock movement types |
| `InventoryService` | Handles inventory operations and business logic |
| `FileManager` | Manages reading and writing records to files |

## Java Concepts Implemented

### Object-Oriented Programming (OOP)

- **Encapsulation:** Protecting product and user data through controlled access.
- **Inheritance:** Extending common user functionality for Owner and Staff.
- **Abstraction:** Representing common user behavior through abstraction.
- **Polymorphism:** Supporting role-specific behavior for different users.

### Collections Framework

- **ArrayList:** Dynamically storing products and stock movement records.
- **HashSet:** Maintaining unique product codes and preventing duplicate entries.

### File Handling

- Reading and writing product records.
- Maintaining stock movement history.
- Preserving application data between executions.

### Additional Concepts

- Classes and objects
- Constructors
- Method overriding
- Enumerations
- Conditional statements and loops
- Input validation
- Modular programming

## Data Storage

The application uses text files instead of an external database.

| File | Description |
|---|---|
| `products.txt` | Stores product and inventory information |
| `movements.txt` | Stores stock addition and removal history |

Records are saved to files and loaded when the application is restarted.

## Getting Started

### Prerequisites

- Java Development Kit (JDK 21)
- IntelliJ IDEA
- Apache Maven
- Git (optional)

### Clone the Repository

```bash
git clone https://github.com/govardhanreddy001/SmallShopStockManagement.git
```

Navigate to the project directory:

```bash
cd SmallShopStockManagement
```

### Run Using IntelliJ IDEA

1. Clone the repository or download and extract the ZIP file.
2. Open IntelliJ IDEA.
3. Select **File → Open**.
4. Select the `SmallShopStockManagement` folder.
5. Set the Project SDK to **JDK 21**.
6. Allow Maven to load the project.
7. Navigate to `src/main/java/Main.java`.
8. Click the green Run button beside the `main()` method.

## Application Workflow

```text
Start Application
       │
       ▼
Load Saved Records
       │
       ▼
Select User Role
       │
  ┌────┴────┐
  ▼         ▼
Owner      Staff
  │         │
  └────┬────┘
       ▼
Inventory Operations
       │
       ▼
Save Updated Records
       │
       ▼
Exit Application
```

## Future Enhancements

- MySQL database integration using JDBC.
- Secure user authentication.
- Product search, filtering and sorting.
- Product price and sales management.
- Graphical user interface using JavaFX.
- Export inventory reports to CSV.
- REST API integration using Spring Boot.

## Learning Outcomes

This project provides hands-on experience in:

- Developing real-world applications using Core Java.
- Applying object-oriented design principles.
- Working with the Java Collections Framework.
- Implementing persistent storage using File Handling.
- Separating business logic from data storage.
- Managing application data and validating user inputs.

## Author

**Govardhan Reddy Challa**

B.Tech – Computer Science and Engineering (Artificial Intelligence)

GitHub: [govardhanreddy001](https://github.com/govardhanreddy001)

---

Developed as a Core Java project to demonstrate practical inventory management and object-oriented programming concepts.
