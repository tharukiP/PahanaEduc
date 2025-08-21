package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.*;

@WebServlet(name = "AdminServlet", value = "/AdminServlet")
@MultipartConfig
public class AdminServlet extends HttpServlet {
    private static final String CUSTOMER_FILE = "customer-info.txt";
    private static final String REGISTERED_CUSTOMER_FILE = "registered-customer-info.txt";
    private static final String PRODUCTS_FILE = "Books-Info.txt";
    private static final String CATEGORIES_FILE = "Books-Categories.txt";
    private static final String BILLINGS_FILE = "Billings-info.txt";

    // Use the same path as RegisterServlet
    private static final String TARGET_DATA_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            switch (action) {
                case "getProducts":
                    getProducts(response);
                    break;
                case "getCategories":
                    getCategories(response);
                    break;
                case "getCustomers":
                    getCustomers(response);
                    break;
                case "getBillings":
                    getBillings(response);
                    break;
                default:
                    response.getWriter().write("[]");
            }
        } catch (Exception e) {
            response.getWriter().write("[]");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        try {
            switch (action) {
                case "addProduct":
                    addProduct(request, response);
                    break;
                case "updateProduct":
                    updateProduct(request, response);
                    break;
                case "addCategory":
                    addCategory(request, response);
                    break;
                case "addCustomer":
                    addCustomer(request, response);
                    break;
                case "deleteProduct":
                    deleteProduct(request, response);
                    break;
                case "deleteCustomer":
                    deleteCustomer(request, response);
                    break;
                case "deleteBilling":
                    deleteBilling(request, response);
                    break;
                default:
                    response.getWriter().write("Error: Invalid action");
            }
        } catch (Exception e) {
            response.getWriter().write("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void getCustomers(HttpServletResponse response) throws IOException {
        List<Map<String, String>> customers = new ArrayList<>();

        // Read from both customer files using the same path mechanism as RegisterServlet
        readCustomersFromFile(getTargetDataFilePath(CUSTOMER_FILE), customers);
        readCustomersFromFile(getTargetDataFilePath(REGISTERED_CUSTOMER_FILE), customers);

        response.getWriter().write(convertToJson(customers));
    }

    private void readCustomersFromFile(String filePath, List<Map<String, String>> customers) throws IOException {
        File file = new File(filePath);
        System.out.println("Reading customers from: " + filePath);

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6) {
                        Map<String, String> customer = new HashMap<>();
                        customer.put("accountNumber", parts[0].trim());
                        customer.put("fullName", parts[1].trim());
                        customer.put("email", parts[2].trim());
                        customer.put("address", parts[3].trim());
                        customer.put("telephone", parts[4].trim());
                        customer.put("password", parts[5].trim());
                        customer.put("source", file.getName());
                        customers.add(customer);
                    }
                }
            }
        }
    }

    private void addCustomer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String accountNumber = request.getParameter("accountNumber");
        String fullName = request.getParameter("customerName");
        String email = request.getParameter("customerEmail");
        String address = request.getParameter("customerAddress");
        String telephone = request.getParameter("customerTelephone");
        String password = request.getParameter("customerPassword");

        String customerData = String.format("%s, %s, %s, %s, %s, %s",
                accountNumber, fullName, email, address, telephone, password);

        // Use the same saving mechanism as RegisterServlet
        boolean saveSuccess = saveCustomerToFileWithRetry(customerData, CUSTOMER_FILE);

        if (saveSuccess) {
            System.out.println("✓ Customer added via admin to customer-info.txt: " + customerData);
            response.getWriter().write("Customer added successfully");
        } else {
            System.err.println("✗ Failed to save customer data");
            response.getWriter().write("Error: Failed to save customer data");
        }
    }

    private boolean saveCustomerToFileWithRetry(String customerData, String filename) {
        // Try multiple approaches to save the file (same as RegisterServlet)

        // Approach 1: Use the target data path
        if (saveCustomerToFile(customerData, TARGET_DATA_PATH, filename)) {
            return true;
        }

        // Approach 2: Use servlet context real path
        String contextPath = getServletContext().getRealPath("/");
        if (contextPath != null) {
            String contextDataPath = contextPath + "data";
            System.out.println("Trying context data path: " + contextDataPath);
            if (saveCustomerToFile(customerData, contextDataPath, filename)) {
                return true;
            }
        }

        // Approach 3: Use WEB-INF directory
        String webInfPath = getServletContext().getRealPath("/WEB-INF/");
        if (webInfPath != null) {
            System.out.println("Trying WEB-INF path: " + webInfPath);
            if (saveCustomerToFile(customerData, webInfPath, filename)) {
                return true;
            }
        }

        return false;
    }

    private boolean saveCustomerToFile(String customerData, String directoryPath, String filename) {
        System.out.println("=== ATTEMPTING TO SAVE TO: " + directoryPath + " ===");

        try {
            // Create directory structure
            File dataDir = new File(directoryPath);
            System.out.println("Directory path: " + dataDir.getAbsolutePath());
            System.out.println("Directory exists: " + dataDir.exists());

            if (!dataDir.exists()) {
                System.out.println("Creating directory...");
                boolean created = dataDir.mkdirs();
                System.out.println("Directory created: " + created);

                if (!created) {
                    System.err.println("✗ Failed to create directory: " + directoryPath);
                    return false;
                }
            }

            // Check directory permissions
            System.out.println("Directory readable: " + dataDir.canRead());
            System.out.println("Directory writable: " + dataDir.canWrite());

            if (!dataDir.canWrite()) {
                System.err.println("✗ Directory is not writable: " + directoryPath);
                return false;
            }

            // Prepare file path
            String filePath = directoryPath + File.separator + filename;
            File file = new File(filePath);
            System.out.println("Target file path: " + filePath);
            System.out.println("File exists: " + file.exists());

            // Write data to file using simple FileWriter
            System.out.println("Writing data to file...");
            try (FileWriter fileWriter = new FileWriter(file, true);
                 BufferedWriter bufferedWriter = new BufferedWriter(fileWriter)) {

                bufferedWriter.write(customerData);
                bufferedWriter.newLine();
                bufferedWriter.flush();

                System.out.println("✓ Data written successfully");
            }

            // Verify the data was written
            if (file.exists() && file.length() > 0) {
                System.out.println("✓ File size after write: " + file.length() + " bytes");
                return true;
            } else {
                System.err.println("✗ File verification failed");
                return false;
            }

        } catch (IOException e) {
            System.err.println("✗ IOException: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("✗ Unexpected exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void deleteCustomer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String accountNumber = request.getParameter("accountNumber");

        // Delete from both files
        boolean deletedFromAdmin = deleteCustomerFromFile(getTargetDataFilePath(CUSTOMER_FILE), accountNumber);
        boolean deletedFromRegistered = deleteCustomerFromFile(getTargetDataFilePath(REGISTERED_CUSTOMER_FILE), accountNumber);

        if (deletedFromAdmin || deletedFromRegistered) {
            response.getWriter().write("Customer deleted successfully");
        } else {
            response.getWriter().write("Customer not found");
        }
    }

    private boolean deleteCustomerFromFile(String filePath, String accountNumber) throws IOException {
        List<String> customers = new ArrayList<>();
        File file = new File(filePath);
        boolean found = false;

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6 && parts[0].trim().equals(accountNumber)) {
                        found = true; // Skip this line (delete it)
                    } else {
                        customers.add(line);
                    }
                }
            }

            if (found) {
                try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                    for (String customer : customers) {
                        writer.println(customer);
                    }
                }
            }
        }

        return found;
    }

    // Use the same path mechanism as RegisterServlet
    private String getTargetDataFilePath(String filename) {
        return TARGET_DATA_PATH + File.separator + filename;
    }

    // Rest of the methods remain the same...
    private void getProducts(HttpServletResponse response) throws IOException {
        List<Map<String, Object>> products = new ArrayList<>();
        File file = new File(getTargetDataFilePath(PRODUCTS_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6) {
                        Map<String, Object> product = new HashMap<>();
                        product.put("bookId", parts[0].trim());
                        product.put("title", parts[1].trim());
                        product.put("author", parts[2].trim());
                        product.put("category", parts[3].trim());
                        product.put("quantity", Integer.parseInt(parts[4].trim()));
                        product.put("price", Double.parseDouble(parts[5].trim()));
                        products.add(product);
                    }
                }
            }
        }

        response.getWriter().write(convertToJson(products));
    }

    private void getCategories(HttpServletResponse response) throws IOException {
        List<Map<String, String>> categories = new ArrayList<>();
        File file = new File(getTargetDataFilePath(CATEGORIES_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        Map<String, String> category = new HashMap<>();
                        category.put("id", parts[0].trim());
                        category.put("name", parts[1].trim());
                        categories.add(category);
                    }
                }
            }
        }

        response.getWriter().write(convertToJson(categories));
    }

    private void getBillings(HttpServletResponse response) throws IOException {
        List<Map<String, String>> billings = new ArrayList<>();
        File file = new File(getTargetDataFilePath(BILLINGS_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 7) {
                        Map<String, String> billing = new HashMap<>();
                        billing.put("id", parts[0].trim());
                        billing.put("accountNumber", parts[1].trim());
                        billing.put("fullName", parts[2].trim());
                        billing.put("address", parts[3].trim());
                        billing.put("telephone", parts[4].trim());
                        billing.put("billingMethod", parts[5].trim());
                        billing.put("orderSummary", parts[6].trim());
                        billings.add(billing);
                    }
                }
            }
        }

        response.getWriter().write(convertToJson(billings));
    }

    private void addProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String bookId = request.getParameter("bookId");
        String title = request.getParameter("bookTitle");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String quantity = request.getParameter("quantity");
        String price = request.getParameter("price");

        String productData = String.format("%s, %s, %s, %s, %s, %s",
                bookId, title, author, category, quantity, price);

        try (PrintWriter writer = new PrintWriter(new FileWriter(getTargetDataFilePath(PRODUCTS_FILE), true))) {
            writer.println(productData);
        }

        response.getWriter().write("Product added successfully");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String bookId = request.getParameter("bookId");
        String title = request.getParameter("bookTitle");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String quantity = request.getParameter("quantity");
        String price = request.getParameter("price");

        List<String> products = new ArrayList<>();
        File file = new File(getTargetDataFilePath(PRODUCTS_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6 && parts[0].trim().equals(bookId)) {
                        line = String.format("%s, %s, %s, %s, %s, %s",
                                bookId, title, author, category, quantity, price);
                    }
                    products.add(line);
                }
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(getTargetDataFilePath(PRODUCTS_FILE)))) {
            for (String product : products) {
                writer.println(product);
            }
        }

        response.getWriter().write("Product updated successfully");
    }

    private void addCategory(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String categoryId = request.getParameter("categoryId");
        String categoryTitle = request.getParameter("categoryTitle");

        String categoryData = String.format("%s, %s", categoryId, categoryTitle);

        try (PrintWriter writer = new PrintWriter(new FileWriter(getTargetDataFilePath(CATEGORIES_FILE), true))) {
            writer.println(categoryData);
        }

        response.getWriter().write("Category added successfully");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String bookId = request.getParameter("bookId");
        List<String> products = new ArrayList<>();
        File file = new File(getTargetDataFilePath(PRODUCTS_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6 && !parts[0].trim().equals(bookId)) {
                        products.add(line);
                    }
                }
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(getTargetDataFilePath(PRODUCTS_FILE)))) {
            for (String product : products) {
                writer.println(product);
            }
        }

        response.getWriter().write("Product deleted successfully");
    }

    private void deleteBilling(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String billingId = request.getParameter("billingId");
        List<String> billings = new ArrayList<>();
        File file = new File(getTargetDataFilePath(BILLINGS_FILE));

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 7 && !parts[0].trim().equals(billingId)) {
                        billings.add(line);
                    }
                }
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(getTargetDataFilePath(BILLINGS_FILE)))) {
            for (String billing : billings) {
                writer.println(billing);
            }
        }

        response.getWriter().write("Billing deleted successfully");
    }

    // Helper methods for JSON conversion
    private String convertToJson(List<?> data) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < data.size(); i++) {
            Object item = data.get(i);
            if (item instanceof Map) {
                json.append(mapToJson((Map<?, ?>) item));
            }
            if (i < data.size() - 1) {
                json.append(",");
            }
        }
        json.append("]");
        return json.toString();
    }

    private String mapToJson(Map<?, ?> map) {
        StringBuilder json = new StringBuilder("{");
        int index = 0;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            json.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(escapeJson(value.toString())).append("\"");
            } else if (value instanceof Number) {
                json.append(value);
            } else {
                json.append("\"").append(escapeJson(value.toString())).append("\"");
            }
            if (index < map.size() - 1) {
                json.append(",");
            }
            index++;
        }
        json.append("}");
        return json.toString();
    }

    private String escapeJson(String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
