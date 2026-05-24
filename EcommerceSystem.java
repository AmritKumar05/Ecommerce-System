
import java.util.*;

// Abstract Product class
abstract class Product {

    protected String id;
    protected String name;
    protected double price;
    protected String description;
    protected int stockQuantity;

    public Product(String id, String name, double price,
            String description, int stockQuantity) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.stockQuantity = stockQuantity;
    }

    // Abstract method
    public abstract double calculateDiscount();

    // Concrete method
    public double getFinalPrice() {
        return price - calculateDiscount();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    // Setter
    public void setStockQuantity(int quantity) {
        this.stockQuantity = quantity;
    }

    // Display product info
    public void displayInfo() {

        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Price: ₹" + price);
        System.out.println("Description: " + description);
        System.out.println("Stock: " + stockQuantity);
        System.out.println("Discount: ₹" + calculateDiscount());
        System.out.println("Final Price: ₹" + getFinalPrice());
    }
}

// Electronics Product
class ElectronicsProduct extends Product {

    private final String brand;
    private final int warrantyMonths;

    public ElectronicsProduct(String id, String name,
            double price, String description,
            int stockQuantity,
            String brand,
            int warrantyMonths) {

        super(id, name, price, description, stockQuantity);

        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public double calculateDiscount() {

        // 10% discount
        return price * 0.10;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println("Type: Electronics");
        System.out.println("Brand: " + brand);
        System.out.println("Warranty: " + warrantyMonths + " months");

        System.out.println("----------------------------------------");
    }
}

// Clothing Product
class ClothingProduct extends Product {

    private final String size;
    private final String color;
    private final String material;

    public ClothingProduct(String id, String name,
            double price, String description,
            int stockQuantity,
            String size,
            String color,
            String material) {

        super(id, name, price, description, stockQuantity);

        this.size = size;
        this.color = color;
        this.material = material;
    }

    @Override
    public double calculateDiscount() {

        // 15% discount
        return price * 0.15;
    }

    @Override
    public void displayInfo() {

        super.displayInfo();

        System.out.println("Type: Clothing");
        System.out.println("Size: " + size);
        System.out.println("Color: " + color);
        System.out.println("Material: " + material);

        System.out.println("----------------------------------------");
    }
}

// Cart Item
class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {

        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getItemTotal() {

        return product.getFinalPrice() * quantity;
    }
}

// Shopping Cart
class ShoppingCart {

    private final List<CartItem> items;
    private double totalAmount;

    public ShoppingCart() {

        items = new ArrayList<>();
        totalAmount = 0;
    }

    // Add item to cart
    public void addItem(Product product, int quantity) {

        if (quantity <= 0) {

            System.out.println("Invalid quantity!");
            return;
        }

        if (quantity > product.getStockQuantity()) {

            System.out.println("Not enough stock available!");
            return;
        }

        // Check existing item
        for (CartItem item : items) {

            if (item.getProduct().getId().equals(product.getId())) {

                int newQuantity = item.getQuantity() + quantity;

                if (newQuantity > product.getStockQuantity()) {

                    System.out.println("Stock limit exceeded!");
                    return;
                }

                item.setQuantity(newQuantity);

                calculateTotal();
                return;
            }
        }

        // Add new item
        items.add(new CartItem(product, quantity));

        calculateTotal();
    }

    // Remove item
    public void removeItem(String productId) {

        items.removeIf(item
                -> item.getProduct().getId().equals(productId));

        calculateTotal();
    }

    // Update quantity
    public void updateQuantity(String productId, int quantity) {

        if (quantity <= 0) {

            removeItem(productId);
            return;
        }

        for (CartItem item : items) {

            if (item.getProduct().getId().equals(productId)) {

                if (quantity > item.getProduct().getStockQuantity()) {

                    System.out.println("Quantity exceeds stock!");
                    return;
                }

                item.setQuantity(quantity);

                calculateTotal();
                return;
            }
        }
    }

    // Calculate total
    private void calculateTotal() {

        totalAmount = 0;

        for (CartItem item : items) {

            totalAmount += item.getItemTotal();
        }
    }

    // Display cart
    public void displayCart() {

        System.out.println("\n========== SHOPPING CART ==========");

        if (items.isEmpty()) {

            System.out.println("Cart is empty!");
            return;
        }

        System.out.printf("%-15s %-20s %-10s %-10s %-12s%n",
                "Product ID",
                "Name",
                "Price",
                "Qty",
                "Total");

        System.out.println("------------------------------------------------------------------");

        for (CartItem item : items) {

            Product p = item.getProduct();

            System.out.printf("%-15s %-20s ₹%-9.2f %-10d ₹%-11.2f%n",
                    p.getId(),
                    p.getName(),
                    p.getFinalPrice(),
                    item.getQuantity(),
                    item.getItemTotal());
        }

        System.out.println("------------------------------------------------------------------");

        System.out.printf("Total Amount: ₹%.2f%n", totalAmount);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public List<CartItem> getItems() {
        return items;
    }
}

// Order Class
class Order {

    private static int orderCounter = 1000;

    private final String orderId;
    private final Date orderDate;
    private final ShoppingCart cart;
    private final double finalAmount;

    public Order(ShoppingCart cart) {

        this.orderId = "ORD" + (orderCounter++);
        this.orderDate = new Date();
        this.cart = cart;

        // Reduce stock
        for (CartItem item : cart.getItems()) {

            Product p = item.getProduct();

            p.setStockQuantity(
                    p.getStockQuantity() - item.getQuantity()
            );
        }

        this.finalAmount = calculateFinalAmount();
    }

    // Calculate final amount
    private double calculateFinalAmount() {

        double total = cart.getTotalAmount();

        // Add 18% GST
        return total * 1.18;
    }

    // Display order
    public void displayOrder() {

        System.out.println("\n========== ORDER DETAILS ==========");

        System.out.println("Order ID: " + orderId);
        System.out.println("Order Date: " + orderDate);

        cart.displayCart();

        System.out.println("\nOrder Summary");

        System.out.printf("Subtotal: ₹%.2f%n",
                cart.getTotalAmount());

        System.out.printf("GST (18%%): ₹%.2f%n",
                cart.getTotalAmount() * 0.18);

        System.out.printf("Final Amount: ₹%.2f%n",
                finalAmount);

        System.out.println("Thank you for your order!");
    }
}

// Main Class
public class EcommerceSystem {

    public static void main(String[] args) {

        // Create products
        ElectronicsProduct laptop
                = new ElectronicsProduct(
                        "E101",
                        "Laptop",
                        50000,
                        "Gaming Laptop",
                        10,
                        "Dell",
                        24
                );

        ClothingProduct tshirt
                = new ClothingProduct(
                        "C101",
                        "T-Shirt",
                        1000,
                        "Cotton T-Shirt",
                        50,
                        "L",
                        "Black",
                        "Cotton"
                );

        // Display products
        System.out.println("\n========== PRODUCT DETAILS ==========\n");

        laptop.displayInfo();
        tshirt.displayInfo();

        // Create shopping cart
        ShoppingCart cart = new ShoppingCart();

        // Add items
        cart.addItem(laptop, 1);
        cart.addItem(tshirt, 2);

        // Display cart
        cart.displayCart();

        // Create order
        Order order = new Order(cart);

        // Display order
        order.displayOrder();
    }
}
