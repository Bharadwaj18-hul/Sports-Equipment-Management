<!-- ER_Diagram.md -->
# Sports Equipment Management System — ER Diagram

## Mermaid ER Diagram

```mermaid
erDiagram
    ADMIN {
        int    admin_id PK
        string username
        string password
        bool   is_locked
        int    failed_attempts
    }

    EQUIPMENT {
        string equipment_id     PK
        string equipment_name
        string category
        string brand
        int    quantity
        int    available_quantity
        date   purchase_date
        string condition_status
        string shelf_number
    }

    USERS {
        int    user_id PK
        string name
        char   phone
        string email
        string department
        string password
        bool   is_locked
        int    failed_attempts
    }

    ISSUE_RECORDS {
        int    issue_id             PK
        int    user_id              FK
        string equipment_id         FK
        date   issue_date
        date   expected_return_date
        date   actual_return_date
        decimal fine
        string status
    }

    ADMIN       ||--o{ EQUIPMENT     : "manages"
    EQUIPMENT   ||--o{ ISSUE_RECORDS : "assigned to"
    USERS       ||--o{ ISSUE_RECORDS : "requests"
```

---

## Text Representation

```
┌─────────────────────────────────────────────────────────────────┐
│           SPORTS EQUIPMENT MANAGEMENT SYSTEM - ER DIAGRAM       │
└─────────────────────────────────────────────────────────────────┘

   ┌───────────┐           manages (1:N)          ┌─────────────────┐
   │   ADMIN   │─────────────────────────────────▶│   EQUIPMENT     │
   │───────────│                                   │─────────────────│
   │ admin_id  │                                   │ equipment_id    │
   │ username  │                                   │ equipment_name  │
   │ password  │                                   │ category        │
   │ is_locked │                                   │ brand           │
   │ failed_   │                                   │ quantity        │
   │  attempts │                                   │ available_qty   │
   └───────────┘                                   │ purchase_date   │
                                                   │ condition       │
                                                   │ shelf_number    │
                                                   └────────┬────────┘
                                                            │
                                                            │ assigned to (1:N)
                                                            │
   ┌──────────────┐    requests (1:N)    ┌─────────────────▼──────────┐
   │    USERS     │─────────────────────▶│       ISSUE_RECORDS        │
   │──────────────│                       │────────────────────────────│
   │ user_id (PK) │                       │ issue_id (PK)              │
   │ name         │                       │ user_id (FK) ──────────────┘
   │ phone        │                       │ equipment_id (FK) ─────────
   │ email        │                       │ issue_date                 │
   │ department   │                       │ expected_return_date       │
   │ password     │                       │ actual_return_date         │
   │ is_locked    │                       │ fine                       │
   │ failed_att   │                       │ status                     │
   └──────────────┘                       └────────────────────────────┘

RELATIONSHIPS:
  ADMIN        (1) ──── manages ─────── (N) EQUIPMENT
  EQUIPMENT    (1) ──── in ──────────── (N) ISSUE_RECORDS
  USERS        (1) ──── requests ─────  (N) ISSUE_RECORDS
```

---

## Relationship Descriptions

| Relationship | From | To | Cardinality | Description |
|---|---|---|---|---|
| manages | ADMIN | EQUIPMENT | 1 : N | One admin manages many equipment |
| assigned to | EQUIPMENT | ISSUE_RECORDS | 1 : N | One equipment can have many issue records |
| requests | USERS | ISSUE_RECORDS | 1 : N | One user can have many issue records |
