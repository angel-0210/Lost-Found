package com.campus.lostfound.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model representing a verification claim submitted by a student for a FOUND item.
 */
public class Claim {

    private int claimId;
    private int itemId;
    private int claimantId;
    private String identifyingDetails;
    private String claimStatus; // "PENDING", "APPROVED", "REJECTED"
    private Integer reviewedBy; // Nullable
    private String adminNote;
    private Timestamp createdAt;
    private Timestamp reviewedAt;

    // Joined helper fields for easy UI rendering
    private String itemName;
    private String itemLocation;
    private Date itemDate;
    private String itemCategory;
    private String itemCurrentStatus;

    private String claimantName;
    private String claimantStudentId;
    private String claimantEmail;
    private String claimantPhone;

    private String reviewerName;

    public Claim() {
    }

    public Claim(int itemId, int claimantId, String identifyingDetails) {
        this.itemId = itemId;
        this.claimantId = claimantId;
        this.identifyingDetails = identifyingDetails;
        this.claimStatus = "PENDING";
    }

    public int getClaimId() {
        return claimId;
    }

    public void setClaimId(int claimId) {
        this.claimId = claimId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(int claimantId) {
        this.claimantId = claimantId;
    }

    public String getIdentifyingDetails() {
        return identifyingDetails;
    }

    public void setIdentifyingDetails(String identifyingDetails) {
        this.identifyingDetails = identifyingDetails;
    }

    public String getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(String claimStatus) {
        this.claimStatus = claimStatus;
    }

    public Integer getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Integer reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Timestamp reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemLocation() {
        return itemLocation;
    }

    public void setItemLocation(String itemLocation) {
        this.itemLocation = itemLocation;
    }

    public Date getItemDate() {
        return itemDate;
    }

    public void setItemDate(Date itemDate) {
        this.itemDate = itemDate;
    }

    public String getItemCategory() {
        return itemCategory;
    }

    public void setItemCategory(String itemCategory) {
        this.itemCategory = itemCategory;
    }

    public String getItemCurrentStatus() {
        return itemCurrentStatus;
    }

    public void setItemCurrentStatus(String itemCurrentStatus) {
        this.itemCurrentStatus = itemCurrentStatus;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getClaimantStudentId() {
        return claimantStudentId;
    }

    public void setClaimantStudentId(String claimantStudentId) {
        this.claimantStudentId = claimantStudentId;
    }

    public String getClaimantEmail() {
        return claimantEmail;
    }

    public void setClaimantEmail(String claimantEmail) {
        this.claimantEmail = claimantEmail;
    }

    public String getClaimantPhone() {
        return claimantPhone;
    }

    public void setClaimantPhone(String claimantPhone) {
        this.claimantPhone = claimantPhone;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(claimStatus);
    }

    public boolean isApproved() {
        return "APPROVED".equalsIgnoreCase(claimStatus);
    }

    public boolean isRejected() {
        return "REJECTED".equalsIgnoreCase(claimStatus);
    }
}

