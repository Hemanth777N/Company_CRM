-- PostgreSQL Common Query Scripts
-- Target: Supabase PostgreSQL
-- Generated: June 12, 2026

-- =====================================================
-- RETRIEVAL QUERIES
-- =====================================================

-- Q1: Get all active HR contacts with their company details
SELECT
    h.id,
    h.first_name,
    h.last_name,
    h.email,
    h.phone_number,
    h.designation,
    h.department,
    c.id AS company_id,
    c.name AS company_name,
    c.industry
FROM hr_contacts h
JOIN companies c ON h.company_id = c.id
WHERE h.active = true
ORDER BY c.name, h.last_name;


-- Q2: Get all pending updates with full details
SELECT
    hu.id,
    hu.title,
    hu.description,
    hu.update_type,
    hu.status,
    h.first_name AS hr_first_name,
    h.last_name AS hr_last_name,
    c.name AS company_name,
    u.first_name AS created_by_first_name,
    u.last_name AS created_by_last_name,
    hu.created_at
FROM hr_updates hu
JOIN hr_contacts h ON hu.hr_contact_id = h.id
JOIN companies c ON h.company_id = c.id
JOIN users u ON hu.user_id = u.id
WHERE hu.status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL')
ORDER BY hu.created_at DESC;


-- Q3: Get all reminders due today
SELECT
    r.id,
    r.description,
    r.reminder_time,
    r.priority,
    h.first_name,
    h.last_name,
    h.email,
    c.name AS company_name
FROM reminders r
JOIN hr_contacts h ON r.hr_contact_id = h.id
JOIN companies c ON h.company_id = c.id
WHERE DATE(to_timestamp(r.reminder_date / 1000)) = CURRENT_DATE
    AND r.status IN ('PENDING', 'SNOOZED')
ORDER BY r.reminder_time ASC, r.priority DESC;


-- Q4: Get contact history - all updates for a specific HR contact
SELECT
    hu.id,
    hu.title,
    hu.update_type,
    hu.status,
    u.first_name,
    u.last_name,
    hu.created_at,
    hu.updated_at
FROM hr_updates hu
JOIN users u ON hu.user_id = u.id
WHERE hu.hr_contact_id = ? -- Replace with actual contact ID
ORDER BY hu.created_at DESC;


-- Q5: Get company HR team composition
SELECT
    c.id,
    c.name,
    COUNT(DISTINCT h.id) AS total_contacts,
    COUNT(DISTINCT CASE WHEN h.active = true THEN h.id END) AS active_contacts,
    COUNT(DISTINCT h.department) AS departments,
    STRING_AGG(DISTINCT h.department, ', ') AS department_list
FROM companies c
LEFT JOIN hr_contacts h ON c.id = h.company_id
WHERE c.active = true
GROUP BY c.id, c.name
ORDER BY total_contacts DESC;


