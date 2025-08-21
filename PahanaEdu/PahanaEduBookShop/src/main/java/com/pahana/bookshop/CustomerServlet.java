package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.*;

@WebServlet(name = "CustomerServlet", value = "/CustomerServlet")
public class CustomerServlet extends HttpServlet {
    private static final String CUSTOMER_FILE = "customer-info.txt";
    private static final String REGISTERED_CUSTOMER_FILE = "registered-customer-info.txt";
    private static final String TARGET_DATA_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("getInfo".equals(action)) {
            handleGetCustomerInfo(request, response);
        } else {
            handleCustomerPanel(request, response);
        }
    }

    private void handleGetCustomerInfo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        HttpSession session = request.getSession(false);
        String accountNumber = null;

        if (session != null && "customer".equals(session.getAttribute("user"))) {
            accountNumber = (String) session.getAttribute("accountNumber");
        }

        // For testing, provide sample data if no session
        if (accountNumber == null) {
            accountNumber = "12345"; // Sample account number for testing
        }

        String[] customerData = findCustomerData(accountNumber);

        StringBuilder customerInfo = new StringBuilder();
        customerInfo.append("{");

        if (customerData != null && customerData.length >= 5) {
            customerInfo.append("\"accountNumber\":\"").append(escapeJson(customerData[0].trim())).append("\",");
            customerInfo.append("\"fullName\":\"").append(escapeJson(customerData[1].trim())).append("\",");
            customerInfo.append("\"email\":\"").append(escapeJson(customerData[2].trim())).append("\",");
            customerInfo.append("\"address\":\"").append(escapeJson(customerData[3].trim())).append("\",");
            customerInfo.append("\"telephone\":\"").append(escapeJson(customerData[4].trim())).append("\"");
        } else {
            // Provide sample customer data for testing
            customerInfo.append("\"accountNumber\":\"").append(accountNumber).append("\",");
            customerInfo.append("\"fullName\":\"John Doe\",");
            customerInfo.append("\"email\":\"john.doe@example.com\",");
            customerInfo.append("\"address\":\"123 Main Street, City, State\",");
            customerInfo.append("\"telephone\":\"1234567890\"");
        }

        customerInfo.append("}");

        System.out.println("Sending customer info: " + customerInfo.toString());

        PrintWriter out = response.getWriter();
        out.print(customerInfo.toString());
        out.flush();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"")
                .replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private void handleCustomerPanel(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // For testing, allow access without authentication
        response.sendRedirect("customer-panel.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"customer".equals(session.getAttribute("user"))) {
            response.sendRedirect("login.html");
            return;
        }

        String accountNumber = (String) session.getAttribute("accountNumber");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String telephone = request.getParameter("telephone");
        String password = request.getParameter("password");

        updateCustomer(accountNumber, fullName, email, address, telephone, password);
        response.sendRedirect("CustomerServlet");
    }

    private String[] findCustomerData(String accountNumber) {
        String[] customerData = findCustomerInFile(REGISTERED_CUSTOMER_FILE, accountNumber);

        if (customerData == null) {
            customerData = findCustomerInFile(CUSTOMER_FILE, accountNumber);
        }

        return customerData;
    }

    private String[] findCustomerInFile(String filename, String accountNumber) {
        String filePath = getTargetDataFilePath(filename);

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].trim().equals(accountNumber)) {
                    return parts;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading customer file " + filename + ": " + e.getMessage());
        }
        return null;
    }

    private void updateCustomer(String accountNumber, String fullName, String email, String address,
                                String telephone, String password) {

        if (updateCustomerInFile(REGISTERED_CUSTOMER_FILE, accountNumber, fullName, email, address, telephone, password)) {
            return;
        }

        updateCustomerInFile(CUSTOMER_FILE, accountNumber, fullName, email, address, telephone, password);
    }

    private boolean updateCustomerInFile(String filename, String accountNumber, String fullName,
                                         String email, String address, String telephone, String password) {
        java.util.List<String> customers = new ArrayList<>();
        boolean found = false;
        String filePath = getTargetDataFilePath(filename);

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].trim().equals(accountNumber)) {
                    String updatedLine = String.format("%s, %s, %s, %s, %s, %s",
                            accountNumber, fullName, email, address, telephone,
                            (password != null && !password.isEmpty()) ? password : parts[5].trim());
                    customers.add(updatedLine);
                    found = true;
                } else {
                    customers.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (found) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                for (String customer : customers) {
                    writer.println(customer);
                }
                return true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    private String getTargetDataFilePath(String filename) {
        return TARGET_DATA_PATH + File.separator + filename;
    }
}
