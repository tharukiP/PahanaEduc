package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.*;

@WebServlet(name = "CheckoutServlet", value = "/CheckoutServlet")
public class CheckoutServlet extends HttpServlet {
    private static final String BILLINGS_FILE = "Billings-info.txt";
    private static final String BILLINGS_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data\\Billings-info.txt";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Read JSON data from request
        StringBuilder jsonBuffer = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                jsonBuffer.append(line);
            }
        }

        // Parse JSON manually
        String jsonData = jsonBuffer.toString();
        Map<String, String> orderData = parseJsonToMap(jsonData);

        // Generate 3-digit order number
        String orderNumber = generateOrderNumber();

        // Save billing information
        boolean success = saveBillingInfo(orderNumber, orderData);

        // Prepare response
        String responseJson = String.format("{\"success\": %s, \"orderNumber\": \"%s\"%s}",
                success, orderNumber,
                success ? "" : ", \"message\": \"Failed to save billing information\"");

        PrintWriter out = response.getWriter();
        out.print(responseJson);
        out.flush();
    }

    private Map<String, String> parseJsonToMap(String json) {
        Map<String, String> map = new HashMap<>();

        // Remove outer braces
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        // Split by commas (simple parsing - works for basic JSON)
        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replaceAll("\"", "");
                String value = keyValue[1].trim().replaceAll("\"", "");
                map.put(key, value);
            }
        }

        return map;
    }

    private String generateOrderNumber() {
        Random random = new Random();
        return String.format("%03d", random.nextInt(1000));
    }

    private boolean saveBillingInfo(String orderNumber, Map<String, String> orderData) {
        try {
            // Ensure directory exists
            File file = new File(BILLINGS_PATH);
            file.getParentFile().mkdirs();

            try (PrintWriter writer = new PrintWriter(new FileWriter(BILLINGS_PATH, true))) {
                String billingLine = String.format("%s,%s,%s,%s,%s,%s,%s",
                        orderNumber,
                        orderData.get("accountNumber"),
                        orderData.get("fullName"),
                        orderData.get("address"),
                        orderData.get("telephone"),
                        orderData.get("billingMethod"),
                        orderData.get("orderSummary")
                );
                writer.println(billingLine);
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