-- Q6: Get workload by user (how many updates created)
SELECT
    u.id,
    u.first_name,
    u.last_name,
    u.email,
    u.role,
    COUNT(hu.id) AS total_updates_created,
    COUNT(CASE WHEN hu.status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL') THEN hu.id END) AS pending_updates,
    COUNT(CASE WHEN hu.status = 'COMPLETED' THEN hu.id END) AS completed_updates
FROM users u
LEFT JOIN hr_updates hu ON u.id = hu.user_id
WHERE u.enabled = true
GROUP BY u.id, u.first_name, u.last_name, u.email, u.role
ORDER BY total_updates_created DESC;


-- Q7: Get reminder statistics by company
SELECT
    c.id,
    c.name,
    COUNT(r.id) AS total_reminders,
    COUNT(CASE WHEN r.status = 'PENDING' THEN r.id END) AS pending_reminders,
    COUNT(CASE WHEN r.status = 'COMPLETED' THEN r.id END) AS completed_reminders,
    COUNT(CASE WHEN r.priority = 'URGENT' THEN r.id END) AS urgent_reminders,
    COUNT(CASE WHEN r.priority = 'HIGH' THEN r.id END) AS high_priority_reminders
FROM companies c
LEFT JOIN hr_contacts h ON c.id = h.company_id
LEFT JOIN reminders r ON h.id = r.hr_contact_id
WHERE c.active = true
GROUP BY c.id, c.name
ORDER BY total_reminders DESC;


-- Q8: Get updates by type across all companies
SELECT
    hu.update_type,
    COUNT(hu.id) AS total_updates,
    COUNT(CASE WHEN hu.status = 'COMPLETED' THEN hu.id END) AS completed,
    COUNT(CASE WHEN hu.status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL') THEN hu.id END) AS pending,
    ROUND(100.0 * COUNT(CASE WHEN hu.status = 'COMPLETED' THEN hu.id END) / COUNT(hu.id), 2) AS completion_rate
FROM hr_updates hu
GROUP BY hu.update_type
ORDER BY total_updates DESC;


-- Q9: Get inactive HR contacts (potential deactivation candidates)
SELECT
    h.id,
    h.first_name,
    h.last_name,
    h.email,
    h.department,
    c.name AS company_name,
    h.updated_at,
    FLOOR((EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - h.updated_at) / (86400000)) AS days_inactive
FROM hr_contacts h
JOIN companies c ON h.company_id = c.id
WHERE h.active = false
    OR (h.updated_at IS NOT NULL
        AND h.updated_at < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (90 * 86400000)))
ORDER BY h.updated_at ASC;


-- Q10: Get recent activity summary
SELECT
    'Updates' AS activity_type,
    COUNT(id) AS count,
    MAX(created_at) AS last_activity
FROM hr_updates
WHERE created_at > (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (7 * 86400000))

UNION ALL

SELECT
    'Reminders' AS activity_type,
    COUNT(id) AS count,
    MAX(created_at) AS last_activity
FROM reminders
WHERE created_at > (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (7 * 86400000))

UNION ALL

SELECT
    'New HR Contacts' AS activity_type,
    COUNT(id) AS count,
    MAX(created_at) AS last_activity
FROM hr_contacts
WHERE created_at > (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (7 * 86400000));


-- =====================================================
-- SEARCH QUERIES
-- =====================================================

-- Q11: Search HR contacts by name, email, or department
SELECT
    h.id,
    h.first_name,
    h.last_name,
    h.email,
    h.phone_number,
    h.designation,
    h.department,
    c.name AS company_name
FROM hr_contacts h
JOIN companies c ON h.company_id = c.id
WHERE h.active = true
    AND (LOWER(h.first_name || ' ' || h.last_name) LIKE LOWER(?) -- Search term
         OR LOWER(h.email) LIKE LOWER(?)
         OR LOWER(h.department) LIKE LOWER(?))
ORDER BY h.last_name, h.first_name;


-- Q12: Search updates by title or description
SELECT
    hu.id,
    hu.title,
    hu.description,
    hu.update_type,
    hu.status,
    h.first_name || ' ' || h.last_name AS contact_name,
    c.name AS company_name
FROM hr_updates hu
JOIN hr_contacts h ON hu.hr_contact_id = h.id
JOIN companies c ON h.company_id = c.id
WHERE LOWER(hu.title || ' ' || COALESCE(hu.description, '')) LIKE LOWER(?)
ORDER BY hu.created_at DESC;


-- =====================================================
-- DATA AGGREGATION QUERIES
-- =====================================================

-- Q13: Dashboard summary - key metrics
SELECT
    (SELECT COUNT(*) FROM companies WHERE active = true) AS active_companies,
    (SELECT COUNT(*) FROM hr_contacts WHERE active = true) AS active_hr_contacts,
    (SELECT COUNT(*) FROM hr_updates WHERE status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL')) AS pending_updates,
    (SELECT COUNT(*) FROM reminders WHERE status = 'PENDING') AS pending_reminders,
    (SELECT COUNT(*) FROM reminders WHERE status = 'PENDING' AND priority IN ('HIGH', 'URGENT')) AS urgent_pending_reminders;


-- Q14: Update completion rate by month
SELECT
    DATE_TRUNC('month', to_timestamp(hu.created_at / 1000))::DATE AS month,
    COUNT(hu.id) AS total_updates,
    COUNT(CASE WHEN hu.status = 'COMPLETED' THEN hu.id END) AS completed_updates,
    ROUND(100.0 * COUNT(CASE WHEN hu.status = 'COMPLETED' THEN hu.id END) / COUNT(hu.id), 2) AS completion_rate
FROM hr_updates hu
GROUP BY DATE_TRUNC('month', to_timestamp(hu.created_at / 1000))
ORDER BY month DESC;


-- =====================================================
-- MAINTENANCE QUERIES
-- =====================================================

-- Q15: Identify and count orphaned reminders (shouldn't exist if FK constraints work)
SELECT COUNT(*) AS orphaned_reminders_count
FROM reminders r
WHERE NOT EXISTS (SELECT 1 FROM hr_contacts h WHERE h.id = r.hr_contact_id);


-- Q16: Get database statistics
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS table_size,
    (SELECT count(*) FROM pg_indexes WHERE schemaname = 'public') AS total_indexes
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;


-- Q17: Get query performance - slowest queries (requires query logging enabled)
-- This query helps identify slow queries for optimization
SELECT
    query,
    calls,
    mean_exec_time,
    total_exec_time
FROM pg_stat_statements
WHERE query NOT LIKE '%pg_stat_statements%'
ORDER BY mean_exec_time DESC
LIMIT 20;


-- =====================================================
-- UPDATE/MAINTENANCE QUERIES
-- =====================================================

-- Q18: Mark all overdue reminders as completed (use with caution)
-- UPDATE reminders
-- SET status = 'COMPLETED', completed_at = EXTRACT(EPOCH FROM NOW())::BIGINT * 1000
-- WHERE status = 'PENDING'
--     AND reminder_date < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (7 * 86400000))
-- RETURNING id, description;


-- Q19: Archive old completed updates (older than 1 year)
-- DELETE FROM hr_updates
-- WHERE status = 'ARCHIVED'
--     AND updated_at < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (365 * 86400000))
-- RETURNING id, title;


-- Q20: Deactivate inactive HR contacts (haven't been updated in 6 months)
-- UPDATE hr_contacts
-- SET active = false, updated_at = EXTRACT(EPOCH FROM NOW())::BIGINT * 1000
-- WHERE active = true
--     AND updated_at IS NOT NULL
--     AND updated_at < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (180 * 86400000))
-- RETURNING id, first_name, last_name;

