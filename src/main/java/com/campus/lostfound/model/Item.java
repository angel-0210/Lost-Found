package com.campus.lostfound.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model representing a reported Lost, Found, or Claimed item on campus.
 */
public class Item {

    private int itemId;
    private int reportedBy;
    private int categoryId;
    private String itemName;
    private String description;
    private String location;
    private Date itemDate;
    private String status; // "LOST", "FOUND", "CLAIMED"
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined helper fields for easy UI rendering
    private String categoryName;
    private String reporterName;
    private String reporterStudentId;
    private String reporterEmail;
    private String reporterPhone;

    public Item() {
    }

    public Item(int reportedBy, int categoryId, String itemName, String description,
                String location, Date itemDate, String status) {
        this.reportedBy = reportedBy;
        this.categoryId = categoryId;
        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.itemDate = itemDate;
        this.status = status;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(int reportedBy) {
        this.reportedBy = reportedBy;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Date getItemDate() {
        return itemDate;
    }

    public void setItemDate(Date itemDate) {
        this.itemDate = itemDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterStudentId() {
        return reporterStudentId;
    }

    public void setReporterStudentId(String reporterStudentId) {
        this.reporterStudentId = reporterStudentId;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getReporterPhone() {
        return reporterPhone;
    }

    public void setReporterPhone(String reporterPhone) {
        this.reporterPhone = reporterPhone;
    }

    public boolean isLost() {
        return "LOST".equalsIgnoreCase(status);
    }

    public boolean isFound() {
        return "FOUND".equalsIgnoreCase(status);
    }

    public boolean isClaimed() {
        return "CLAIMED".equalsIgnoreCase(status);
    }
}

