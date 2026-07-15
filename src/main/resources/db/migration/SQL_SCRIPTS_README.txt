-- PostgreSQL SQL Scripts Summary for Team CRM System
-- Target: Supabase PostgreSQL
-- Generated: June 12, 2026

-- =====================================================
-- SQL SCRIPTS OVERVIEW
-- =====================================================

-- SCRIPT FILES GENERATED:
-- 1. V1__initial_schema.sql    - Table definitions with constraints and indexes
-- 2. V2__functions_and_triggers.sql - PL/pgSQL functions and automatic triggers
-- 3. V3__common_queries.sql    - Reusable query templates

-- =====================================================
-- SCRIPT 1: V1__initial_schema.sql
-- =====================================================

TABLE DEFINITIONS:
- users              Primary table for application users with role-based access
- companies          Master company information storage
- hr_contacts        HR contact records associated with companies
- hr_updates         Change log for HR contact activities/updates
- reminders          Reminder/notification system for HR contacts

FEATURES IN V1:
✓ Primary Keys       BIGSERIAL auto-increment for all tables
✓ Foreign Keys       Referential integrity with ON DELETE CASCADE/RESTRICT
✓ Unique Constraints Email fields are unique across tables
✓ CHECK Constraints  Enum value validation (roles, status types, priorities)
✓ Indexes            Performance optimization on frequently queried columns
✓ Views              3 pre-built views for common data patterns
✓ Timestamps         Created/Updated timestamps in all tables

INDEXES CREATED:
- users: email, role
- companies: name, registration_number, active
- hr_contacts: company_id, email, department, active
- hr_updates: hr_contact_id, user_id, status, update_type, created_at
- reminders: hr_contact_id, reminder_date, status, priority, created_at

FOREIGN KEY RELATIONSHIPS:
- hr_contacts.company_id        → companies.id (CASCADE on delete)
- hr_updates.hr_contact_id      → hr_contacts.id (CASCADE on delete)
- hr_updates.user_id            → users.id (RESTRICT on delete)
- reminders.hr_contact_id       → hr_contacts.id (CASCADE on delete)

VIEWS PROVIDED:
- v_active_hr_contacts          Active contacts with company information
- v_pending_updates             Pending updates with full context
- v_outstanding_reminders       Reminders due/overdue with context

-- =====================================================
-- SCRIPT 2: V2__functions_and_triggers.sql
-- =====================================================

FUNCTIONS PROVIDED:
1. get_pending_reminders_by_company(p_company_id)
   Returns pending reminders for a specific company

2. get_hr_contact_stats(p_company_id)
   Returns statistics: total/active count, pending updates/reminders

3. archive_old_completed_reminders(p_days_threshold)
   Deletes completed reminders older than specified days (default 30)

4. get_overdue_reminders()
   Returns all reminders that are past due date

5. get_urgent_reminders()
   Returns HIGH and URGENT priority pending reminders

6. update_hr_contact_activity(p_hr_contact_id)
   Updates the last activity timestamp for a contact

TRIGGERS PROVIDED:
1. trigger_set_reminder_sent      Auto-sets reminder status to SENT when due
2. trigger_update_company_timestamp Auto-updates company modified time
3. trigger_update_user_timestamp   Auto-updates user modified time
4. trigger_update_hr_contact_timestamp Auto-updates contact modified time
5. trigger_update_hr_update_timestamp Auto-updates update record modified time
6. trigger_update_reminder_timestamp Auto-updates reminder modified time

BENEFITS:
✓ Automatic timestamp management - No manual updated_at updates needed
✓ Automatic reminder lifecycle management
✓ Reusable reporting functions
✓ Data consistency via triggers

-- =====================================================
-- SCRIPT 3: V3__common_queries.sql
-- =====================================================

QUERY CATEGORIES:

RETRIEVAL QUERIES:
Q1  Get all active HR contacts with company details
Q2  Get all pending updates with full details
Q3  Get reminders due today
Q4  Get contact history/update timeline
Q5  Get company HR team composition
Q6  Get user workload statistics
Q7  Get reminder statistics by company
Q8  Get update distribution by type
Q9  Get inactive HR contacts
Q10 Get recent activity summary

SEARCH QUERIES:
Q11 Search HR contacts by name/email/department
Q12 Search updates by title/description

AGGREGATION QUERIES:
Q13 Dashboard summary - key metrics
Q14 Update completion rate by month

MAINTENANCE QUERIES:
Q15 Identify orphaned reminders
Q16 Get database statistics
Q17 Get query performance metrics (if pg_stat_statements enabled)

UPDATE QUERIES (COMMENTED FOR SAFETY):
Q18 Mark overdue reminders as completed
Q19 Archive old updates
Q20 Deactivate inactive HR contacts

