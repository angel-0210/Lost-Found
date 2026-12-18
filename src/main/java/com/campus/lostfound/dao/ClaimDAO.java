package com.campus.lostfound.dao;

import com.campus.lostfound.config.DatabaseConnection;
import com.campus.lostfound.model.Claim;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for 'claims' table.
 * Implements claim creation, student view, administrative verification,
 * and transactional approval to keep item and claim statuses atomic.
 */
public class ClaimDAO {

    /**
     * Submits a new verification claim for a FOUND item.
     *
     * @param claim the claim data
     * @return generated claim_id
     */
    public int createClaim(Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (item_id, claimant_id, identifying_details, claim_status) " +
                     "VALUES (?, ?, ?, 'PENDING')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, claim.getItemId());
            ps.setInt(2, claim.getClaimantId());
            ps.setString(3, claim.getIdentifyingDetails());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Submitting claim failed, no rows affected.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    claim.setClaimId(id);
                    return id;
                } else {
                    throw new SQLException("Submitting claim failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Retrieves a claim by its primary key ID with complete joined context.
     */
    public Claim getClaimById(int claimId) throws SQLException {
        String sql = "SELECT c.claim_id, c.item_id, c.claimant_id, c.identifying_details, c.claim_status, " +
                     "       c.reviewed_by, c.admin_note, c.created_at, c.reviewed_at, " +
                     "       i.item_name, i.location AS item_location, i.item_date, i.status AS item_status, " +
                     "       cat.category_name, " +
                     "       u.full_name AS claimant_name, u.student_id AS claimant_student_id, " +
                     "       u.email AS claimant_email, u.phone AS claimant_phone, " +
                     "       admin_u.full_name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN categories cat ON i.category_id = cat.category_id " +
                     "JOIN users u ON c.claimant_id = u.user_id " +
                     "LEFT JOIN users admin_u ON c.reviewed_by = admin_u.user_id " +
                     "WHERE c.claim_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaim(rs);
                }
            }
        }
        return null;
    }

    /**
     * Checks if a claimant already has a pending claim on a specific item.
     */
    public boolean hasPendingClaim(int itemId, int claimantId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE item_id = ? AND claimant_id = ? AND claim_status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, itemId);
            ps.setInt(2, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Retrieves all claims submitted by a specific student.
     */
    public List<Claim> getClaimsByClaimant(int claimantId) throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.claim_id, c.item_id, c.claimant_id, c.identifying_details, c.claim_status, " +
                     "       c.reviewed_by, c.admin_note, c.created_at, c.reviewed_at, " +
                     "       i.item_name, i.location AS item_location, i.item_date, i.status AS item_status, " +
                     "       cat.category_name, " +
                     "       u.full_name AS claimant_name, u.student_id AS claimant_student_id, " +
                     "       u.email AS claimant_email, u.phone AS claimant_phone, " +
                     "       admin_u.full_name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN categories cat ON i.category_id = cat.category_id " +
                     "JOIN users u ON c.claimant_id = u.user_id " +
                     "LEFT JOIN users admin_u ON c.reviewed_by = admin_u.user_id " +
                     "WHERE c.claimant_id = ? " +
                     "ORDER BY c.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToClaim(rs));
                }
            }
        }
        return list;
    }

    /**
     * Retrieves all pending claims awaiting administrator verification.
     */
    public List<Claim> getPendingClaims() throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.claim_id, c.item_id, c.claimant_id, c.identifying_details, c.claim_status, " +
                     "       c.reviewed_by, c.admin_note, c.created_at, c.reviewed_at, " +
                     "       i.item_name, i.location AS item_location, i.item_date, i.status AS item_status, " +
                     "       cat.category_name, " +
                     "       u.full_name AS claimant_name, u.student_id AS claimant_student_id, " +
                     "       u.email AS claimant_email, u.phone AS claimant_phone, " +
                     "       admin_u.full_name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN categories cat ON i.category_id = cat.category_id " +
                     "JOIN users u ON c.claimant_id = u.user_id " +
                     "LEFT JOIN users admin_u ON c.reviewed_by = admin_u.user_id " +
                     "WHERE c.claim_status = 'PENDING' " +
                     "ORDER BY c.created_at ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToClaim(rs));
            }
        }
        return list;
    }

    /**
     * Retrieves all claims in the system (for admin historical overview).
     */
    public List<Claim> getAllClaims() throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.claim_id, c.item_id, c.claimant_id, c.identifying_details, c.claim_status, " +
                     "       c.reviewed_by, c.admin_note, c.created_at, c.reviewed_at, " +
                     "       i.item_name, i.location AS item_location, i.item_date, i.status AS item_status, " +
                     "       cat.category_name, " +
                     "       u.full_name AS claimant_name, u.student_id AS claimant_student_id, " +
                     "       u.email AS claimant_email, u.phone AS claimant_phone, " +
                     "       admin_u.full_name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN categories cat ON i.category_id = cat.category_id " +
                     "JOIN users u ON c.claimant_id = u.user_id " +
                     "LEFT JOIN users admin_u ON c.reviewed_by = admin_u.user_id " +
                     "ORDER BY c.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToClaim(rs));
            }
        }
        return list;
    }

    /**
     * Returns total count of pending claims.
     */
    public int getPendingClaimsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE claim_status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Approves a claim using an atomic database transaction:
     * 1. Validates that the item is currently FOUND and not already CLAIMED.
     * 2. Sets claim status to 'APPROVED' with admin reviewer info.
     * 3. Sets item status to 'CLAIMED'.
     * 4. Automatically rejects any other pending claims for the same item.
     *
     * @param claimId ID of claim being approved
     * @param itemId ID of the associated item
     * @param adminId user_id of the reviewing administrator
     * @param adminNote optional feedback/notes from administrator
     * @return true if successful
     * @throws SQLException if a validation fails or database error occurs (rolls back)
     */
    public boolean approveClaimTransaction(int claimId, int itemId, int adminId, String adminNote) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Lock and verify item status
            String checkItemSql = "SELECT status FROM items WHERE item_id = ? FOR UPDATE";
            try (PreparedStatement checkPs = conn.prepareStatement(checkItemSql)) {
                checkPs.setInt(1, itemId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new SQLException("Associated item (ID: " + itemId + ") not found.");
                    }
                    String currentStatus = rs.getString("status");
                    if ("CLAIMED".equalsIgnoreCase(currentStatus)) {
                        conn.rollback();
                        throw new SQLException("This item has already been claimed and closed.");
                    }
                }
            }

            // 2. Update approved claim
            String approveSql = "UPDATE claims SET claim_status = 'APPROVED', reviewed_by = ?, " +
                                "admin_note = ?, reviewed_at = CURRENT_TIMESTAMP WHERE claim_id = ?";
            try (PreparedStatement approvePs = conn.prepareStatement(approveSql)) {
                approvePs.setInt(1, adminId);
                approvePs.setString(2, adminNote != null ? adminNote.trim() : "Claim approved by campus administrator.");
                approvePs.setInt(3, claimId);
                int updated = approvePs.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    throw new SQLException("Claim (ID: " + claimId + ") could not be updated.");
                }
            }

            // 3. Update item status to CLAIMED
            String updateItemSql = "UPDATE items SET status = 'CLAIMED' WHERE item_id = ?";
            try (PreparedStatement itemPs = conn.prepareStatement(updateItemSql)) {
                itemPs.setInt(1, itemId);
                itemPs.executeUpdate();
            }

            // 4. Reject other competing pending claims on this item
            String rejectOtherSql = "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, " +
                                    "admin_note = 'Item claimed by another verified claimant.', reviewed_at = CURRENT_TIMESTAMP " +
                                    "WHERE item_id = ? AND claim_id != ? AND claim_status = 'PENDING'";
            try (PreparedStatement rejectPs = conn.prepareStatement(rejectOtherSql)) {
                rejectPs.setInt(1, adminId);
                rejectPs.setInt(2, itemId);
                rejectPs.setInt(3, claimId);
                rejectPs.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    // Suppress or log
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Rejects a claim. The item remains available in FOUND status for other claimants.
     */
    public boolean rejectClaim(int claimId, int adminId, String adminNote) throws SQLException {
        String sql = "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, " +
                     "admin_note = ?, reviewed_at = CURRENT_TIMESTAMP WHERE claim_id = ? AND claim_status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, adminId);
            ps.setString(2, adminNote != null ? adminNote.trim() : "Claim rejected after verification.");
            ps.setInt(3, claimId);

            return ps.executeUpdate() > 0;
        }
    }

    private Claim mapResultSetToClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setClaimId(rs.getInt("claim_id"));
        claim.setItemId(rs.getInt("item_id"));
        claim.setClaimantId(rs.getInt("claimant_id"));
        claim.setIdentifyingDetails(rs.getString("identifying_details"));
        claim.setClaimStatus(rs.getString("claim_status"));

        int reviewerId = rs.getInt("reviewed_by");
        if (!rs.wasNull()) {
            claim.setReviewedBy(reviewerId);
        }

        claim.setAdminNote(rs.getString("admin_note"));
        claim.setCreatedAt(rs.getTimestamp("created_at"));
        claim.setReviewedAt(rs.getTimestamp("reviewed_at"));

        claim.setItemName(rs.getString("item_name"));
        claim.setItemLocation(rs.getString("item_location"));
        claim.setItemDate(rs.getDate("item_date"));
        claim.setItemCategory(rs.getString("category_name"));
        claim.setItemCurrentStatus(rs.getString("item_status"));

        claim.setClaimantName(rs.getString("claimant_name"));
        claim.setClaimantStudentId(rs.getString("claimant_student_id"));
        claim.setClaimantEmail(rs.getString("claimant_email"));
        claim.setClaimantPhone(rs.getString("claimant_phone"));

        claim.setReviewerName(rs.getString("reviewer_name"));
        return claim;
    }
}

