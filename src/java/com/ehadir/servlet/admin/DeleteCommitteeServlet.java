package com.ehadir.servlet.admin;

import com.ehadir.util.DBConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/deleteCommitteeServlet")
public class DeleteCommitteeServlet extends HttpServlet {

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

        int userId;
        try {
            userId = Integer.parseInt(request.getParameter("userId"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/manageCommittee.jsp?error=notfound");
            return;
        }

        // Hanya akaun committee boleh dipadam
        int deleted;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM users WHERE user_id = ? AND user_role = 'committee'")) {
            ps.setInt(1, userId);
            deleted = ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {      // akaun ini dah cipta event
                response.sendRedirect(ctx + "/admin/manageCommittee.jsp?error=hasevents");
            } else {
                getServletContext().log("Delete committee database error", e);
                response.sendRedirect(ctx + "/admin/manageCommittee.jsp?error=system");
            }
            return;
        }

        if (deleted == 0) {
            response.sendRedirect(ctx + "/admin/manageCommittee.jsp?error=notfound");
        } else {
            response.sendRedirect(ctx + "/admin/manageCommittee.jsp?msg=deleted");
        }
    }
}