-- =====================================================
-- DEPLOYMENT INSTRUCTIONS FOR SUPABASE
-- =====================================================

STEP 1: Create Database Structure
1. Connect to Supabase PostgreSQL console
2. Navigate to SQL Editor
3. Create a new query
4. Copy entire content of V1__initial_schema.sql
5. Execute the query
6. Verify tables created: SELECT * FROM information_schema.tables WHERE table_schema='public';

STEP 2: Add Functions and Triggers
1. Create new query in SQL Editor
2. Copy entire content of V2__functions_and_triggers.sql
3. Execute the query
4. Verify functions: SELECT * FROM information_schema.routines WHERE routine_schema='public';

STEP 3: Test Queries
1. Run sample INSERT statements from V2__functions_and_triggers.sql
2. Execute queries from V3__common_queries.sql to verify functionality
3. Verify views work correctly

STEP 4: Application Configuration
1. In application.properties, verify:
   - spring.jpa.hibernate.ddl-auto=update (or validate if DB is ready)
   - Database URL points to correct Supabase instance
   - Credentials are correct

STEP 5: Application Deployment
1. Build and deploy Spring Boot application
2. Application will validate entities against database schema
3. Monitor logs for any schema mismatches

-- =====================================================
-- PERFORMANCE TIPS
-- =====================================================

INDEXES:
✓ All indexes are already created in V1__initial_schema.sql
✓ Foreign key columns are indexed automatically
✓ Search/filter columns are indexed for performance

QUERIES TO OPTIMIZE:
- Add more indexes if specific queries are slow
- Use EXPLAIN ANALYZE for query plans
- Consider materialized views for heavy aggregations

MAINTENANCE:
- Regular vacuum: VACUUM ANALYZE;
- Monitor table sizes: SELECT * FROM pg_stat_user_tables;
- Archive old data using archive_old_completed_reminders() function

-- =====================================================
-- DATA MODEL CONSTRAINTS
-- =====================================================

REFERENTIAL INTEGRITY:
- Deleting a company deletes all associated hr_contacts (CASCADE)
- Deleting an hr_contact deletes all associated hr_updates and reminders (CASCADE)
- Deleting a user does NOT delete hr_updates (RESTRICT prevents accidental loss)

DATA VALIDATION:
- All emails must be unique
- All registration numbers must be unique
- Enum values are restricted to valid options via CHECK constraints
- Timestamp format uses Unix milliseconds (BIGINT)
- Time format for reminders validated as HH:mm

-- =====================================================
-- TESTING DATA
-- =====================================================

Sample data is included in V2__functions_and_triggers.sql:
- 3 sample users (admin, manager, user)
- 3 sample companies (Tech Corp, Finance Inc, Healthcare Plus)

To add more test data, see comments in V2__functions_and_triggers.sql

-- =====================================================
-- BACKUP AND RECOVERY
-- =====================================================

BACKUP COMMANDS:
pg_dump -h db.zeiqsoznkncxhvxnywgg.supabase.co -U postgres -d postgres > backup.sql

RESTORE COMMANDS:
psql -h db.zeiqsoznkncxhvxnywgg.supabase.co -U postgres -d postgres < backup.sql

Supabase also provides automated daily backups via the dashboard.

-- =====================================================
-- SECURITY NOTES
-- =====================================================

CURRENT SETUP:
- Scripts use standard PostgreSQL security
- Foreign key constraints prevent data inconsistency
- Row-level security can be added if needed

RECOMMENDATIONS:
1. Use Supabase RLS (Row Level Security) for multi-tenant security
2. Enable query logging for audit trail
3. Regularly backup data
4. Monitor failed login attempts
5. Encrypt sensitive columns if needed

-- =====================================================
-- CHANGELOG
-- =====================================================

Version 1.0.0 (Initial Release)
- Complete schema with all 5 main tables
- Foreign key relationships with proper cascade rules
- Comprehensive indexing strategy
- 6 PL/pgSQL functions for common operations
- 6 automatic triggers for data consistency
- 3 pre-built views for reporting
- 20 common query templates
- Support for PostgreSQL 12+
- Supabase compatible dialect (PostgreSQL82Dialect)

-- =====================================================
-- SUPPORT AND MAINTENANCE
-- =====================================================

For issues or questions:
1. Check SQL syntax with Supabase SQL Editor
2. Review database logs: SELECT * FROM pg_stat_statements;
3. Verify entity mappings in JPA annotations
4. Check Spring Boot application logs
5. Ensure Hibernate dialect is correct: PostgreSQL82Dialect

Last Updated: June 12, 2026

