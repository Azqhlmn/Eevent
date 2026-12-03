package com.ehadir.servlet.admin;

import com.ehadir.bean.User;
import com.ehadir.util.DBConnection;
import com.ehadir.util.LookupUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/adminCommitteeServlet")
public class AdminCommitteeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"admin".equals(request.getSession().getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String sql = "SELECT u.user_id, u.name, u.email, c.club_name "
                   + "FROM users u LEFT JOIN clubs c ON c.club_id = u.club_id "
                   + "WHERE u.user_role = 'committee' ORDER BY u.name";

        List<User> committeeList = new ArrayList<User>();
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setClubName(rs.getString("club_name"));
                    committeeList.add(u);
                }
            }
            request.setAttribute("clubs", LookupUtil.loadClubs(con));
        } catch (SQLException e) {
            getServletContext().log("AdminCommitteeServlet database error", e);
            response.sendRedirect(request.getContextPath() + "/admin/adminDashboard.jsp");
            return;
        }

        request.setAttribute("committeeList", committeeList);
        request.getRequestDispatcher("/admin/manageCommittee.jsp").forward(request, response);
    }
}