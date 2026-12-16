# Small Shop Stock Management System

Java 21 console application built from the supplied project specification.

## Open and run in IntelliJ IDEA
1. Extract `SmallShopStockManagement.zip`.
2. Open IntelliJ IDEA and choose **File → Open**, then select the extracted `SmallShopStockManagement` folder.
3. If prompted, trust the project and load it as a Maven project.
4. Set the Project SDK to **JDK 21** (File → Project Structure → Project).
5. Open `src/main/java/Main.java` and run `main()`.

The application creates/uses the `data` folder in the project working directory. It stores:
- `data/products.txt`
- `data/movements.txt`
- `data/report.txt` (created when a report is saved)

## Demo roles
Select Owner or Staff from the main menu. This classroom version intentionally uses role selection without passwords.

## Included features
- Owner and Staff role classes using inheritance and polymorphism
- Product categories using a fixed `String[4]` array
- `ArrayList` product and movement history
- `HashSet` duplicate product-code prevention
- Stock IN/OUT with prevention of negative stock
- Low-stock list and summary report
- UTF-8 text-file persistence and validation
- Atomic save through temporary files and replacement

No external libraries are required.
