import java.util.*;

//  1. Product (Encapsulation)
class Product {
    private final String sku;
    private String name;
    private double price;
    private int stock;
    private String category;

    public Product(String sku, String name, double price, int stock, String category) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getCategory() { return category; }

    public void increaseStock(int qty) {
        if (qty <= 0){
            throw new InvalidInputException("Increase qty must be > 0");
        } 
        stock += qty;
    }

    public void decreaseStock(int qty) {
        if (qty <= 0) throw new InvalidInputException("Qty must be > 0");
        if (qty > stock) throw new StockException("Not enough stock for " + sku);
        stock -= qty;
    }
}
//  2. Inventory (Encapsulation,Composition)
class Inventory {
    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product p) {
        for (Product p1 : products) {
            if (p.getSku().equalsIgnoreCase(p1.getSku())) {
                System.out.println("Product With SKU already exists");
                return;
            }
        }
        products.add(p);
        System.out.println("Product added");
    }

    public void restock(String sku, int qty) {

        for (Product p : products) {
            if (p.getSku().equalsIgnoreCase(sku)) {
                p.increaseStock(qty);   
                return;                 
            }
        }
        throw new ProductNotFoundException("Product not found: " + sku);
    }
    

    public List<Product> listAll() { return products; }

    public List<Product> search(String keyword) {
        List<Product> results = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                p.getSku().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(p);
            }
        }
        return results;
    }

    public List<Product> recommend(String category, String excludeSku) {
        List<Product> list = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category) &&
                !p.getSku().equalsIgnoreCase(excludeSku)) {
                list.add(p);
            }
        }
        return list;
    }

    public Product find(String sku) {
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getSku().equalsIgnoreCase(sku)) {
                return p;
            }
        }
        throw new ProductNotFoundException("Product not found: " + sku);
    }

}

// 3. InvoiceItem (Composition)
class InvoiceItem {
    private final Product product;
    private final int qty;
    private final double lineTotal;

    public InvoiceItem(Product product, int qty) {
        this.product = product;
        this.qty = qty;
        this.lineTotal = product.getPrice() * qty;
    }

    public double getLineTotal() { return lineTotal; }

    public String display() {
        return product.getName() +" "+product.getPrice()+ " x " + qty + " = ₹" + lineTotal;
    }
}

// 4. Invoice (Encapsulation)
class Invoice {
    private static long nextId = 1000;

    private final long id;
    private final String customer;
    private final List<InvoiceItem> items = new ArrayList<>();

    public Invoice(String customer) {
        this.id = nextId++;
        this.customer = customer;
    }

    public void addItem(Product p, int qty) {
        items.add(new InvoiceItem(p, qty));
    }

    public double getTotal(double discountPercent) {
        double subtotal = 0;
        for (InvoiceItem item : items) {
            subtotal += item.getLineTotal();
        }
        return subtotal - (subtotal * discountPercent / 100);
    }

    public String display() {
        StringBuilder sb = new StringBuilder();
        sb.append("Invoice #").append(id).append("\n");
        sb.append("Customer: ").append(customer).append("\n\n");

        for (InvoiceItem item : items) {
            sb.append(item.display()).append("\n");
        }

        return sb.toString();
    }
}

//  5. SalesReport (Encapsulation)
class SalesReport {
    private double totalRevenue = 0;
    private int invoiceCount = 0;

    public void record(double amount) {
        totalRevenue += amount;
        invoiceCount++;
    }

    public void summary() {
        System.out.println("=== Daily Sales Report ===");
        System.out.println("Invoices: " + invoiceCount);
        System.out.println("Revenue: ₹" + totalRevenue);
    }
}

//  6. BillingSystem (Abstraction,Composition)
class BillingSystem {
    private final Inventory inventory;
    private final SalesReport report;
    private final Scanner scan = new Scanner(System.in);

    public BillingSystem(Inventory inventory, SalesReport report) {
        this.inventory = inventory;
        this.report = report;
    }

