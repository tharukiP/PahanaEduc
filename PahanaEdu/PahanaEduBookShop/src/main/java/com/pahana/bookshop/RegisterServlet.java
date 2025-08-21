package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.Random;

@WebServlet(name = "RegisterServlet", value = "/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final String REGISTERED_CUSTOMER_FILE = "registered-customer-info.txt";
    private static final String TARGET_DATA_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String telephone = request.getParameter("telephone");
        String password = request.getParameter("password");

        System.out.println("=== REGISTRATION REQUEST RECEIVED ===");
        System.out.println("Full Name: " + fullName);
        System.out.println("Email: " + email);
        System.out.println("Address: " + address);
        System.out.println("Telephone: " + telephone);
        System.out.println("Password: " + (password != null ? "[PROVIDED]" : "[NULL]"));

        // Validate input
        if (fullName == null || email == null || address == null || telephone == null || password == null ||
                fullName.trim().isEmpty() || email.trim().isEmpty() || address.trim().isEmpty() ||
                telephone.trim().isEmpty() || password.trim().isEmpty()) {
            System.err.println("✗ Validation failed: Missing required fields");
            response.sendRedirect("register.html?error=2");
            return;
        }

        // Generate 5-digit account number
        String accountNumber = generateUniqueAccountNumber();
        System.out.println("Generated account number: " + accountNumber);

        // Prepare customer data
        String customerData = String.format("%s, %s, %s, %s, %s, %s",
                accountNumber, fullName.trim(), email.trim(), address.trim(), telephone.trim(), password.trim());

        System.out.println("Customer data to save: " + customerData);

        // Save to file with multiple attempts
        boolean saveSuccess = saveCustomerToFileWithRetry(customerData);

        if (saveSuccess) {
            System.out.println("✓ Customer registered successfully");

            // Set session attributes and redirect to success page
            HttpSession session = request.getSession();
            session.setAttribute("accountNumber", accountNumber);
            session.setAttribute("user", "customer");
            session.setAttribute("email", email.trim());
            session.setAttribute("fullName", fullName.trim());

            response.sendRedirect("register-success.html?account=" + accountNumber);
        } else {
            System.err.println("✗ Failed to save customer data after multiple attempts");
            response.sendRedirect("register.html?error=1");
        }
    }

    private boolean saveCustomerToFileWithRetry(String customerData) {
        // Try multiple approaches to save the file

        // Approach 1: Use the target data path
        if (saveCustomerToFile(customerData, TARGET_DATA_PATH)) {
            return true;
        }

        // Approach 2: Use servlet context real path
        String contextPath = getServletContext().getRealPath("/");
        if (contextPath != null) {
            String contextDataPath = contextPath + "data";
            System.out.println("Trying context data path: " + contextDataPath);
            if (saveCustomerToFile(customerData, contextDataPath)) {
                return true;
            }
        }

        // Approach 3: Use WEB-INF directory
        String webInfPath = getServletContext().getRealPath("/WEB-INF/");
        if (webInfPath != null) {
            System.out.println("Trying WEB-INF path: " + webInfPath);
            if (saveCustomerToFile(customerData, webInfPath)) {
                return true;
            }
        }

        // Approach 4: Use system temp directory
        String tempDir = System.getProperty("java.io.tmpdir");
        String tempDataPath = tempDir + File.separator + "bookshop_data";
        System.out.println("Trying temp directory: " + tempDataPath);
        if (saveCustomerToFile(customerData, tempDataPath)) {
            return true;
        }

        return false;
    }

    private boolean saveCustomerToFile(String customerData, String directoryPath) {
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
            String filePath = directoryPath + File.separator + REGISTERED_CUSTOMER_FILE;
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

                // Read back the file to verify
                System.out.println("=== VERIFYING FILE CONTENTS ===");
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    int lineCount = 0;
                    while ((line = reader.readLine()) != null) {
                        lineCount++;
                        System.out.println("Line " + lineCount + ": " + line);
                    }
                    System.out.println("Total lines in file: " + lineCount);
                }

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

    private String generateUniqueAccountNumber() {
        Random rand = new Random();
        return String.valueOf(10000 + rand.nextInt(90000));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.html");
    }
}
