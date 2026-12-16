import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private final Path dataDir;
    private final Path productsFile;
    private final Path movementsFile;
    private final Path reportFile;

    public FileManager() throws IOException {
        dataDir = Paths.get("data");
        Files.createDirectories(dataDir);
        productsFile = dataDir.resolve("products.txt");
        movementsFile = dataDir.resolve("movements.txt");
        reportFile = dataDir.resolve("report.txt");
        if (Files.notExists(productsFile)) Files.createFile(productsFile);
        if (Files.notExists(movementsFile)) Files.createFile(movementsFile);
    }

    public List<Product> loadProducts() throws IOException {
        List<Product> result = new ArrayList<>();
        int lineNo = 0;
        try (BufferedReader reader = Files.newBufferedReader(productsFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                try {
                    String[] f = line.split("\\|", -1);
                    if (f.length != 6) throw new IllegalArgumentException("expected 6 fields");
                    int id = positiveId(f[0]);
                    String code = required(f[1]).toUpperCase(java.util.Locale.ROOT);
                    String name = required(f[2]);
                    String category = required(f[3]);
                    int opening = bounded(f[4], 0, 1_000_000);
                    int limit = bounded(f[5], 0, 1_000_000);
                    result.add(new Product(id, code, name, category, opening, limit));
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid " + productsFile + " at line " + lineNo + ": " + ex.getMessage(), ex);
                }
            }
        }
        return result;
    }

    public List<StockMovement> loadMovements() throws IOException {
        List<StockMovement> result = new ArrayList<>();
        int lineNo = 0;
        try (BufferedReader reader = Files.newBufferedReader(movementsFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                try {
                    String[] f = line.split("\\|", -1);
                    if (f.length != 4) throw new IllegalArgumentException("expected 4 fields");
                    int id = positiveId(f[0]);
                    int productId = positiveId(f[1]);
                    MovementType type = MovementType.valueOf(f[2]);
                    int quantity = bounded(f[3], 1, 1_000_000);
                    result.add(new StockMovement(id, productId, type, quantity));
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid " + movementsFile + " at line " + lineNo + ": " + ex.getMessage(), ex);
                }
            }
        }
        return result;
    }

    public void saveProducts(List<Product> products) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Product p : products) {
            lines.add(String.join("|", String.valueOf(p.getId()), p.getCode(), p.getName(),
                    p.getCategory(), String.valueOf(p.getOpeningStock()), String.valueOf(p.getLowStockLimit())));
        }
        atomicWrite(productsFile, lines);
    }

    public void saveMovements(List<StockMovement> movements) throws IOException {
        List<String> lines = new ArrayList<>();
        for (StockMovement m : movements) {
            lines.add(m.getId() + "|" + m.getProductId() + "|" + m.getType() + "|" + m.getQuantity());
        }
        atomicWrite(movementsFile, lines);
    }

    public void saveReport(String report) throws IOException {
        atomicWrite(reportFile, List.of(report.split("\\R", -1)));
    }

    private void atomicWrite(Path target, List<String> lines) throws IOException {
        Path temp = Files.createTempFile(dataDir, target.getFileName().toString(), ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static String required(String value) {
        String v = value.trim();
        if (v.isEmpty() || v.contains("|") || v.contains("\n") || v.contains("\r"))
            throw new IllegalArgumentException("text field cannot be blank or contain separators");
        return v;
    }

    private static int positiveId(String value) {
        int n = Integer.parseInt(value);
        if (n < 1) throw new IllegalArgumentException("ID must be positive");
        return n;
    }

    private static int bounded(String value, int min, int max) {
        int n = Integer.parseInt(value);
        if (n < min || n > max) throw new IllegalArgumentException("value must be from " + min + " to " + max);
        return n;
    }
}
