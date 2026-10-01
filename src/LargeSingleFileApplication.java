import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * LargeSingleFileApplication
 *
 * A deliberately large Java application contained in a single file.
 *
 * Compile:
 *   javac LargeSingleFileApplication.java
 *
 * Run:
 *   java LargeSingleFileApplication
 */
public class LargeSingleFileApplication {

    private static final String APPLICATION_NAME = "Enterprise Order Management System";
    private static final String VERSION = "1.0.0";

    private static final Logger logger = new Logger();

    private static final UserRepository userRepository = new UserRepository();
    private static final ProductRepository productRepository = new ProductRepository();
    private static final OrderRepository orderRepository = new OrderRepository();

    private static final ProductService productService =
            new ProductService(productRepository);

    private static final UserService userService =
            new UserService(userRepository);

    private static final OrderService orderService =
            new OrderService(
                    orderRepository,
                    userRepository,
                    productRepository
            );

    public static void main(String[] args) {

        logger.info("Starting " + APPLICATION_NAME);
        logger.info("Version: " + VERSION);

        printBanner();

        initializeData();

        demonstrateUsers();
        demonstrateProducts();
        demonstrateOrders();
        demonstrateSearch();
        demonstrateStreams();
        demonstrateConcurrency();
        demonstrateFileOperations();
        demonstrateReporting();

        logger.info("Application execution completed.");

        shutdown();
    }

    // ============================================================
    // APPLICATION INITIALIZATION
    // ============================================================

    private static void printBanner() {

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       ENTERPRISE ORDER MANAGEMENT SYSTEM");
        System.out.println("======================================================");
        System.out.println("Application : " + APPLICATION_NAME);
        System.out.println("Version     : " + VERSION);
        System.out.println("Java        : " + System.getProperty("java.version"));
        System.out.println("OS          : " + System.getProperty("os.name"));
        System.out.println("User        : " + System.getProperty("user.name"));
        System.out.println("======================================================");
        System.out.println();
    }

    private static void initializeData() {

        logger.info("Initializing sample data...");

        userService.createUser(
                "Rajesh Kumar",
                "rajesh@example.com",
                "ADMIN",
                "Tokyo"
        );

        userService.createUser(
                "John Smith",
                "john@example.com",
                "CUSTOMER",
                "New York"
        );

        userService.createUser(
                "Sarah Wilson",
                "sarah@example.com",
                "CUSTOMER",
                "London"
        );

        userService.createUser(
                "Michael Brown",
                "michael@example.com",
                "CUSTOMER",
                "Sydney"
        );

        productService.createProduct(
                "MacBook Pro M4",
                "Laptop",
                2499.99,
                25
        );

        productService.createProduct(
                "Dell XPS 15",
                "Laptop",
                1899.99,
                40
        );

        productService.createProduct(
                "iPhone 17 Pro",
                "Mobile",
                1299.99,
                100
        );

        productService.createProduct(
                "Samsung Galaxy S26",
                "Mobile",
                1199.99,
                80
        );

        productService.createProduct(
                "Sony WH-1000XM6",
                "Audio",
                399.99,
                50
        );

        productService.createProduct(
                "Logitech MX Master",
                "Accessories",
                119.99,
                200
        );

        logger.info("Sample data initialized.");
    }

    // ============================================================
    // USER DEMONSTRATION
    // ============================================================

    private static void demonstrateUsers() {

        System.out.println("\n--- USERS ---");

        List<User> users = userService.getAllUsers();

        for (User user : users) {
            System.out.println(user);
        }

        System.out.println("\nCustomers:");

        userService.getUsersByRole("CUSTOMER")
                .forEach(System.out::println);
    }

    // ============================================================
    // PRODUCT DEMONSTRATION
    // ============================================================

    private static void demonstrateProducts() {

        System.out.println("\n--- PRODUCTS ---");

        productService.getAllProducts()
                .forEach(System.out::println);

        System.out.println("\nProducts above $1000:");

        productService.getProductsAbovePrice(1000)
                .forEach(System.out::println);

        System.out.println("\nProducts in Laptop category:");

        productService.getProductsByCategory("Laptop")
                .forEach(System.out::println);
    }

    // ============================================================
    // ORDER DEMONSTRATION
    // ============================================================

