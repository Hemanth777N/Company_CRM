# Team CRM - Entity Documentation

## Overview
This document describes the PostgreSQL entities created for the Team CRM system, including their relationships, attributes, and usage patterns.

---

## Entities

### 1. User Entity
**Location:** `com.companycrm.entity.User`  
**Table:** `users`

#### Attributes
- `id` (Long, PK): Unique identifier
- `email` (String, unique): User email address
- `password` (String): Encrypted password
- `firstName` (String): First name
- `lastName` (String): Last name
- `role` (UserRole enum): ADMIN, MANAGER, or USER
- `enabled` (Boolean): Account status (default: true)
- `phoneNumber` (String): Contact phone number
- `createdAt` (Long): Creation timestamp (un-updatable)
- `updatedAt` (Long): Last update timestamp

#### Relationships
- **One-to-Many** with `HrUpdate` (via `createdBy` field)
  - A user can create multiple HR updates
  - Relationship field: `hrUpdates`

#### Enums
```java
public enum UserRole {
    ADMIN,      // Full system access
    MANAGER,    // Department/team management
    USER        // Limited access
}
```

---

### 2. Company Entity
**Location:** `com.companycrm.entity.Company`  
**Table:** `companies`

#### Attributes
- `id` (Long, PK): Unique identifier
- `name` (String): Company name
- `registrationNumber` (String, unique): Official registration number
- `email` (String): Company email
- `phone` (String): Company phone
- `website` (String): Company website URL
- `description` (String, max 500 chars): Company description
- `industry` (String): Industry type
- `address` (String): Street address
- `city` (String): City
- `state` (String): State/Province
- `country` (String): Country
- `zipCode` (String): Postal code
- `active` (Boolean): Company status (default: true)
- `createdAt` (Long): Creation timestamp (un-updatable)
- `updatedAt` (Long): Last update timestamp

#### Relationships
- **One-to-Many** with `HrContact` (via `company` field)
  - A company can have multiple HR contacts
  - Relationship field: `hrContacts`
  - Cascade: ALL with orphan removal

---

### 3. HrContact Entity
**Location:** `com.companycrm.entity.HrContact`  
**Table:** `hr_contacts`

#### Indexes
- `idx_company_id`: Query optimization for company lookups
- `idx_email`: Query optimization for email lookups

#### Attributes
- `id` (Long, PK): Unique identifier
- `firstName` (String): Contact first name
- `lastName` (String): Contact last name
- `email` (String, unique): Email address
- `phoneNumber` (String): Contact phone number
- `department` (String): Department name
- `active` (Boolean): Contact status (default: true)
- `createdAt` (Long): Creation timestamp (un-updatable)
- `updatedAt` (Long): Last update timestamp

#### Relationships
- **Many-to-One** with `Company`
  - Multiple HR contacts belong to one company
  - Foreign key: `company_id`
  - Fetch strategy: LAZY
  
- **One-to-Many** with `HrUpdate` (via `hrContact` field)
  - An HR contact can have multiple updates
  - Relationship field: `hrUpdates`
  - Cascade: ALL with orphan removal
  
- **One-to-Many** with `Reminder` (via `hrContact` field)
  - An HR contact can have multiple reminders
  - Relationship field: `reminders`
  - Cascade: ALL with orphan removal

---

### 4. HrUpdate Entity
**Location:** `com.companycrm.entity.HrUpdate`  
**Table:** `hr_updates`

#### Indexes
- `idx_hr_contact_id`: Query optimization for contact lookups
- `idx_user_id`: Query optimization for user lookups
- `idx_status`: Query optimization for status filtering

#### Attributes
- `id` (Long, PK): Unique identifier
- `title` (String): Update title
- `description` (Text): Detailed description
- `updateType` (UpdateType enum): Type of update (default: GENERAL)
- `status` (UpdateStatus enum): Current status (default: OPEN)
- `createdAt` (Long): Creation timestamp (un-updatable)
- `updatedAt` (Long): Last update timestamp

#### Relationships
- **Many-to-One** with `HrContact`
  - Multiple updates can be associated with one HR contact
  - Foreign key: `hr_contact_id`
  - Fetch strategy: LAZY
  
