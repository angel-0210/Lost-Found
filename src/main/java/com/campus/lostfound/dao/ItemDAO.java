package com.campus.lostfound.dao;

import com.campus.lostfound.config.DatabaseConnection;
import com.campus.lostfound.model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for 'items' table.
 * Handles item reporting, searching, filtering, updates, and deletion.
 */
public class ItemDAO {

    /**
     * Inserts a new lost or found item record.
     *
     * @param item the item to insert
     * @return the auto-generated item_id
     * @throws SQLException if a database error occurs
     */
    public int createItem(Item item) throws SQLException {
        String sql = "INSERT INTO items (reported_by, category_id, item_name, description, location, item_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, item.getReportedBy());
            ps.setInt(2, item.getCategoryId());
            ps.setString(3, item.getItemName());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, item.getItemDate());
            ps.setString(7, item.getStatus());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Creating item failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    item.setItemId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Creating item failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Retrieves an item by its ID, joining category and reporter details.
     */
    public Item getItemById(int itemId) throws SQLException {
        String sql = "SELECT i.item_id, i.reported_by, i.category_id, i.item_name, i.description, " +
                     "       i.location, i.item_date, i.status, i.created_at, i.updated_at, " +
                     "       c.category_name, u.full_name AS reporter_name, u.student_id AS reporter_student_id, " +
                     "       u.email AS reporter_email, u.phone AS reporter_phone " +
                     "FROM items i " +
                     "JOIN categories c ON i.category_id = c.category_id " +
                     "JOIN users u ON i.reported_by = u.user_id " +
                     "WHERE i.item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItem(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates an existing item.
     */
    public boolean updateItem(Item item) throws SQLException {
        String sql = "UPDATE items SET category_id = ?, item_name = ?, description = ?, " +
                     "location = ?, item_date = ?, status = ? WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, item.getCategoryId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getLocation());
            ps.setDate(5, item.getItemDate());
            ps.setString(6, item.getStatus());
            ps.setInt(7, item.getItemId());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates only the status of an item (e.g., student updates LOST -> FOUND).
     */
    public boolean updateStatus(int itemId, String newStatus) throws SQLException {
        String sql = "UPDATE items SET status = ? WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, itemId);

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes an item record by ID.
     */
    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM items WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Retrieves all items reported by a specific student.
     */
    public List<Item> getItemsByReporter(int userId) throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT i.item_id, i.reported_by, i.category_id, i.item_name, i.description, " +
                     "       i.location, i.item_date, i.status, i.created_at, i.updated_at, " +
                     "       c.category_name, u.full_name AS reporter_name, u.student_id AS reporter_student_id, " +
                     "       u.email AS reporter_email, u.phone AS reporter_phone " +
                     "FROM items i " +
                     "JOIN categories c ON i.category_id = c.category_id " +
                     "JOIN users u ON i.reported_by = u.user_id " +
                     "WHERE i.reported_by = ? " +
                     "ORDER BY i.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * Retrieves all items in descending order of creation.
     */
    public List<Item> getAllItems() throws SQLException {
        return searchAndFilterItems(null, null, null, null);
    }

    /**
     * Searches and filters items with dynamic WHERE conditions using PreparedStatement.
     * Prevents SQL injection and allows combined filtering.
     *
     * @param keyword text searched in item_name or description
     * @param categoryId optional category filter
     * @param location optional location filter
     * @param status optional status filter (LOST, FOUND, CLAIMED)
     * @return filtered list of items
     */
    public List<Item> searchAndFilterItems(String keyword, Integer categoryId, String location, String status) throws SQLException {
        List<Item> items = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.item_id, i.reported_by, i.category_id, i.item_name, i.description, " +
                "       i.location, i.item_date, i.status, i.created_at, i.updated_at, " +
                "       c.category_name, u.full_name AS reporter_name, u.student_id AS reporter_student_id, " +
                "       u.email AS reporter_email, u.phone AS reporter_phone " +
                "FROM items i " +
                "JOIN categories c ON i.category_id = c.category_id " +
                "JOIN users u ON i.reported_by = u.user_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ?) ");
            String term = "%" + keyword.trim().toLowerCase() + "%";
            params.add(term);
            params.add(term);
        }

        if (categoryId != null && categoryId > 0) {
            sql.append("AND i.category_id = ? ");
            params.add(categoryId);
        }

        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND LOWER(i.location) LIKE ? ");
            params.add("%" + location.trim().toLowerCase() + "%");
        }

        if (status != null && !status.trim().isEmpty() && !status.trim().toUpperCase().startsWith("ALL")) {
            sql.append("AND i.status = ? ");
            params.add(status.trim().toUpperCase());
        }

        sql.append("ORDER BY i.created_at DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * Returns statistics count for dashboard (total, lost, found, claimed).
     */
    public Map<String, Integer> getStatistics() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("TOTAL", 0);
        stats.put("LOST", 0);
        stats.put("FOUND", 0);
        stats.put("CLAIMED", 0);

        String sql = "SELECT status, COUNT(*) AS cnt FROM items GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int total = 0;
            while (rs.next()) {
                String st = rs.getString("status");
                int count = rs.getInt("cnt");
                stats.put(st.toUpperCase(), count);
                total += count;
            }
            stats.put("TOTAL", total);
        }
        return stats;
    }

    /**
     * Retrieves the most recently reported items for dashboard display.
     */
    public List<Item> getRecentItems(int limit) throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT i.item_id, i.reported_by, i.category_id, i.item_name, i.description, " +
                     "       i.location, i.item_date, i.status, i.created_at, i.updated_at, " +
                     "       c.category_name, u.full_name AS reporter_name, u.student_id AS reporter_student_id, " +
                     "       u.email AS reporter_email, u.phone AS reporter_phone " +
                     "FROM items i " +
                     "JOIN categories c ON i.category_id = c.category_id " +
                     "JOIN users u ON i.reported_by = u.user_id " +
                     "ORDER BY i.created_at DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        return items;
    }

    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getInt("item_id"));
        item.setReportedBy(rs.getInt("reported_by"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setLocation(rs.getString("location"));
        item.setItemDate(rs.getDate("item_date"));
        item.setStatus(rs.getString("status"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setUpdatedAt(rs.getTimestamp("updated_at"));

        item.setCategoryName(rs.getString("category_name"));
        item.setReporterName(rs.getString("reporter_name"));
        item.setReporterStudentId(rs.getString("reporter_student_id"));
        item.setReporterEmail(rs.getString("reporter_email"));
        item.setReporterPhone(rs.getString("reporter_phone"));
        return item;
    }
}

