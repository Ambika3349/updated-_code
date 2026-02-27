package com.user;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String userId = req.getParameter("userId");
        String password = req.getParameter("password");

        // Basic validation
        if (userId == null || password == null ||
            userId.trim().isEmpty() || password.trim().isEmpty()) {

            out.println("<script>alert('User ID and Password are required');location='login.jsp';</script>");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();

            String sql = "SELECT PASSWORD, PWD_CHANGE_DATE FROM USERS_REG WHERE USER_ID=?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(userId));

            rs = ps.executeQuery();

            if (rs.next()) {

                String dbPassword = rs.getString("PASSWORD");
                Date pwdDate = rs.getDate("PWD_CHANGE_DATE");

                // Check password match
                if (dbPassword.equals(password)) {

                    // Check password expiry (30 days)
                    if (pwdDate != null) {
                        LocalDate changeDate = pwdDate.toLocalDate();
                        long days = ChronoUnit.DAYS.between(changeDate, LocalDate.now());

                        if (days > 30) {
                            out.println("<script>");
                            out.println("alert('Your password is expired. Please change');");
                            out.println("location='login.jsp#changepwd';");
                            out.println("</script>");
                            return;
                        }
                    }

                    // ===== SESSION CODE (ADD HERE) =====
                    HttpSession session = req.getSession();
                    session.setAttribute("userId", userId);
                    
                    // Login success
                    out.println("<script>");
                    out.println("alert('Login Successful');");
                    out.println("location='home.jsp';");
                    out.println("</script>");

                } else {
                    out.println("<script>alert('Invalid Password');location='login.jsp';</script>");
                }

            } else {
                out.println("<script>alert('User ID not found');location='login.jsp';</script>");
            }

        } catch (NumberFormatException e) {
            out.println("<script>alert('User ID must be a number');location='login.jsp';</script>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script>alert('Database Error');location='login.jsp';</script>");
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}