-- =====================================================================
-- CAMPUS LOST & FOUND MANAGEMENT SYSTEM
-- Administrator Setup Guide & Script
-- =====================================================================
-- IMPORTANT:
-- In this system, user registration creates an account with role 'STUDENT'
-- by default. To preserve security and role segregation, students cannot
-- elevate themselves to 'ADMIN' within the user interface.
--
-- To create or promote an administrator:
-- 1. Launch the Campus Lost & Found application.
-- 2. Click "Register New Student Account" and register your account
--    with your email (for example: admin@campus.edu).
-- 3. Open MySQL Workbench or MySQL Command Line Client.
-- 4. Execute the SQL command below, replacing the email with your registered email.
-- =====================================================================

USE campus_lost_found;

-- Check existing user details
SELECT user_id, full_name, student_id, email, role, created_at 
FROM users 
WHERE email = 'admin@campus.edu';

-- Promote the registered user to administrator role
UPDATE users
SET role = 'ADMIN'
WHERE email = 'admin@campus.edu';

-- Verify that the role was updated successfully
SELECT user_id, full_name, student_id, email, role 
FROM users 
WHERE email = 'admin@campus.edu';

-- =====================================================================
-- Note: After running this query, log out of the application (if logged in)
-- and log back in. The application will now display administrator privileges
-- and the Admin Management Panel on the sidebar.
-- =====================================================================

