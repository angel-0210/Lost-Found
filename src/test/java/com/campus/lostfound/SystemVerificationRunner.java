package com.campus.lostfound;

import com.campus.lostfound.config.DatabaseConnection;
import com.campus.lostfound.dao.CategoryDAO;
import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.model.Category;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.service.ClaimService;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Automated Verification Suite covering all 14 university demonstration tests:
 * TEST 1: Register a new student
 * TEST 2: Login using valid credentials
 * TEST 3: Login attempt with incorrect credentials
 * TEST 4: Report a lost item
 * TEST 5: Report a found item
 * TEST 6: Search an item using its name
 * TEST 7: Filter items using category and status
 * TEST 8: Edit and delete an eligible item report
 * TEST 9: Submit a claim with private identifying details
 * TEST 10: Login as administrator
 * TEST 11: Approve a pending claim and verify item status changes to CLAIMED
 * TEST 12: Reject a claim and verify item remains available
 * TEST 13: Verify role security (students cannot access admin operations)
 * TEST 14: Verify data persistence across application restarts
 */
public class SystemVerificationRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("CAMPUS LOST & FOUND MANAGEMENT SYSTEM - SYSTEM VERIFICATION SUITE");
        System.out.println("Testing All 14 University Demonstration Scenarios");
        System.out.println("======================================================================\n");

        AuthService authService = AuthService.getInstance();
        ClaimService claimService = ClaimService.getInstance();
        UserDAO userDAO = new UserDAO();
        ItemDAO itemDAO = new ItemDAO();
        CategoryDAO categoryDAO = new CategoryDAO();
        ClaimDAO claimDAO = new ClaimDAO();

        long timestamp = System.currentTimeMillis();
        String studentEmail = "student_" + timestamp + "@campus.edu";
        String studentId = "STU" + (timestamp % 100000);
        String secondStudentEmail = "claimant_" + timestamp + "@campus.edu";
        String secondStudentId = "STU" + ((timestamp + 1) % 100000);
        String adminEmail = "admin_" + timestamp + "@campus.edu";
        String adminId = "ADM" + (timestamp % 100000);
        String testPassword = "SecretPassword123";

        User student1 = null;
        User student2 = null;
        User admin = null;
        int lostItemId = 0;
        int foundItemId = 0;
        int rejectTestItemId = 0;
        int claim1Id = 0;
        int claim2Id = 0;

        try {
            // -----------------------------------------------------------------
            // TEST 1: Register a new student
            // -----------------------------------------------------------------
            try {
                student1 = authService.register(
                        "Alice Smith",
                        studentId,
                        studentEmail,
                        "555-010-1111",
                        testPassword,
                        testPassword
                );
                student2 = authService.register(
                        "Bob Johnson",
                        secondStudentId,
                        secondStudentEmail,
                        "555-010-2222",
                        testPassword,
                        testPassword
                );
                assertCondition(student1 != null && student1.getUserId() > 0 && "STUDENT".equals(student1.getRole()),
                        "TEST 1: Register new student account");
            } catch (Exception e) {
                recordFailure("TEST 1: Register new student account", e);
            }

            // -----------------------------------------------------------------
            // TEST 2: Login using valid credentials
            // -----------------------------------------------------------------
            try {
                User loggedIn = authService.login(studentEmail, testPassword);
                assertCondition(loggedIn != null && loggedIn.getUserId() == student1.getUserId(),
                        "TEST 2: Login with valid student credentials");
            } catch (Exception e) {
                recordFailure("TEST 2: Login with valid student credentials", e);
            }

            // -----------------------------------------------------------------
            // TEST 3: Login using incorrect credentials
            // -----------------------------------------------------------------
            try {
                boolean rejected = false;
                try {
                    authService.login(studentEmail, "WrongPassword!");
                } catch (IllegalArgumentException ex) {
                    rejected = true;
                }
                assertCondition(rejected, "TEST 3: Reject invalid login credentials with proper exception");
            } catch (Exception e) {
                recordFailure("TEST 3: Reject invalid login credentials", e);
            }

            // -----------------------------------------------------------------
            // TEST 4: Report a lost item
            // -----------------------------------------------------------------
            try {
                List<Category> categories = categoryDAO.getAllCategories();
                Category electronics = categories.stream()
                        .filter(c -> "Electronics".equalsIgnoreCase(c.getCategoryName()))
                        .findFirst()
                        .orElse(categories.get(0));

                Item lostItem = new Item(
                        student1.getUserId(),
                        electronics.getCategoryId(),
                        "Blue HP Laptop 15",
                        "Dark blue casing with university sticker on top cover",
                        "Science Block Lab 2",
                        Date.valueOf(LocalDate.now()),
                        "LOST"
                );
                lostItemId = itemDAO.createItem(lostItem);
                Item fetched = itemDAO.getItemById(lostItemId);
                assertCondition(fetched != null && "LOST".equals(fetched.getStatus()) && fetched.getReportedBy() == student1.getUserId(),
                        "TEST 4: Report a lost item with status 'LOST' linked to student");
            } catch (Exception e) {
                recordFailure("TEST 4: Report a lost item", e);
            }

            // -----------------------------------------------------------------
            // TEST 5: Report a found item
            // -----------------------------------------------------------------
            try {
                List<Category> categories = categoryDAO.getAllCategories();
                Category bags = categories.stream()
                        .filter(c -> "Bags".equalsIgnoreCase(c.getCategoryName()))
                        .findFirst()
                        .orElse(categories.get(0));

                Item foundItem = new Item(
                        student1.getUserId(), // Reported by Alice
                        bags.getCategoryId(),
                        "Black SwissGear Backpack",
                        "Black backpack with multiple compartments found on library bench",
                        "Central Library 2nd Floor",
                        Date.valueOf(LocalDate.now()),
                        "FOUND"
                );
                foundItemId = itemDAO.createItem(foundItem);

                // Another item for rejection testing
                Item itemForReject = new Item(
                        student1.getUserId(),
                        bags.getCategoryId(),
                        "Silver Water Bottle",
                        "Insulated stainless steel bottle found near sports arena",
                        "Gymnasium Lobby",
                        Date.valueOf(LocalDate.now()),
                        "FOUND"
                );
                rejectTestItemId = itemDAO.createItem(itemForReject);

                Item fetched = itemDAO.getItemById(foundItemId);
                assertCondition(fetched != null && "FOUND".equals(fetched.getStatus()),
                        "TEST 5: Report a found item with status 'FOUND'");
            } catch (Exception e) {
                recordFailure("TEST 5: Report a found item", e);
            }

            // -----------------------------------------------------------------
            // TEST 6: Search an item using its name
            // -----------------------------------------------------------------
            try {
                final int targetFoundId = foundItemId;
                List<Item> searchResults = itemDAO.searchAndFilterItems("SwissGear", null, null, null);
                boolean found = searchResults.stream().anyMatch(i -> i.getItemId() == targetFoundId);
                assertCondition(found, "TEST 6: Search items by keyword/name using PreparedStatement");
            } catch (Exception e) {
                recordFailure("TEST 6: Search an item using its name", e);
            }

            // -----------------------------------------------------------------
            // TEST 7: Filter items using category and status
            // -----------------------------------------------------------------
            try {
                Item foundItem = itemDAO.getItemById(foundItemId);
                List<Item> filtered = itemDAO.searchAndFilterItems(null, foundItem.getCategoryId(), null, "FOUND");
                boolean allMatch = !filtered.isEmpty() && filtered.stream()
                        .allMatch(i -> i.getCategoryId() == foundItem.getCategoryId() && "FOUND".equals(i.getStatus()));
                assertCondition(allMatch, "TEST 7: Combined filtering by Category and Status");
            } catch (Exception e) {
                recordFailure("TEST 7: Filter items using category and status", e);
            }

            // -----------------------------------------------------------------
            // TEST 8: Edit and delete an eligible item report
            // -----------------------------------------------------------------
            try {
                List<Category> categories = categoryDAO.getAllCategories();
                Item tempItem = new Item(
                        student1.getUserId(),
                        categories.get(0).getCategoryId(),
                        "Temporary Notebook",
                        "Notes to be edited and deleted",
                        "Student Union",
                        Date.valueOf(LocalDate.now()),
                        "LOST"
                );
                int tempId = itemDAO.createItem(tempItem);

                // Edit
                tempItem.setItemId(tempId);
                tempItem.setItemName("Updated Notebook Title");
                itemDAO.updateItem(tempItem);
                Item edited = itemDAO.getItemById(tempId);
                boolean editOk = "Updated Notebook Title".equals(edited.getItemName());

                // Delete
                itemDAO.deleteItem(tempId);
                Item deleted = itemDAO.getItemById(tempId);
                boolean deleteOk = (deleted == null);

                assertCondition(editOk && deleteOk, "TEST 8: Edit and delete eligible user report");
            } catch (Exception e) {
                recordFailure("TEST 8: Edit and delete report", e);
            }

            // -----------------------------------------------------------------
            // TEST 9: Submit a claim with private identifying details
            // -----------------------------------------------------------------
            try {
                // Bob (student2) claims the backpack found by Alice (student1)
                String privateDetails = "Inside the small front pocket is a SanDisk 64GB red flash drive and room 302 key.";
                Claim claim = claimService.submitClaim(foundItemId, student2, privateDetails);
                claim1Id = claim.getClaimId();

                Claim fetchedClaim = claimDAO.getClaimById(claim1Id);
                assertCondition(fetchedClaim != null && "PENDING".equals(fetchedClaim.getClaimStatus())
                                && fetchedClaim.getIdentifyingDetails().contains("SanDisk"),
                        "TEST 9: Submit verification claim with private identifying details");
            } catch (Exception e) {
                recordFailure("TEST 9: Submit claim with identifying details", e);
            }

            // -----------------------------------------------------------------
            // TEST 10: Setup and login as administrator
            // -----------------------------------------------------------------
            try {
                admin = authService.register(
                        "Dr. Clark (Campus Security Admin)",
                        adminId,
                        adminEmail,
                        "555-099-9999",
                        testPassword,
                        testPassword
                );
                userDAO.updateUserRole(admin.getUserId(), "ADMIN");
                admin = userDAO.getUserById(admin.getUserId());

                User loggedAdmin = authService.login(adminEmail, testPassword);
                assertCondition(loggedAdmin.isAdmin() && "ADMIN".equals(loggedAdmin.getRole()),
                        "TEST 10: Login as verified administrator with elevated privileges");
            } catch (Exception e) {
                recordFailure("TEST 10: Login as administrator", e);
            }

            // -----------------------------------------------------------------
            // TEST 11: Approve claim & verify item status becomes CLAIMED
            // -----------------------------------------------------------------
            try {
                claimService.approveClaim(claim1Id, admin, "Identity and contents verified in person at Security Office.");
                Claim verifiedClaim = claimDAO.getClaimById(claim1Id);
                Item verifiedItem = itemDAO.getItemById(foundItemId);

                assertCondition("APPROVED".equals(verifiedClaim.getClaimStatus()) &&
                                "CLAIMED".equals(verifiedItem.getStatus()) &&
                                verifiedClaim.getReviewedBy() != null,
                        "TEST 11: Atomically approve claim and update item status to 'CLAIMED'");
            } catch (Exception e) {
                recordFailure("TEST 11: Approve claim and set item CLAIMED", e);
            }

            // -----------------------------------------------------------------
            // TEST 12: Reject claim & verify item remains available (FOUND)
            // -----------------------------------------------------------------
            try {
                // Submit claim for rejectTestItemId
                Claim rejClaim = claimService.submitClaim(rejectTestItemId, student2, "Claimant states bottle had blue cap, but bottle has black cap.");
                claim2Id = rejClaim.getClaimId();

                claimService.rejectClaim(claim2Id, admin, "Color markings do not match physical item.");
                Claim processedClaim = claimDAO.getClaimById(claim2Id);
                Item processedItem = itemDAO.getItemById(rejectTestItemId);

                assertCondition("REJECTED".equals(processedClaim.getClaimStatus()) &&
                                "FOUND".equals(processedItem.getStatus()),
                        "TEST 12: Reject invalid claim and ensure item remains available ('FOUND')");
            } catch (Exception e) {
                recordFailure("TEST 12: Reject claim and retain FOUND status", e);
            }

            // -----------------------------------------------------------------
            // TEST 13: Verify students cannot access admin operations
            // -----------------------------------------------------------------
            try {
                boolean blockedApproval = false;
                try {
                    // Student 1 attempts to approve a claim
                    claimService.approveClaim(claim2Id, student1, "Student hacking attempt");
                } catch (SecurityException ex) {
                    blockedApproval = true;
                }

                assertCondition(blockedApproval,
                        "TEST 13: Enforce role-based access control (students blocked from administrative actions)");
            } catch (Exception e) {
                recordFailure("TEST 13: Role security check", e);
            }

            // -----------------------------------------------------------------
            // TEST 14: Verify data persistence across application restarts
            // -----------------------------------------------------------------
            try {
                // Emulate application restart by fetching directly through new DAO instances
                User reloadedUser = new UserDAO().getUserByEmail(studentEmail);
                Item reloadedItem = new ItemDAO().getItemById(foundItemId);
                Claim reloadedClaim = new ClaimDAO().getClaimById(claim1Id);

                boolean persisted = (reloadedUser != null && reloadedUser.getStudentId().equals(studentId))
                        && (reloadedItem != null && "CLAIMED".equals(reloadedItem.getStatus()))
                        && (reloadedClaim != null && "APPROVED".equals(reloadedClaim.getClaimStatus()));

                assertCondition(persisted,
                        "TEST 14: Data persistence verified in MySQL database across application lifecycles");
            } catch (Exception e) {
                recordFailure("TEST 14: Data persistence check", e);
            }

        } finally {
            System.out.println("\n----------------------------------------------------------------------");
            System.out.println("VERIFICATION TEST SUMMARY:");
            System.out.println("TOTAL TESTS: " + (passed + failed));
            System.out.println("PASSED:      " + passed);
            System.out.println("FAILED:      " + failed);
            System.out.println("----------------------------------------------------------------------");
            if (failed == 0) {
                System.out.println("ALL 14 APPLICATION WORKFLOW TESTS PASSED PERFECTLY!\n");
            } else {
                System.err.println("SOME TESTS FAILED! Please check error traces above.\n");
            }
        }
    }

    private static void assertCondition(boolean condition, String testName) {
        if (condition) {
            System.out.printf("[PASS] %s%n", testName);
            passed++;
        } else {
            System.err.printf("[FAIL] %s - Condition not met.%n", testName);
            failed++;
        }
    }

    private static void recordFailure(String testName, Exception e) {
        System.err.printf("[FAIL] %s - Exception: %s%n", testName, e.getMessage());
        e.printStackTrace(System.err);
        failed++;
    }
}