    private static void demonstrateOrders() {

        System.out.println("\n--- ORDERS ---");

        User rajesh =
                userService.findByEmail("rajesh@example.com");

        User john =
                userService.findByEmail("john@example.com");

        Product macbook =
                productService.findByName("MacBook Pro M4");

        Product iphone =
                productService.findByName("iPhone 17 Pro");

        Product sony =
                productService.findByName("Sony WH-1000XM6");

        if (rajesh != null && macbook != null && iphone != null) {

            Order order1 =
                    orderService.createOrder(
                            rajesh.getId(),
                            Arrays.asList(
                                    new OrderItem(macbook, 1),
                                    new OrderItem(iphone, 2)
                            )
                    );

            System.out.println(order1);
        }

        if (john != null && sony != null) {

            Order order2 =
                    orderService.createOrder(
                            john.getId(),
                            Arrays.asList(
                                    new OrderItem(sony, 1)
                            )
                    );

            System.out.println(order2);
        }

        System.out.println("\nAll orders:");

        orderService.getAllOrders()
                .forEach(System.out::println);
    }

    // ============================================================
    // SEARCH
    // ============================================================

    private static void demonstrateSearch() {

        System.out.println("\n--- SEARCH ---");

        String keyword = "Pro";

        List<Product> results =
                productService.search(keyword);

        System.out.println(
                "Search results for: " + keyword
        );

        results.forEach(System.out::println);

        System.out.println("\nSorted by price:");

        productService.sortByPrice()
                .forEach(System.out::println);
    }

    // ============================================================
    // STREAM API
    // ============================================================

    private static void demonstrateStreams() {

        System.out.println("\n--- STREAM API ---");

        List<Product> products =
                productService.getAllProducts();

        double averagePrice =
                products.stream()
                        .mapToDouble(Product::getPrice)
                        .average()
                        .orElse(0);

        System.out.println(
                "Average product price: " + averagePrice
        );

        double maximumPrice =
                products.stream()
                        .mapToDouble(Product::getPrice)
                        .max()
                        .orElse(0);

        System.out.println(
                "Maximum price: " + maximumPrice
        );

        Map<String, List<Product>> grouped =
                products.stream()
                        .collect(
                                Collectors.groupingBy(
                                        Product::getCategory
                                )
                        );

        grouped.forEach(
                (category, list) -> {

                    System.out.println(
                            "\nCategory: " + category
                    );

                    list.forEach(
                            product ->
                                    System.out.println(
                                            "  " + product.getName()
                                    )
                    );
                }
        );

        List<String> expensiveProducts =
                products.stream()
                        .filter(
                                p -> p.getPrice() > 1000
                        )
                        .map(Product::getName)
                        .sorted()
                        .collect(Collectors.toList());

        System.out.println(
                "\nExpensive products:"
        );

        expensiveProducts.forEach(
                System.out::println
        );
    }

    // ============================================================
    // CONCURRENCY
    // ============================================================

