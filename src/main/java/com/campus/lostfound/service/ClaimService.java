package com.campus.lostfound.service;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.ValidationUtil;

import java.sql.SQLException;

/**
 * Service orchestrating the Claim Verification Workflow.
 * Enforces business rules:
 * - Claiming only FOUND items
 * - Preventing users from claiming items they reported
 * - Blocking duplicate pending claims
 * - Ensuring role-based access for claim approval/rejection
 */
public class ClaimService {

    private static ClaimService instance;
    private final ClaimDAO claimDAO;
    private final ItemDAO itemDAO;

    private ClaimService() {
        this.claimDAO = new ClaimDAO();
        this.itemDAO = new ItemDAO();
    }

    public static synchronized ClaimService getInstance() {
        if (instance == null) {
            instance = new ClaimService();
        }
        return instance;
    }

    /**
     * Submits a new verification claim for an item reported as FOUND.
     *
     * @param itemId ID of the found item
     * @param claimant the logged-in student submitting the claim
     * @param identifyingDetails private verification information
     * @return created Claim
     */
    public Claim submitClaim(int itemId, User claimant, String identifyingDetails) throws SQLException {
        if (claimant == null) {
            throw new IllegalStateException("You must be logged in to submit a claim.");
        }

        if (ValidationUtil.isNullOrEmpty(identifyingDetails) || identifyingDetails.trim().length() < 10) {
            throw new IllegalArgumentException(
                    "Please provide detailed identifying information (at least 10 characters) " +
                    "such as unique markings, serial numbers, keychains, or specific contents."
            );
        }

        Item item = itemDAO.getItemById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("The selected item no longer exists.");
        }

        if (!item.isFound()) {
            throw new IllegalArgumentException("Only items currently marked as 'FOUND' can be claimed.");
        }

        if (item.getReportedBy() == claimant.getUserId()) {
            throw new IllegalArgumentException("You cannot submit a claim for an item you reported finding.");
        }

        if (claimDAO.hasPendingClaim(itemId, claimant.getUserId())) {
            throw new IllegalArgumentException("You already have an active pending claim for this item. Please wait for administrator verification.");
        }

        Claim claim = new Claim(itemId, claimant.getUserId(), identifyingDetails.trim());
        int claimId = claimDAO.createClaim(claim);
        claim.setClaimId(claimId);
        return claim;
    }

    /**
     * Approves a verification claim (ADMIN only).
     */
    public void approveClaim(int claimId, User adminUser, String adminNote) throws SQLException {
        if (adminUser == null || !adminUser.isAdmin()) {
            throw new SecurityException("Unauthorized: Only administrators can approve verification claims.");
        }

        Claim claim = claimDAO.getClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (!claim.isPending()) {
            throw new IllegalArgumentException("Only 'PENDING' claims can be approved.");
        }

        boolean success = claimDAO.approveClaimTransaction(
                claimId,
                claim.getItemId(),
                adminUser.getUserId(),
                adminNote
        );

        if (!success) {
            throw new SQLException("Failed to approve claim. Please check if item is still available.");
        }
    }

    /**
     * Rejects a verification claim (ADMIN only).
     */
    public void rejectClaim(int claimId, User adminUser, String adminNote) throws SQLException {
        if (adminUser == null || !adminUser.isAdmin()) {
            throw new SecurityException("Unauthorized: Only administrators can reject verification claims.");
        }

        Claim claim = claimDAO.getClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (!claim.isPending()) {
            throw new IllegalArgumentException("Only 'PENDING' claims can be rejected.");
        }

        boolean success = claimDAO.rejectClaim(claimId, adminUser.getUserId(), adminNote);
        if (!success) {
            throw new SQLException("Failed to reject claim. It may have already been processed.");
        }
    }
}

