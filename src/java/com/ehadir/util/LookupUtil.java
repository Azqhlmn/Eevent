package com.ehadir.util;

import com.ehadir.bean.Category;
import com.ehadir.bean.Club;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LookupUtil {

    public static List<Category> loadCategories(Connection con) throws SQLException {
        List<Category> list = new ArrayList<Category>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT category_id, category_name FROM categories ORDER BY category_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setCategoryId(rs.getInt("category_id"));
                c.setCategoryName(rs.getString("category_name"));
                list.add(c);
            }
        }
        return list;
    }

    public static List<Club> loadClubs(Connection con) throws SQLException {
        List<Club> list = new ArrayList<Club>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT club_id, club_name FROM clubs ORDER BY club_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Club c = new Club();
                c.setClubId(rs.getInt("club_id"));
                c.setClubName(rs.getString("club_name"));
                list.add(c);
            }
        }
        return list;
    }
}