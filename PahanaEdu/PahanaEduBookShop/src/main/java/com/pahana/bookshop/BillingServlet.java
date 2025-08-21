package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

@WebServlet(name = "BillingServlet", value = "/BillingServlet")
public class BillingServlet extends HttpServlet {
    private static final String BILLINGS_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data\\Billings-info.txt";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("print".equals(action)) {
            handlePrintBill(request, response);
        } else {
            handleGetBillings(request, response);
        }
    }

    private void handleGetBillings(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Check if user is logged in as customer
        HttpSession session = request.getSession(false);
        if (session == null || !"customer".equals(session.getAttribute("user"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String accountNumber = (String) session.getAttribute("accountNumber");
        java.util.List<Billing> billings = loadBillings(accountNumber);

        String jsonBillings = convertBillingsToJson(billings);

        PrintWriter out = response.getWriter();
        out.print(jsonBillings);
        out.flush();
    }

    private String convertBillingsToJson(java.util.List<Billing> billings) {
        StringBuilder json = new StringBuilder();
        json.append("[");

        for (int i = 0; i < billings.size(); i++) {
            Billing billing = billings.get(i);
            json.append("{");
            json.append("\"orderNumber\":\"").append(billing.getOrderNumber()).append("\",");
            json.append("\"accountNumber\":\"").append(billing.getAccountNumber()).append("\",");
            json.append("\"fullName\":\"").append(escapeJson(billing.getFullName())).append("\",");
            json.append("\"address\":\"").append(escapeJson(billing.getAddress())).append("\",");
            json.append("\"telephone\":\"").append(billing.getTelephone()).append("\",");
            json.append("\"billingMethod\":\"").append(escapeJson(billing.getBillingMethod())).append("\",");
            json.append("\"orderSummary\":\"").append(escapeJson(billing.getOrderSummary())).append("\"");
            json.append("}");

            if (i < billings.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");
        return json.toString();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }

    private void handlePrintBill(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String orderNumber = request.getParameter("orderNumber");

        // Check if user is logged in as customer
        HttpSession session = request.getSession(false);
        if (session == null || !"customer".equals(session.getAttribute("user"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String accountNumber = (String) session.getAttribute("accountNumber");
        Billing billing = findBilling(orderNumber, accountNumber);

        if (billing == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Generate bill image
        BufferedImage billImage = generateBillImage(billing);

        response.setContentType("image/png");
        response.setHeader("Content-Disposition", "attachment; filename=bill_" + orderNumber + ".png");

        ImageIO.write(billImage, "PNG", response.getOutputStream());
    }

    private java.util.List<Billing> loadBillings(String accountNumber) {
        java.util.List<Billing> billings = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(BILLINGS_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 7);
                if (parts.length >= 7 && parts[1].trim().equals(accountNumber)) {
                    Billing billing = new Billing();
                    billing.setOrderNumber(parts[0].trim());
                    billing.setAccountNumber(parts[1].trim());
                    billing.setFullName(parts[2].trim());
                    billing.setAddress(parts[3].trim());
                    billing.setTelephone(parts[4].trim());
                    billing.setBillingMethod(parts[5].trim());
                    billing.setOrderSummary(parts[6].trim());
                    billings.add(billing);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return billings;
    }

    private Billing findBilling(String orderNumber, String accountNumber) {
        try (BufferedReader reader = new BufferedReader(new FileReader(BILLINGS_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 7);
                if (parts.length >= 7 && parts[0].trim().equals(orderNumber) &&
                        parts[1].trim().equals(accountNumber)) {
                    Billing billing = new Billing();
                    billing.setOrderNumber(parts[0].trim());
                    billing.setAccountNumber(parts[1].trim());
                    billing.setFullName(parts[2].trim());
                    billing.setAddress(parts[3].trim());
                    billing.setTelephone(parts[4].trim());
                    billing.setBillingMethod(parts[5].trim());
                    billing.setOrderSummary(parts[6].trim());
                    return billing;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    private BufferedImage generateBillImage(Billing billing) {
        int width = 600;
        int height = 800;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Set background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // Set rendering hints for better quality
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Header
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("PAHANA BOOKSHOP", 150, 50);
        g2d.drawString("BILL RECEIPT", 200, 80);

        // Order details
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Order Number: " + billing.getOrderNumber(), 50, 130);

        // Customer details
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        int y = 170;
        g2d.drawString("Account Number: " + billing.getAccountNumber(), 50, y);
        y += 25;
        g2d.drawString("Full Name: " + billing.getFullName(), 50, y);
        y += 25;
        g2d.drawString("Address: " + billing.getAddress(), 50, y);
        y += 25;
        g2d.drawString("Telephone: " + billing.getTelephone(), 50, y);
        y += 25;
        g2d.drawString("Billing Method: " + billing.getBillingMethod(), 50, y);
        y += 40;

        // Order summary
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("ORDER SUMMARY:", 50, y);
        y += 25;

        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        String[] summaryParts = billing.getOrderSummary().split(";");
        for (String part : summaryParts) {
            if (!part.trim().isEmpty()) {
                g2d.drawString(part.trim(), 50, y);
                y += 20;
            }
        }

        // Footer
        y += 50;
        g2d.setFont(new Font("Arial", Font.ITALIC, 12));
        g2d.drawString("Thank you for shopping with Pahana BookShop!", 150, y);
        g2d.drawString("Generated on: " + new Date().toString(), 150, y + 20);

        g2d.dispose();
        return image;
    }

    // Billing class
    public static class Billing {
        private String orderNumber;
        private String accountNumber;
        private String fullName;
        private String address;
        private String telephone;
        private String billingMethod;
        private String orderSummary;

        // Getters and setters
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getTelephone() { return telephone; }
        public void setTelephone(String telephone) { this.telephone = telephone; }
        public String getBillingMethod() { return billingMethod; }
        public void setBillingMethod(String billingMethod) { this.billingMethod = billingMethod; }
        public String getOrderSummary() { return orderSummary; }
        public void setOrderSummary(String orderSummary) { this.orderSummary = orderSummary; }
    }
}