- **Many-to-One** with `User` (via `createdBy` field)
  - Each update is created by one user
  - Foreign key: `user_id`
  - Fetch strategy: LAZY

#### Enums
```java
public enum UpdateType {
    PROMOTION,           // Employee promotion
    TERMINATION,         // Employee termination/exit
    TRANSFER,            // Department/location transfer
    LEAVE,               // Leave management
    SALARY_REVISION,     // Salary changes
    PERFORMANCE_REVIEW,  // Performance reviews
    TRAINING,            // Training programs
    GENERAL              // General updates (default)
}

public enum UpdateStatus {
    OPEN,                // Newly created, awaiting action
    IN_PROGRESS,         // Currently being processed
    COMPLETED,           // Completed successfully
    PENDING_APPROVAL,    // Waiting for approval
    REJECTED,            // Rejected or cancelled
    ARCHIVED             // Old/historical records
}
```

---

### 5. Reminder Entity
**Location:** `com.companycrm.entity.Reminder`  
**Table:** `reminders`

#### Indexes
- `idx_hr_contact_id_reminder`: Query optimization for contact lookups
- `idx_reminder_date`: Query optimization for date-based queries
- `idx_reminder_status`: Query optimization for status filtering

#### Attributes
- `id` (Long, PK): Unique identifier
- `description` (String): Reminder description/note
- `reminderDate` (Long): Unix timestamp for the reminder date
- `reminderTime` (String): Time in HH:mm format (e.g., "14:30")
- `priority` (Priority enum): Priority level (default: MEDIUM)
- `status` (ReminderStatus enum): Current status (default: PENDING)
- `completedAt` (Long): Timestamp when reminder was completed
- `createdAt` (Long): Creation timestamp (un-updatable)
- `updatedAt` (Long): Last update timestamp

#### Relationships
- **Many-to-One** with `HrContact`
  - Multiple reminders can be associated with one HR contact
  - Foreign key: `hr_contact_id`
  - Fetch strategy: LAZY

#### Enums
```java
public enum Priority {
    LOW,     // Low priority, can be postponed
    MEDIUM,  // Standard priority (default)
    HIGH,    // High priority, needs attention
    URGENT   // Critical, must be addressed immediately
}

public enum ReminderStatus {
    PENDING,    // Reminder not yet actioned
    SENT,       // Notification sent
    COMPLETED,  // Reminder actioned
    SNOOZED,    // Temporarily postponed
    CANCELLED   // Cancelled and no longer needed
}
```

---

## Entity Relationships Diagram

```
┌─────────────┐
│    User     │
│(id, email)  │
└──────┬──────┘
       │
       │ One-to-Many
       │ (createdBy)
       ▼
┌─────────────────────┐
│    HrUpdate         │
│(id, title, status)  │────┐
└─────────────────────┘    │
       ▲                   │
       │ Many-to-One       │
       │ (hrContact)       │
       │                   │
       │            Many-to-One
┌───────────────────────────────��──┐
│      HrContact                   │
│(id, firstName, lastName, email)  │
└──────────────────────────────────┘
       │                   │
       │ Many-to-One       │
       │ (company)         │
       │            One-to-Many
       │            (reminders)
       │                   │
       ▼                   ▼
┌──────────────────────────────────┐
│      Company                     │
│(id, name, registration_number)   │
└──────────────────────────────────┘

┌──────────────────────┐
│    Reminder          │
│(id, priority, date)  │
└──────────────────────┘
       │
       │ Many-to-One
       │ (hrContact)
       ▼
    HrContact
```

---

## Repositories

### HrContactRepository
**Methods:**
- `findByEmail(String email)` - Find HR contact by email
- `findActiveByCompanyId(Long companyId)` - Get active contacts for company
- `findByCompanyId(Long companyId)` - Get all contacts for company
- `findByCompanyIdAndDepartment(Long companyId, String department)` - Filter by department
- `existsByEmailAndCompanyId(String email, Long companyId)` - Check email existence

### HrUpdateRepository
**Methods:**
- `findByHrContactId(Long hrContactId)` - Get all updates for contact
- `findByHrContactIdAndStatus(Long hrContactId, UpdateStatus status)` - Filter by status
- `findByCreatedByIdOrderByCreatedAtDesc(Long userId)` - Get user's updates
- `findByUpdateTypeAndCompanyId(UpdateType type, Long companyId)` - Filter by type
- `findPendingUpdatesByCompanyId(Long companyId)` - Get pending updates
- `findCompletedByHrContactId(Long hrContactId)` - Get completed updates