    private static void demonstrateConcurrency() {

        System.out.println("\n--- CONCURRENCY ---");

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        List<Callable<String>> tasks =
                new ArrayList<>();

        for (int i = 1; i <= 10; i++) {

            final int taskNumber = i;

            tasks.add(
                    () -> {

                        Thread.sleep(
                                100L * taskNumber
                        );

                        return "Task " +
                                taskNumber +
                                " completed by " +
                                Thread.currentThread()
                                        .getName();
                    }
            );
        }

        try {

            List<Future<String>> results =
                    executor.invokeAll(tasks);

            for (Future<String> result : results) {

                System.out.println(
                        result.get()
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread()
                    .interrupt();

            logger.error(
                    "Thread interrupted",
                    e
            );

        } catch (ExecutionException e) {

            logger.error(
                    "Task execution failed",
                    e
            );

        } finally {

            executor.shutdown();
        }
    }

    // ============================================================
    // FILE OPERATIONS
    // ============================================================

    private static void demonstrateFileOperations() {

        System.out.println("\n--- FILE OPERATIONS ---");

        Path file =
                Paths.get(
                        System.getProperty("java.io.tmpdir"),
                        "enterprise-orders.txt"
                );

        try {

            List<String> lines =
                    Arrays.asList(
                            "Enterprise Order Management",
                            "Generated: " +
                                    LocalDateTime.now(),
                            "Status: SUCCESS"
                    );

            Files.write(
                    file,
                    lines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            System.out.println(
                    "File created: " + file
            );

            List<String> content =
                    Files.readAllLines(file);

            content.forEach(
                    System.out::println
            );

        } catch (IOException e) {

            logger.error(
                    "File operation failed",
                    e
            );
        }
    }

    // ============================================================
    // REPORTING
    // ============================================================

    private static void demonstrateReporting() {

        System.out.println("\n--- REPORT ---");

        Report report =
                new Report(orderService);

        report.printSummary();
    }

    private static void shutdown() {

        logger.info(
                "Shutting down application..."
        );
    }

    // ============================================================
    // ENUMS
    // ============================================================

    enum OrderStatus {

        CREATED,
        CONFIRMED,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }

    // ============================================================
    // INTERFACES
    // ============================================================

    interface Identifiable {

        int getId();
    }

    interface Repository<T extends Identifiable> {

        T save(T entity);

        Optional<T> findById(int id);

        List<T> findAll();

        void delete(int id);

        long count();
    }

    // ============================================================
    // USER
    // ============================================================

    static class User implements Identifiable {

        private final int id;

        private String name;

        private String email;

        private String role;

        private String location;

        private boolean active;

        private final LocalDateTime createdAt;

        public User(
                int id,
                String name,
                String email,
                String role,
                String location
        ) {

            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.location = location;
            this.active = true;
            this.createdAt = LocalDateTime.now();
        }

        @Override
        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        @Override
        public String toString() {

            return "User{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    ", location='" + location + '\'' +
                    ", active=" + active +
                    ", createdAt=" + createdAt +
                    '}';
        }
    }

    // ============================================================
    // PRODUCT
    // ============================================================

    static class Product implements Identifiable {

        private final int id;

        private String name;

        private String category;

        private double price;

        private int stock;

        private boolean active;

        private final LocalDateTime createdAt;

        public Product(
                int id,
                String name,
                String category,
                double price,
                int stock
        ) {

            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
            this.active = true;
            this.createdAt = LocalDateTime.now();
        }

        @Override
        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {

            if (price < 0) {
                throw new IllegalArgumentException(
                        "Price cannot be negative"
                );
            }

            this.price = price;
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {

            if (stock < 0) {
                throw new IllegalArgumentException(
                        "Stock cannot be negative"
                );
            }

            this.stock = stock;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isAvailable(int quantity) {
            return active && stock >= quantity;
        }

        public void reduceStock(int quantity) {

            if (!isAvailable(quantity)) {

                throw new IllegalStateException(
                        "Insufficient stock for " +
                                name
                );
            }

            stock -= quantity;
        }

        public void increaseStock(int quantity) {

            if (quantity < 0) {

                throw new IllegalArgumentException(
                        "Quantity cannot be negative"
                );
            }

            stock += quantity;
        }

        @Override
        public String toString() {

            return "Product{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", category='" + category + '\'' +
                    ", price=" + price +
                    ", stock=" + stock +
                    ", active=" + active +
                    '}';
        }
    }

    // ============================================================
    // ORDER ITEM
    // ============================================================

    static class OrderItem {

        private final Product product;

        private final int quantity;

        private final double unitPrice;

        public OrderItem(
                Product product,
                int quantity
        ) {

            if (quantity <= 0) {

                throw new IllegalArgumentException(
                        "Quantity must be greater than zero"
                );
            }

            this.product = product;
            this.quantity = quantity;
            this.unitPrice = product.getPrice();
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public double getTotal() {
            return unitPrice * quantity;
        }

        @Override
        public String toString() {

            return product.getName() +
                    " x " +
                    quantity +
                    " = $" +
                    getTotal();
        }
    }

    // ============================================================
    // ORDER
    // ============================================================

    static class Order implements Identifiable {

        private final int id;

        private final User user;

        private final List<OrderItem> items;

        private OrderStatus status;

        private final LocalDateTime createdAt;

        public Order(
                int id,
                User user,
                List<OrderItem> items
        ) {

            this.id = id;

            this.user = Objects.requireNonNull(
                    user,
                    "User cannot be null"
            );

            this.items =
                    new ArrayList<>(items);

            this.status =
                    OrderStatus.CREATED;

            this.createdAt =
                    LocalDateTime.now();
        }

        @Override
        public int getId() {
            return id;
        }

        public User getUser() {
            return user;
        }

        public List<OrderItem> getItems() {
            return Collections.unmodifiableList(
                    items
            );
        }

        public OrderStatus getStatus() {
            return status;
        }

        public void setStatus(
                OrderStatus status
        ) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public double getSubtotal() {

            return items.stream()
                    .mapToDouble(
                            OrderItem::getTotal
                    )
                    .sum();
        }

        public double getTax() {

            return getSubtotal() * 0.10;
        }

        public double getShipping() {

            if (getSubtotal() >= 1000) {
                return 0;
            }

            return 25;
        }

        public double getTotal() {

            return getSubtotal()
                    + getTax()
                    + getShipping();
        }

        @Override
        public String toString() {

            StringBuilder builder =
                    new StringBuilder();

            builder.append("\nOrder #")
                    .append(id)
                    .append("\n");

            builder.append("Customer: ")
                    .append(user.getName())
                    .append("\n");

            builder.append("Status: ")
                    .append(status)
                    .append("\n");

            builder.append("Items:\n");

            for (OrderItem item : items) {

                builder.append("  - ")
                        .append(item)
                        .append("\n");
            }

            builder.append(
                    "Subtotal: $"
            ).append(getSubtotal());

            builder.append(
                    "\nTax: $"
            ).append(getTax());

            builder.append(
                    "\nShipping: $"
            ).append(getShipping());

            builder.append(
                    "\nTotal: $"
            ).append(getTotal());

            return builder.toString();
        }
    }

    // ============================================================
    // BASE REPOSITORY
    // ============================================================

    static abstract class InMemoryRepository<T extends Identifiable>
            implements Repository<T> {

        protected final Map<Integer, T> database =
                new ConcurrentHashMap<>();

        @Override
        public T save(T entity) {

            database.put(
                    entity.getId(),
                    entity
            );

            return entity;
        }

        @Override
        public Optional<T> findById(int id) {

            return Optional.ofNullable(
                    database.get(id)
            );
        }

        @Override
        public List<T> findAll() {

            return new ArrayList<>(
                    database.values()
            );
        }

        @Override
        public void delete(int id) {

            database.remove(id);
        }

        @Override
        public long count() {

            return database.size();
        }
    }

    // ============================================================
    // USER REPOSITORY
    // ============================================================

    static class UserRepository
            extends InMemoryRepository<User> {

        public Optional<User> findByEmail(
                String email
        ) {

            return database.values()
                    .stream()
                    .filter(
                            user ->
                                    user.getEmail()
                                            .equalsIgnoreCase(
                                                    email
                                            )
                    )
                    .findFirst();
        }

        public List<User> findByRole(
                String role
        ) {

            return database.values()
                    .stream()
                    .filter(
                            user ->
                                    user.getRole()
                                            .equalsIgnoreCase(
                                                    role
                                            )
                    )
                    .collect(
                            Collectors.toList()
                    );
        }
    }

    // ============================================================
    // PRODUCT REPOSITORY
    // ============================================================

    static class ProductRepository
            extends InMemoryRepository<Product> {

        public Optional<Product> findByName(
                String name
        ) {

            return database.values()
                    .stream()
                    .filter(
                            product ->
                                    product.getName()
                                            .equalsIgnoreCase(
                                                    name
                                            )
                    )
                    .findFirst();
        }

        public List<Product> findByCategory(
                String category
        ) {

            return database.values()
                    .stream()
                    .filter(
                            product ->
                                    product.getCategory()
                                            .equalsIgnoreCase(
                                                    category
                                            )
                    )
                    .collect(
                            Collectors.toList()
                    );
        }
    }

    // ============================================================
    // ORDER REPOSITORY
    // ============================================================

    static class OrderRepository
            extends InMemoryRepository<Order> {

        public List<Order> findByUser(
                int userId
        ) {

            return database.values()
                    .stream()
                    .filter(
                            order ->
                                    order.getUser()
                                            .getId()
                                            == userId
                    )
                    .collect(
                            Collectors.toList()
                    );
        }

        public List<Order> findByStatus(
                OrderStatus status
        ) {

            return database.values()
                    .stream()
                    .filter(
                            order ->
                                    order.getStatus()
                                            == status
                    )
                    .collect(
                            Collectors.toList()
                    );
        }
    }

    // ============================================================
    // USER SERVICE
    // ============================================================

    static class UserService {

        private final UserRepository repository;

        private final AtomicInteger sequence =
                new AtomicInteger(1000);

        public UserService(
                UserRepository repository
        ) {
            this.repository = repository;
        }

        public User createUser(
                String name,
                String email,
                String role,
                String location
        ) {

            validateUser(
                    name,
                    email,
                    role
            );

            if (repository.findByEmail(email)
                    .isPresent()) {

                throw new IllegalArgumentException(
                        "Email already exists: " +
                                email
                );
            }

            User user =
                    new User(
                            sequence.incrementAndGet(),
                            name,
                            email,
                            role,
                            location
                    );

            repository.save(user);

            logger.info(
                    "Created user: " +
                            user.getEmail()
            );

            return user;
        }

        private void validateUser(
                String name,
                String email,
                String role
        ) {

            if (name == null ||
                    name.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Name is required"
                );
            }

            if (email == null ||
                    !email.contains("@")) {

                throw new IllegalArgumentException(
                        "Invalid email"
                );
            }

            if (role == null ||
                    role.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Role is required"
                );
            }
        }

        public User findByEmail(
                String email
        ) {

            return repository
                    .findByEmail(email)
                    .orElse(null);
        }

        public List<User> getAllUsers() {

            return repository.findAll();
        }

        public List<User> getUsersByRole(
                String role
        ) {

            return repository.findByRole(role);
        }
    }

    // ============================================================
    // PRODUCT SERVICE
    // ============================================================

    static class ProductService {

        private final ProductRepository repository;

        private final AtomicInteger sequence =
                new AtomicInteger(2000);

        public ProductService(
                ProductRepository repository
        ) {
            this.repository = repository;
        }

        public Product createProduct(
                String name,
                String category,
                double price,
                int stock
        ) {

            validateProduct(
                    name,
                    category,
                    price,
                    stock
            );

            Product product =
                    new Product(
                            sequence.incrementAndGet(),
                            name,
                            category,
                            price,
                            stock
                    );

            repository.save(product);

            return product;
        }

        private void validateProduct(
                String name,
                String category,
                double price,
                int stock
        ) {

            if (name == null ||
                    name.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Product name is required"
                );
            }

            if (category == null ||
                    category.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Category is required"
                );
            }

            if (price < 0) {

                throw new IllegalArgumentException(
                        "Price cannot be negative"
                );
            }

            if (stock < 0) {

                throw new IllegalArgumentException(
                        "Stock cannot be negative"
                );
            }
        }

        public List<Product> getAllProducts() {

            return repository.findAll();
        }

        public Product findByName(
                String name
        ) {

            return repository
                    .findByName(name)
                    .orElse(null);
        }

        public List<Product> getProductsByCategory(
                String category
        ) {

            return repository
                    .findByCategory(category);
        }

        public List<Product> getProductsAbovePrice(
                double price
        ) {

            return repository.findAll()
                    .stream()
                    .filter(
                            product ->
                                    product.getPrice()
                                            > price
                    )
                    .collect(
                            Collectors.toList()
                    );
        }

        public List<Product> search(
                String keyword
        ) {

            String search =
                    keyword.toLowerCase();

            return repository.findAll()
                    .stream()
                    .filter(
                            product ->
                                    product.getName()
                                            .toLowerCase()
                                            .contains(search)
                                            ||
                                    product.getCategory()
                                            .toLowerCase()
                                            .contains(search)
                    )
                    .collect(
                            Collectors.toList()
                    );
        }

        public List<Product> sortByPrice() {

            return repository.findAll()
                    .stream()
                    .sorted(
                            Comparator.comparingDouble(
                                    Product::getPrice
                            )
                    )
                    .collect(
                            Collectors.toList()
                    );
        }
    }

    // ============================================================
    // ORDER SERVICE
    // ============================================================

    static class OrderService {

        private final OrderRepository orderRepository;

        private final UserRepository userRepository;

        private final ProductRepository productRepository;

        private final AtomicInteger sequence =
                new AtomicInteger(5000);

        public OrderService(
                OrderRepository orderRepository,
                UserRepository userRepository,
                ProductRepository productRepository
        ) {

            this.orderRepository =
                    orderRepository;

            this.userRepository =
                    userRepository;

            this.productRepository =
                    productRepository;
        }

        public synchronized Order createOrder(
                int userId,
                List<OrderItem> items
        ) {

            User user =
                    userRepository
                            .findById(userId)
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "User not found"
                                            )
                            );

            if (!user.isActive()) {

                throw new IllegalStateException(
                        "User is inactive"
                );
            }

            if (items == null ||
                    items.isEmpty()) {

                throw new IllegalArgumentException(
                        "Order must contain items"
                );
            }

            validateStock(items);

            for (OrderItem item : items) {

                Product product =
                        productRepository
                                .findById(
                                        item.getProduct()
                                                .getId()
                                )
                                .orElseThrow(
                                        () ->
                                                new IllegalArgumentException(
                                                        "Product not found"
                                                )
                                );

                product.reduceStock(
                        item.getQuantity()
                );
            }

            Order order =
                    new Order(
                            sequence.incrementAndGet(),
                            user,
                            items
                    );

            order.setStatus(
                    OrderStatus.CONFIRMED
            );

            orderRepository.save(order);

            logger.info(
                    "Created order #" +
                            order.getId()
            );

            return order;
        }

        private void validateStock(
                List<OrderItem> items
        ) {

            for (OrderItem item : items) {

                Product product =
                        item.getProduct();

                if (!product.isAvailable(
                        item.getQuantity()
                )) {

                    throw new IllegalStateException(
                            "Insufficient stock: " +
                                    product.getName()
                    );
                }
            }
        }

        public List<Order> getAllOrders() {

            return orderRepository.findAll();
        }

        public List<Order> getOrdersByUser(
                int userId
        ) {

            return orderRepository
                    .findByUser(userId);
        }

        public List<Order> getOrdersByStatus(
                OrderStatus status
        ) {

            return orderRepository
                    .findByStatus(status);
        }

        public double getTotalRevenue() {

            return orderRepository
                    .findAll()
                    .stream()
                    .filter(
                            order ->
                                    order.getStatus()
                                            != OrderStatus.CANCELLED
                    )
                    .mapToDouble(
                            Order::getTotal
                    )
                    .sum();
        }
    }

