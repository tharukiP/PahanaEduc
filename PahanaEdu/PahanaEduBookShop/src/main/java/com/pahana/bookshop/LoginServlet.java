package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;

@WebServlet(name = "LoginServlet", value = "/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final String CUSTOMER_FILE = "customer-info.txt";
    private static final String REGISTERED_CUSTOMER_FILE = "registered-customer-info.txt";
    private static final String TARGET_DATA_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType"); // "admin" or "customer"

        System.out.println("=== Login Request Received ===");
        System.out.println("Email: " + email);
        System.out.println("User Type: " + userType);

        // Validate input
        if (email == null || password == null || email.trim().isEmpty() || password.trim().isEmpty()) {
            System.err.println("✗ Login failed: Missing email or password");
            response.sendRedirect("login.html?error=1");
            return;
        }

        if (userType == null || userType.trim().isEmpty()) {
            userType = "customer"; // Default to customer
        }

        // Handle customer login
        if ("customer".equals(userType)) {
            CustomerLoginResult result = authenticateCustomer(email.trim(), password.trim());

            if (result.isAuthenticated) {
                System.out.println("✓ Customer login successful for: " + email);

                // Set session attributes
                HttpSession session = request.getSession();
                session.setAttribute("user", "customer");
                session.setAttribute("email", email.trim());
                session.setAttribute("accountNumber", result.accountNumber);
                session.setAttribute("fullName", result.fullName);

                // Redirect to customer panel HTML page
                response.sendRedirect("customer-panel.html");
            } else {
                System.err.println("✗ Customer login failed for: " + email);
                response.sendRedirect("login.html?error=2");
            }
        }
        // Handle admin login
        else if ("admin".equals(userType)) {
            // For now, simple admin check
            if ("admin@bookshop.com".equals(email) && "admin123".equals(password)) {
                System.out.println("✓ Admin login successful");

                HttpSession session = request.getSession();
                session.setAttribute("user", "admin");
                session.setAttribute("email", email);

                // Redirect to admin panel HTML page
                response.sendRedirect("admin-panel.html");
            } else {
                System.err.println("✗ Admin login failed for: " + email);
                response.sendRedirect("login.html?error=2");
            }
        } else {
            System.err.println("✗ Invalid user type: " + userType);
            response.sendRedirect("login.html?error=3");
        }
    }

    private CustomerLoginResult authenticateCustomer(String email, String password) {
        CustomerLoginResult result = new CustomerLoginResult();

        // First check registered-customer-info.txt
        result = checkCustomerFile(REGISTERED_CUSTOMER_FILE, email, password);
        if (result.isAuthenticated) {
            System.out.println("✓ Customer found in registered-customer-info.txt");
            return result;
        }

        // Then check customer-info.txt (if you have existing customers there)
        result = checkCustomerFile(CUSTOMER_FILE, email, password);
        if (result.isAuthenticated) {
            System.out.println("✓ Customer found in customer-info.txt");
            return result;
        }

        System.out.println("✗ Customer not found in any file");
        return result;
    }

    private CustomerLoginResult checkCustomerFile(String filename, String email, String password) {
        CustomerLoginResult result = new CustomerLoginResult();
        String filePath = getTargetDataFilePath(filename);
        File file = new File(filePath);

        System.out.println("Checking file: " + filePath);

        if (!file.exists()) {
            System.out.println("File does not exist: " + filePath);
            return result;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                System.out.println("Checking line " + lineNumber + ": " + line);

                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    // Format: accountNumber, fullName, email, address, telephone, password
                    String fileAccountNumber = parts[0].trim();
                    String fileFullName = parts[1].trim();
                    String fileEmail = parts[2].trim();
                    String fileAddress = parts[3].trim();
                    String fileTelephone = parts[4].trim();
                    String filePassword = parts[5].trim();

                    System.out.println("Comparing emails: '" + fileEmail + "' vs '" + email + "'");
                    System.out.println("Comparing passwords: '" + filePassword + "' vs '" + password + "'");

                    if (fileEmail.equalsIgnoreCase(email) && filePassword.equals(password)) {
                        System.out.println("✓ Authentication successful!");
                        result.isAuthenticated = true;
                        result.accountNumber = fileAccountNumber;
                        result.fullName = fileFullName;
                        result.email = fileEmail;
                        result.address = fileAddress;
                        result.telephone = fileTelephone;
                        return result;
                    }
                } else {
                    System.out.println("Invalid line format (expected 6 parts, got " + parts.length + "): " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading customer file " + filename + ": " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    private String getTargetDataFilePath(String filename) {
        return TARGET_DATA_PATH + File.separator + filename;
    }

    // Helper class to store customer login result
    private static class CustomerLoginResult {
        boolean isAuthenticated = false;
        String accountNumber = "";
        String fullName = "";
        String email = "";
        String address = "";
        String telephone = "";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Redirect GET requests to login page
        response.sendRedirect("login.html");
    }
}