    public void menu() {
        while (true) {
            try {
                System.out.println("\n=== Billing Menu ===");
                System.out.println("1) List Products");
                System.out.println("2) Add Product");
                System.out.println("3) Restock");
                System.out.println("4) Invoice");
                System.out.println("5) Search");
                System.out.println("6) Report");
                System.out.println("7) Exit");

                int ch = Integer.parseInt(scan.nextLine());

                switch (ch) {
                    case 1:
                            List<Product> products = inventory.listAll();
                            for (Product p : products) {
                                    System.out.println("SKU: " + p.getSku());
                                    System.out.println("Name: " + p.getName());
                                    System.out.println("Price: ₹" + p.getPrice());
                                    System.out.println("Stock: " + p.getStock());
                                    System.out.println("Category: " + p.getCategory());
                                    System.out.println("---------------------------");
                            }
                            break;
                    case 2: readProductDetails();
                    break;
                    case 3: readRestock();
                    break;
                    case 4: createInvoice();
                    break;
                    case 5: search();
                    break;
                    case 6: report.summary();
                    break;
                    case 7: { report.summary(); return; }
                    
                    default: System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void readProductDetails() {
        try {
            System.out.print("SKU: ");
            String sku = scan.nextLine();
            System.out.print("Name: ");
            String name = scan.nextLine();
            System.out.print("Price: ");
            double price = Double.parseDouble(scan.nextLine());
            System.out.print("Stock: ");
            int stock = Integer.parseInt(scan.nextLine());
            System.out.print("Category: ");
            String category = scan.nextLine();

            Product p = new Product(sku, name, price, stock, category);

            inventory.addProduct(p);
            
        } catch (Exception e) {
            throw new InvalidInputException("Invalid product details");
        }
    }

    private void readRestock() {
        System.out.print("SKU: ");
        String sku = scan.nextLine();
        System.out.print("Qty: ");
        int qty = Integer.parseInt(scan.nextLine());

        inventory.restock(sku, qty);
        System.out.println("Restocked.");
    }

    private void createInvoice() {
        System.out.print("Customer: ");
        Invoice invoice = new Invoice(scan.nextLine());

        while (true) {
            System.out.print("SKU (or 'done'): ");
            String sku = scan.nextLine();

            if (sku.equalsIgnoreCase("done")) break;

            Product p = inventory.find(sku);

            System.out.print("Qty: ");
            int qty = Integer.parseInt(scan.nextLine());

            p.decreaseStock(qty);
            invoice.addItem(p, qty);

            System.out.println("Added.");

            var rec = inventory.recommend(p.getCategory(), p.getSku());
            if (!rec.isEmpty()) {
                System.out.println("You may also like:");
                rec.forEach(r -> System.out.println(" - " + r.getName()));
            }
        }

        System.out.print("Discount %: ");
        double discount = Double.parseDouble(scan.nextLine());

        double total = invoice.getTotal(discount);
        report.record(total);

        System.out.println("\n" + invoice.display());
        System.out.println("TOTAL: ₹" + total);
    }

    private void search() {
        System.out.print("Keyword: ");
        String keyword = scan.nextLine();
        List<Product> results = inventory.search(keyword);
        if(results.isEmpty()){
            System.out.println("Product not found");
        } else {
            for (Product p : results) {
                System.out.println("SKU: " + p.getSku());
                System.out.println("Name: " + p.getName());
                System.out.println("Price: ₹" + p.getPrice());
                System.out.println("Stock: " + p.getStock());
                System.out.println("Category: " + p.getCategory());
                System.out.println("---------------------------");
            }
        }
    }
}

// 7. StockException (Inheritance (custom exception))
class StockException extends RuntimeException {
    public StockException(String msg) { super(msg); }
}

// 8. ProductNotFoundException (Inheritance)
class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String msg) { super(msg); }
}

//  9. InvalidInputException (Inheritance)
class InvalidInputException extends RuntimeException {
    public InvalidInputException(String msg) { super(msg); }
}

public class SmartBillingSystem {
    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        SalesReport report = new SalesReport();

        inventory.addProduct(new Product("P001", "Notebook", 45, 50, "Stationery"));
        inventory.addProduct(new Product("P002", "Pen", 10, 200, "Stationery"));
        inventory.addProduct(new Product("P003", "Pencil", 6, 300, "Stationery"));
        inventory.addProduct(new Product("P004", "Eraser", 8, 5, "Stationery"));

        BillingSystem billingSystem = new BillingSystem(inventory, report);
        billingSystem.menu();
    }
}