    // ============================================================
    // REPORT
    // ============================================================

    static class Report {

        private final OrderService orderService;

        public Report(
                OrderService orderService
        ) {
            this.orderService = orderService;
        }

        public void printSummary() {

            List<Order> orders =
                    orderService.getAllOrders();

            long totalOrders =
                    orders.size();

            long confirmedOrders =
                    orders.stream()
                            .filter(
                                    order ->
                                            order.getStatus()
                                                    == OrderStatus.CONFIRMED
                            )
                            .count();

            double revenue =
                    orderService.getTotalRevenue();

            double averageOrder =
                    totalOrders == 0
                            ? 0
                            : revenue / totalOrders;

            System.out.println(
                    "Total Orders     : " +
                            totalOrders
            );

            System.out.println(
                    "Confirmed Orders : " +
                            confirmedOrders
            );

            System.out.println(
                    "Revenue          : $" +
                            String.format(
                                    "%.2f",
                                    revenue
                            )
            );

            System.out.println(
                    "Average Order    : $" +
                            String.format(
                                    "%.2f",
                                    averageOrder
                            )
            );

            Map<OrderStatus, Long> statusSummary =
                    orders.stream()
                            .collect(
                                    Collectors.groupingBy(
                                            Order::getStatus,
                                            Collectors.counting()
                                    )
                            );

            System.out.println(
                    "\nOrder Status Summary:"
            );

            statusSummary.forEach(
                    (status, count) ->
                            System.out.println(
                                    status +
                                            " = " +
                                            count
                            )
            );
        }
    }

    // ============================================================
    // LOGGER
    // ============================================================

    static class Logger {

        private static final DateTimeFormatter FORMATTER =
                DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm:ss"
                );

        public void info(
                String message
        ) {

            System.out.println(
                    "[" +
                            LocalDateTime.now()
                                    .format(FORMATTER) +
                            "] [INFO] " +
                            message
            );
        }

        public void error(
                String message,
                Throwable throwable
        ) {

            System.err.println(
                    "[" +
                            LocalDateTime.now()
                                    .format(FORMATTER) +
                            "] [ERROR] " +
                            message
            );

            if (throwable != null) {

                throwable.printStackTrace(
                        System.err
                );
            }
        }
    }
}
