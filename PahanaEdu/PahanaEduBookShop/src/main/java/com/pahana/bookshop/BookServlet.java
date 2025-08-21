package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.ArrayList;

@WebServlet(name = "BookServlet", value = "/BookServlet")
public class BookServlet extends HttpServlet {
    private static final String BOOKS_FILE_PATH = "C:\\Users\\janid\\OneDrive\\Desktop\\PahanaEdu\\PahanaEduBookShop\\target\\PahanaEduBookShop-1.0-SNAPSHOT\\data\\Books-Info.txt";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        System.out.println("BookServlet: Request received");

        java.util.List<Book> books = loadBooksFromFile();

        String jsonBooks = convertBooksToJson(books);
        System.out.println("BookServlet: Final JSON response: " + jsonBooks);

        PrintWriter out = response.getWriter();
        out.print(jsonBooks);
        out.flush();
    }

    private java.util.List<Book> loadBooksFromFile() {
        java.util.List<Book> books = new ArrayList<>();

        System.out.println("=== Attempting to load books from: " + BOOKS_FILE_PATH + " ===");

        File file = new File(BOOKS_FILE_PATH);

        if (!file.exists()) {
            System.err.println("✗ ERROR: Books file does not exist at: " + BOOKS_FILE_PATH);
            return books;
        }

        if (!file.canRead()) {
            System.err.println("✗ ERROR: Cannot read books file at: " + BOOKS_FILE_PATH);
            return books;
        }

        System.out.println("✓ File exists and is readable, size: " + file.length() + " bytes");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            int bookId = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String originalLine = line;
                line = line.trim();

                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                    System.out.println("Skipping line " + lineNumber + " (empty or comment)");
                    continue;
                }

                System.out.println("Processing line " + lineNumber + ": '" + originalLine + "'");

                // Split by comma - expecting 6 fields: ID, Title, Author, Field4, Field5, Price
                String[] parts = line.split(",");
                System.out.println("Split into " + parts.length + " parts: " + java.util.Arrays.toString(parts));

                if (parts.length >= 6) {
                    try {
                        // Your format: 01, Nike and the SEA, Matrin Luther, 01, 2000, 2450
                        // Fields:      ID, Title,            Author,       ?,   ?,    Price

                        String bookIdFromFile = parts[0].trim();
                        String title = parts[1].trim();
                        String author = parts[2].trim();
                        // Skip parts[3] and parts[4] as they seem to be other data
                        String priceStr = parts[5].trim(); // Last field is the price

                        System.out.println("Extracted data:");
                        System.out.println("  File ID: '" + bookIdFromFile + "'");
                        System.out.println("  Title: '" + title + "'");
                        System.out.println("  Author: '" + author + "'");
                        System.out.println("  Price (raw): '" + priceStr + "'");

                        // Validate title
                        if (title.isEmpty()) {
                            System.err.println("✗ Warning: Empty title on line " + lineNumber);
                            title = "Unknown Title";
                        }

                        // Validate author
                        if (author.isEmpty()) {
                            System.err.println("✗ Warning: Empty author on line " + lineNumber);
                            author = "Unknown Author";
                        }

                        // Process price
                        String cleanPrice = "0.00";
                        if (!priceStr.isEmpty()) {
                            // Remove any non-numeric characters except decimal point
                            String numericPrice = priceStr.replaceAll("[^0-9.]", "");
                            System.out.println("Cleaned price string: '" + numericPrice + "'");

                            if (!numericPrice.isEmpty()) {
                                try {
                                    double priceValue = Double.parseDouble(numericPrice);
                                    if (priceValue >= 0) {
                                        cleanPrice = String.format("%.2f", priceValue);
                                        System.out.println("✓ Valid price: $" + cleanPrice);
                                    } else {
                                        System.err.println("✗ Negative price on line " + lineNumber + ", using 0.00");
                                    }
                                } catch (NumberFormatException e) {
                                    System.err.println("✗ Invalid price format '" + numericPrice + "' on line " + lineNumber + ", using 0.00");
                                }
                            } else {
                                System.err.println("✗ Empty price after cleaning on line " + lineNumber + ", using 0.00");
                            }
                        } else {
                            System.err.println("✗ Empty price string on line " + lineNumber + ", using 0.00");
                        }

                        Book book = new Book();
                        book.setId(String.valueOf(bookId++)); // Use sequential ID for internal use
                        book.setTitle(title);
                        book.setAuthor(author);
                        book.setPrice(cleanPrice);
                        book.setFileId(bookIdFromFile); // Store original ID from file if needed

                        books.add(book);
                        System.out.println("✓ Successfully created book:");
                        System.out.println("   Internal ID: " + book.getId());
                        System.out.println("   File ID: " + book.getFileId());
                        System.out.println("   Title: '" + book.getTitle() + "'");
                        System.out.println("   Author: '" + book.getAuthor() + "'");
                        System.out.println("   Price: $" + book.getPrice());
                        System.out.println("---");

                    } catch (Exception e) {
                        System.err.println("✗ Unexpected error processing line " + lineNumber + ": " + e.getMessage());
                        e.printStackTrace();
                    }
                } else {
                    System.err.println("✗ Invalid format on line " + lineNumber + " (expected 6 parts separated by commas, got " + parts.length + ")");
                    System.err.println("   Expected format: ID, Title, Author, Field4, Field5, Price");
                    System.err.println("   Line content: '" + line + "'");
                    System.err.println("   Parts found: " + java.util.Arrays.toString(parts));
                }
            }

            System.out.println("=== Finished reading file. Total books loaded: " + books.size() + " ===");

        } catch (IOException e) {
            System.err.println("✗ ERROR reading books file: " + e.getMessage());
            e.printStackTrace();
        }

        return books;
    }

    private String convertBooksToJson(java.util.List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books to convert to JSON");
            return "[]";
        }

        StringBuilder json = new StringBuilder();
        json.append("[");

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println("Converting book " + i + " to JSON: " + book.getTitle() + " - $" + book.getPrice());

            json.append("{");
            json.append("\"id\":\"").append(escapeJson(book.getId())).append("\",");
            json.append("\"title\":\"").append(escapeJson(book.getTitle())).append("\",");
            json.append("\"author\":\"").append(escapeJson(book.getAuthor())).append("\",");
            json.append("\"price\":\"").append(escapeJson(book.getPrice())).append("\",");
            json.append("\"fileId\":\"").append(escapeJson(book.getFileId())).append("\"");
            json.append("}");

            if (i < books.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        System.out.println("Final JSON length: " + json.length() + " characters");
        return json.toString();
    }

    private String escapeJson(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\"", "\\\"")
                .replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static class Book {
        private String id;
        private String title;
        private String author;
        private String price;
        private String fileId; // Original ID from file

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getPrice() { return price; }
        public void setPrice(String price) { this.price = price; }
        public String getFileId() { return fileId; }
        public void setFileId(String fileId) { this.fileId = fileId; }
    }
}
