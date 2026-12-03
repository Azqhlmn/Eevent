package com.ehadir.servlet.admin;

import com.ehadir.util.DBConnection;
import com.ehadir.util.PasswordUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/addCommitteeServlet")
public class AddCommitteeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/manageCommittee.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        if (!"admin".equals(request.getSession().getAttribute("role"))) {
            response.sendRedirect(ctx + "/login.jsp");
            return;
        }
        request.setCharacterEncoding("UTF-8");

        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");

        if (name.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            fail(response, ctx, "empty");
            return;
        }
        if (name.length() > 100 || email.length() > 100) {
            fail(response, ctx, "toolong");
            return;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            fail(response, ctx, "email");
            return;
        }
        if (password.length() < 8) {
            fail(response, ctx, "password");
            return;
        }

        int clubId;
        try {
            clubId = Integer.parseInt(request.getParameter("clubId"));
        } catch (NumberFormatException e) {
            fail(response, ctx, "invalid");
            return;
        }

        String sql = "INSERT INTO users (club_id, name, email, password, user_role) "
                   + "VALUES (?, ?, ?, ?, 'committee')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clubId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, PasswordUtil.hash(password));
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {          // email dah wujud
                fail(response, ctx, "duplicate");
            } else if ("23503".equals(e.getSQLState())) {   // kelab tak wujud
                fail(response, ctx, "invalid");
            } else {
                getServletContext().log("Add committee database error", e);
                fail(response, ctx, "system");
            }
            return;
        }

        response.sendRedirect(ctx + "/admin/manageCommittee.jsp?msg=added");
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void fail(HttpServletResponse response, String ctx, String code) throws IOException {
        response.sendRedirect(ctx + "/admin/manageCommittee.jsp?error=" + code);
    }
}