### ReminderRepository
**Methods:**
- `findByHrContactId(Long hrContactId)` - Get all reminders for contact
- `findPendingByHrContactId(Long hrContactId)` - Get pending reminders
- `findUpcomingRemindersByHrContactIdAndDate(Long hrContactId, Long fromDate)` - Upcoming reminders
- `findHighPriorityPendingByCompanyId(Long companyId)` - High priority pending
- `findAllUrgentPending()` - All urgent pending reminders
- `findByHrContactIdAndPriority(Long hrContactId, Priority priority)` - Filter by priority
- `findCompletedByHrContactId(Long hrContactId)` - Get completed reminders

---

## DTOs (Data Transfer Objects)

### HrContactDto
Lightweight representation for API responses:
- Basic contact information (name, email, phone)
- Company reference (id, name)
- Timestamps (createdAt, updatedAt)

### HrUpdateDto
Lightweight representation for API responses:
- Update details (title, description, type, status)
- Related entity references (HR contact name, creator name)
- Timestamps

### ReminderDto
Lightweight representation for API responses:
- Reminder details (description, date, time, priority, status)
- Related HR contact reference
- Timestamps (completedAt)

---

## Database Configuration

### PostgreSQL Dialect
- **Hibernate Dialect:** `org.hibernate.dialect.PostgreSQL82Dialect`
- Supports PostgreSQL 8.2+
- Compatible with Supabase

### Table Generation
- **spring.jpa.hibernate.ddl-auto:** `update`
- Tables are automatically created/updated on application startup

### Indexes
All entities use database indexes for optimized query performance:
- Company lookup indexes (company_id)
- Email/unique identifier indexes
- Status filtering indexes
- Date-based query indexes

---

## Usage Examples

### Creating an HR Contact
```java
HrContact hrContact = HrContact.builder()
    .firstName("John")
    .lastName("Doe")
    .email("john@example.com")
    .phoneNumber("1234567890")
    .department("Human Resources")
    .company(company)
    .active(true)
    .build();

hrContactRepository.save(hrContact);
```

### Creating an HR Update
```java
HrUpdate hrUpdate = HrUpdate.builder()
    .title("Promotion Approved")
    .description("John Doe promoted to Senior HR Manager")
    .updateType(HrUpdate.UpdateType.PROMOTION)
    .status(HrUpdate.UpdateStatus.COMPLETED)
    .hrContact(hrContact)
    .createdBy(user)
    .build();

hrUpdateRepository.save(hrUpdate);
```

### Creating a Reminder
```java
Reminder reminder = Reminder.builder()
    .description("Follow up with John Doe on project status")
    .reminderDate(System.currentTimeMillis() + 86400000) // Tomorrow
    .reminderTime("14:30")
    .priority(Reminder.Priority.HIGH)
    .status(Reminder.ReminderStatus.PENDING)
    .hrContact(hrContact)
    .build();

reminderRepository.save(reminder);
```

### Querying Pending Updates
```java
List<HrUpdate> pendingUpdates = hrUpdateRepository.findPendingUpdatesByCompanyId(companyId);
```

### Querying Urgent Reminders
```java
List<Reminder> urgentReminders = reminderRepository.findAllUrgentPending();
```

---

## Best Practices

1. **Lazy Loading:** All relationships use `FetchType.LAZY` to avoid N+1 query problems
2. **Cascade Operations:** Use `cascade = CascadeType.ALL` with `orphanRemoval = true` for dependent entities
3. **Timestamps:** All entities have `createdAt` (un-updatable) and `updatedAt` (auto-updated) fields
4. **Indexes:** Database indexes are defined on frequently queried columns
5. **DTOs:** Use DTOs for API responses to minimize data transfer
6. **Enums:** Use `@Enumerated(EnumType.STRING)` for better readability in database

---

## Migration Notes

- Tables are created automatically with `update` mode
- No manual SQL scripts needed
- Relationships are enforced via foreign keys
- Indexes are created automatically

---

Generated on: June 12, 2026
