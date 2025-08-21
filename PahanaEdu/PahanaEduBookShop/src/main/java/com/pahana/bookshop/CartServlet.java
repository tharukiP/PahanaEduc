package com.pahana.bookshop;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.*;

@WebServlet(name = "CartServlet", value = "/CartServlet")
public class CartServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"customer".equals(session.getAttribute("user"))) {
            response.sendRedirect("login.html");
            return;
        }

        String action = request.getParameter("action");

        if ("addToCart".equals(action)) {
            String bookId = request.getParameter("bookId");
            String quantity = request.getParameter("quantity");

            // Get or create cart in session
            Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
            if (cart == null) {
                cart = new HashMap<>();
                session.setAttribute("cart", cart);
            }

            // Update cart
            int qty = Integer.parseInt(quantity);
            if (cart.containsKey(bookId)) {
                cart.put(bookId, cart.get(bookId) + qty);
            } else {
                cart.put(bookId, qty);
            }

            response.setContentType("application/json");
            response.getWriter().write("{\"status\": \"success\", \"cartSize\": " + cart.size() + "}");
        } else if ("getCart".equals(action)) {
            // Return cart contents as JSON
            Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
            if (cart == null) {
                cart = new HashMap<>();
            }

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            for (Map.Entry<String, Integer> entry : cart.entrySet()) {
                if (!first) {
                    json.append(",");
                }
                json.append("{\"bookId\":\"").append(entry.getKey()).append("\",")
                        .append("\"quantity\":").append(entry.getValue()).append("}");
                first = false;
            }
            json.append("]");

            response.setContentType("application/json");
            response.getWriter().write(json.toString());
        } else if ("updateCart".equals(action)) {
            String bookId = request.getParameter("bookId");
            String quantity = request.getParameter("quantity");

            Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
            if (cart != null) {
                int qty = Integer.parseInt(quantity);
                if (qty <= 0) {
                    cart.remove(bookId);
                } else {
                    cart.put(bookId, qty);
                }
            }

            response.setContentType("application/json");
            response.getWriter().write("{\"status\": \"success\"}");
        } else if ("clearCart".equals(action)) {
            session.removeAttribute("cart");
            response.setContentType("application/json");
            response.getWriter().write("{\"status\": \"success\"}");
        }
    }
}