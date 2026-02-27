package com.user;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;

@WebServlet("/ChangePasswordServlet")
public class ChangePasswordServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String userId = req.getParameter("userId");
        String oldPwd = req.getParameter("oldPassword");
        String newPwd = req.getParameter("newPassword");
        String confirmPwd = req.getParameter("confirmPassword");

        // 1. Empty validation
        if (userId == null || oldPwd == null || newPwd == null || confirmPwd == null ||
            userId.trim().isEmpty() || oldPwd.trim().isEmpty() ||
            newPwd.trim().isEmpty() || confirmPwd.trim().isEmpty()) {

            out.println("<script>alert('All fields are required');location='login.jsp#changepwd';</script>");
            return;
        }

        // 2. User ID must be numeric
        if (!userId.matches("\\d+")) {
            out.println("<script>alert('User ID must be numeric');location='login.jsp#changepwd';</script>");
            return;
        }

        // 3. New & Confirm match
        if (!newPwd.equals(confirmPwd)) {
            out.println("<script>alert('New Password and Confirm Password must be same');location='login.jsp#changepwd';</script>");
            return;
        }

        // 4. New password should not be same as old
        if (newPwd.equals(oldPwd)) {
            out.println("<script>alert('New password cannot be same as old password');location='login.jsp#changepwd';</script>");
            return;
        }

        // 5. Password rule validation
        String pattern = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*])[A-Za-z0-9!@#$%^&*]{8,12}$";

        if (!newPwd.matches(pattern)) {
            out.println("<script>alert('Password must be 8-12 characters with 1 capital letter, 1 number and 1 special character');location='login.jsp#changepwd';</script>");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DBConnection.getConnection();

            // Update password and automatically update date
            String sql = "UPDATE USERS_REG SET PASSWORD=?, PWD_CHANGE_DATE=SYSDATE WHERE USER_ID=? AND PASSWORD=?";
            ps = conn.prepareStatement(sql);

            ps.setString(1, newPwd);
            ps.setInt(2, Integer.parseInt(userId));
            ps.setString(3, oldPwd);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                res.sendRedirect("login.jsp?cp=success");
            } else {
                res.sendRedirect("login.jsp?cp=fail");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script>alert('Error: " + e.getMessage() + "');location='login.jsp';</script>");
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}