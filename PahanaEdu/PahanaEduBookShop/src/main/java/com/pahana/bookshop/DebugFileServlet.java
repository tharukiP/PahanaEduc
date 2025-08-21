package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;

@WebServlet(name = "DebugFileServlet", value = "/DebugFileServlet")
public class DebugFileServlet extends HttpServlet {
    private static final String TARGET_DATA_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><body>");
        out.println("<h2>File System Debug</h2>");

        try {
            // Test directory and file operations
            File dataDir = new File(TARGET_DATA_PATH);
            out.println("<h3>Directory Test:</h3>");
            out.println("Path: " + TARGET_DATA_PATH + "<br>");
            out.println("Exists: " + dataDir.exists() + "<br>");
            out.println("Can Write: " + dataDir.canWrite() + "<br>");
            out.println("Absolute Path: " + dataDir.getAbsolutePath() + "<br>");

            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                out.println("Created: " + created + "<br>");
            }

            // Test file creation
            String testFile = TARGET_DATA_PATH + File.separator + "test-registration.txt";
            String testData = "12345, Test User, test@example.com, Test Address, 1234567890, testpass";

            try (PrintWriter fileWriter = new PrintWriter(new FileWriter(testFile, true))) {
                fileWriter.println(testData);
                out.println("Test registration written successfully<br>");
            }

            // Check registered customer file
            String customerFile = TARGET_DATA_PATH + File.separator + "registered-customer-info.txt";
            File custFile = new File(customerFile);
            out.println("<h3>Customer File:</h3>");
            out.println("File: " + customerFile + "<br>");
            out.println("Exists: " + custFile.exists() + "<br>");
            out.println("Size: " + custFile.length() + " bytes<br>");

            if (custFile.exists()) {
                out.println("<h4>Contents:</h4>");
                try (BufferedReader reader = new BufferedReader(new FileReader(custFile))) {
                    String line;
                    int lineNum = 1;
                    while ((line = reader.readLine()) != null) {
                        out.println("Line " + lineNum + ": " + line + "<br>");
                        lineNum++;
                    }
                }
            }

        } catch (Exception e) {
            out.println("<h3>Error:</h3>");
            out.println(e.getMessage() + "<br>");
            e.printStackTrace(out);
        }

        out.println("</body></html>");
    }
}
