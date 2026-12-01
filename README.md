# ResolveHub – Customer Complaint & Service Request Management Platform
## (Starbucks Demo Environment)

> [!NOTE]
> **Disclaimer**:  
> This project is a fictional academic and portfolio demonstration simulating how a large-scale coffeehouse and retail franchise (**Starbucks**) manages customer complaints, support agent triage, service-level agreements (SLAs), customer satisfaction ratings, and executive reporting. ResolveHub is an independent software project developed solely for academic and technical evaluation and is **not** affiliated with, endorsed by, or an official product of Starbucks Corporation.

---

## Table of Contents
1. [Executive Overview & Business Problem](#1-executive-overview--business-problem)
2. [System Architecture](#2-system-architecture)
3. [Technology Stack](#3-technology-stack)
4. [Database Architecture & Flyway Migrations](#4-database-architecture--flyway-migrations)
5. [Starbucks Demo Organization Accounts](#5-starbucks-demo-organization-accounts)
6. [Notification System & Event Deduplication](#9-notification-system--event-deduplication)
7. [Power BI Analytics & Business Intelligence Suite](#11-power-bi-analytics--business-intelligence-suite)
---

## 1. Executive Overview & Business Problem

In fast-paced retail, hospitality, and e-commerce environments, customer complaints frequently fall through operational cracks. Disconnected email threads, unmeasured resolution timelines, unmonitored SLA breaches, and a lack of real-time visibility lead to customer churn and frontline agent burnout.

**ResolveHub** solves these challenges by providing an enterprise-grade complaint and service request platform featuring:
- **Customer Self-Service Portal**: Ticket submission with dynamic categorization, urgency assessment, live timeline auditing, and post-resolution satisfaction feedback.
- **Dedicated Support Staff Console**: Specialized ticket queues, progress transitions (`ASSIGNED` $\rightarrow$ `IN_PROGRESS` $\rightarrow$ `RESOLVED`), and internal audit logging.
- **Administrator Command Center**: Staff workload balancing, manual and automated ticket reassignment, SLA policy administration, and automated SLA breach audits.
- **Executive Business Intelligence**: Pre-aggregated PostgreSQL analytical views with zero customer PII feeding Microsoft Power BI Desktop and Power BI Service for multi-page strategic intelligence.

---

## 2. System Architecture

ResolveHub follows a clean multi-tier architecture designed for scalability, zero-trust data protection, and real-time operational insights.

```mermaid
flowchart TD
    subgraph ClientLayer["Frontend Client Tier (React 18 + TypeScript)"]
        UI["Tailwind CSS + Lucide Icons UI"]
        AuthCtx["JWT Auth Context & Router Guards"]
        AxiosClient["Axios REST Interceptors"]
    end

    subgraph APILayer["Backend Application Tier (Spring Boot 3.3.5)"]
        Sec["Spring Security 6 (Stateless JWT Filter)"]
        Controllers["REST Controllers (RBAC @PreAuthorize)"]
        Services["Domain Services (Complaint, SLA, Notification, Analytics)"]
        SLAEngine["Dual-Factor SLA Calculation Engine"]
        Repos["Spring Data JPA Repositories"]
    end

    subgraph DataLayer["Relational Data Tier (Neon PostgreSQL 16)"]
        Flyway["Flyway Migration Engine (V1 -> V4)"]
        Tables["Core Tables (users, complaints, feedback, notifications)"]
        Seq["ticket_number_seq (SBX-YYYY-NNNNNN)"]
        Views["Analytical Views (Zero-PII Data Mart)"]
    end

    subgraph BILayer["Analytics & Reporting Tier"]
        PowerBIFile["ResolveHub_PowerBI_Dashboard.pbix (Downloadable)"]
        PowerBIDesktop["Power BI Desktop (DirectQuery / Import)"]
    end

    UI --> AuthCtx --> AxiosClient
    AxiosClient -->|"HTTPS / JSON"| Sec --> Controllers --> Services --> Repos --> Tables
    Services --> SLAEngine
    Flyway --> Tables
    Tables --> Views
    Views -->|"powerbi_reader (Read-Only SSL)"| PowerBIDesktop
    UI -.->|"Download .pbix"| PowerBIFile
```

---

## 3. Technology Stack

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| **Backend Framework** | Java | **17 LTS** | Core backend language |
| **Application Server** | Spring Boot | **3.3.5** | Microservice framework, REST APIs, scheduling |
| **Security & Auth** | Spring Security & JJWT | **6.x / 0.12.5** | Stateless JWT authentication, RBAC, BCrypt |
| **ORM & Persistence** | Spring Data JPA / Hibernate | **6.5+** | Object-relational mapping, transactional semantics |
| **Connection Pooling** | HikariCP | **5.1.0** | High-performance pooled connection management |
| **Schema Migrations** | Flyway | **10.11.1** | Version-controlled, idempotent PostgreSQL migrations |
| **Database** | PostgreSQL (Neon Cloud) | **16+** | Serverless PostgreSQL with SSL encryption |
| **Frontend Framework** | React | **18.2.0** | Component-driven Single Page Application |
| **Language & Tooling**| TypeScript / Vite | **5.2.2 / 5.4.21** | Type safety, rapid bundling, hot reloading |
| **Styling & Icons** | Tailwind CSS / Lucide React | **3.4.1 / 0.344.0** | Responsive Starbucks-themed UI & iconography |
| **HTTP Client** | Axios | **1.6.7** | Promise-based HTTP client with auth interceptors |
| **Business Intelligence** | Microsoft Power BI | **Desktop & Cloud** | Star-schema dimensional reporting & DAX measures |

---


## 4. Database Architecture & Flyway Migrations

ResolveHub employs strict relational database modeling in PostgreSQL, enforced through versioned, idempotent Flyway migrations.

### 4.1 Core Entity Relational Diagram

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : "submits (customer)"
    USERS ||--o{ COMPLAINTS : "assigned to (staff)"
    USERS ||--o{ USER_ROLES : "has"
    ROLES ||--o{ USER_ROLES : "defines"
    CATEGORIES ||--o{ COMPLAINTS : "categorizes"
    COMPLAINTS ||--o{ COMPLAINT_ACTIVITIES : "tracks"
    COMPLAINTS ||--o| FEEDBACK : "evaluates (1:1)"
    COMPLAINTS ||--o{ NOTIFICATIONS : "generates"
    USERS ||--o{ NOTIFICATIONS : "receives"

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string full_name
        string phone
        boolean is_active
        timestamptz created_at
    }

    COMPLAINTS {
        uuid id PK
        string ticket_number UK
        string title
        text description
        string status
        string priority
        timestamptz sla_due_at
        timestamptz resolved_at
        timestamptz closed_at
        uuid customer_id FK
        uuid assigned_staff_id FK
        uuid category_id FK
    }

    FEEDBACK {
        uuid id PK
        uuid complaint_id FK, UK
        uuid customer_id FK
        int rating
        text comments
        timestamptz created_at
    }
```

### 4.2 Flyway Schema Migrations
1. **`V1__init_schema.sql`**:
   - Creates `roles`, `users`, `user_roles`, `categories`, `complaints`, `complaint_activities`, `feedback`, and `notifications`.
   - Provisions `ticket_number_seq` for concurrency-safe ticket numbers format `SBX-YYYY-NNNNNN`.
   - Enforces unique constraint on `feedback.complaint_id` ensuring a strict 1:1 relationship per resolved ticket.
   - Enforces deduplication index on `notifications (recipient_id, complaint_id, notification_type)`.
2. **`V2__seed_initial_data.sql`**:
   - Provisions standard roles: `ROLE_CUSTOMER`, `ROLE_SUPPORT_STAFF`, `ROLE_ADMIN`.
   - Seeds Starbucks service categories with standard default SLAs (Technical Bug, Billing, Account Security, Critical Outage, Hardware/Equipment, General Feedback).
3. **`V3__create_analytics_views.sql`**:
   - Establishes four dedicated, pre-aggregated analytical views with zero customer PII.
4. **`V4__fix_timestamps_and_analytics_views.sql`**:
   - Enforces timeline integrity: `resolved_at >= created_at`.
   - Synchronizes SLA calculation formula in SQL views with `SlaService.java`.
   - Preserves 1:1 cardinality on `vw_complaints_master` via explicit left joins.

### 4.3 Dedicated Analytical Views (Zero-PII Data Mart)
- **`vw_complaints_master`**: Complete complaint lifecycle data, SLA due dates, resolution duration in hours, 4-state SLA status flags, and customer satisfaction ratings.
- **`vw_staff_performance`**: Agent workload, total resolved, on-time vs. late metrics, current overdue tickets, average resolution hours, and average customer rating.
- **`vw_category_monthly_trends`**: Aggregated monthly ticket volumes by category and priority.
- **`vw_sla_metrics`**: High-level organizational SLA compliance rate and average resolution time.

---


## 5. Starbucks Demo Organization Accounts

ResolveHub includes 10 fully configured demo accounts authenticated via BCrypt password hashing.

## Demo Accounts Directory

| # | Role | Full Name | Email Address | Password | Domain / Department |
|---|---|---|---|---|---|
| **1** | `ADMIN` | **Marcus Vance** | `admin@demo.resolvehub.com` | `Password123!` | System Administration & Triage |
| **2** | `SUPPORT_STAFF` | **Elena Rostova** | `rewards.support@demo.resolvehub.com` | `Password123!` | Starbucks Rewards & Loyalty Program |
| **3** | `SUPPORT_STAFF` | **David Kim** | `tech.support@demo.resolvehub.com` | `Password123!` | Mobile App, Order & Pay, POS Outages |
| **4** | `SUPPORT_STAFF` | **Sarah Jenkins** | `store.ops@demo.resolvehub.com` | `Password123!` | Retail Store Operations & Barista Quality |
| **5** | `SUPPORT_STAFF` | **Michael Chang** | `billing.support@demo.resolvehub.com` | `Password123!` | Card Billing, Double Debits & Reloads |
| **6** | `CUSTOMER` | **Sophia Martinez** | `sophia.martinez@demo.resolvehub.com` | `Password123!` | Gold Rewards Loyalty Regular |
| **7** | `CUSTOMER` | **Liam Chen** | `liam.chen@demo.resolvehub.com` | `Password123!` | Student Commuter & Mobile Order Regular |
| **8** | `CUSTOMER` | **Olivia Taylor** | `olivia.taylor@demo.resolvehub.com` | `Password123!` | Corporate Catering & Auto-Reload Member |
| **9** | `CUSTOMER` | **Noah Patel** | `noah.patel@demo.resolvehub.com` | `Password123!` | Drive-Thru & Cold Brew Regular |
| **10** | `CUSTOMER` | **Emma Wilson** | `emma.wilson@demo.resolvehub.com` | `Password123!` | New Loyalty Member & Drink Reviewer |



## 6. Notification System & Event Deduplication

Notifications are generated upon significant lifecycle events:
- **`TICKET_ASSIGNED`**: Dispatched to support staff upon ticket assignment.
- **`STATUS_UPDATED`**: Dispatched to the customer when their complaint advances.
- **`TICKET_RESOLVED`**: Dispatched to the customer prompting for satisfaction feedback.
- **`FEEDBACK_RECEIVED`**: Dispatched to assigned staff and admin when a customer reviews resolution quality.
- **`SLA_BREACH`**: Dispatched to staff and admins when a ticket breaches its deadline.

### Deduplication Idempotency
To prevent alert fatigue and notification spam during repeated automated scans, ResolveHub uses a unique constraint:
`CREATE UNIQUE INDEX uq_notifications_dedup ON notifications (recipient_id, complaint_id, notification_type);`
If a breach alert has already been issued for a complaint, subsequent scans cleanly ignore it.

---



## 7. Power BI Analytics & Business Intelligence Suite

ResolveHub delivers an enterprise business intelligence experience via Microsoft Power BI.

### 7.1 Master Power BI Report (`ResolveHub_PowerBI_Dashboard.pbix`)
The master Power BI report file is located in the repository at:
`powerbi/ResolveHub_PowerBI_Dashboard.pbix`

It connects directly to the Neon PostgreSQL analytical views and features four dedicated report pages:

```mermaid
graph TD
    A["ResolveHub_PowerBI_Dashboard.pbix"] --> B["Page 1: Executive Overview"]
    A --> C["Page 2: Complaint Analysis"]
    A --> D["Page 3: Staff Performance"]
    A --> E["Page 4: SLA & Breach Analysis"]

    B --> B1["Global KPIs, SLA Compliance %, Status Donut, Monthly Trends"]
    C --> C1["Category Bar Chart, Priority Matrix, Root Cause Breakdown"]
    D --> D1["Agent Workload, On-Time vs Late, CSAT Star Ratings"]
    E --> E1["Active Overdue Tickets, Breach Hours, High-Risk Queue"]
```

1. **Page 1: Executive Overview**:
   - Executive KPI cards: Total Complaints, Resolved Complaints, Active Overdue Tickets, Overall SLA Compliance Rate (%).
   - Monthly complaint volume trend line chart.
   - Status distribution breakdown.
2. **Page 2: Complaint Analysis**:
   - Ticket volume by Starbucks service category (Mobile App Bugs, Billing, Store Experience, etc.).
   - Priority distribution matrix (Urgent, High, Medium, Low).
   - Resolution duration distribution.
3. **Page 3: Support Staff Performance**:
   - Workload allocation per support staff member.
   - On-time vs. late resolutions per agent.
   - Average resolution hours and average customer satisfaction (CSAT) rating (1.0 to 5.0 stars).
4. **Page 4: SLA & Breach Analysis**:
   - Real-time SLA compliance tracking.
   - Active overdue complaint inspection table with remaining/breached duration.
   - Overdue ticket distribution by priority and assigned agent.

### 7.2 Core DAX Measures Used in Power BI
```dax
-- Total Complaints
Total Complaints = COUNTROWS(vw_complaints_master)

-- Total Resolved Complaints
Resolved Complaints = 
CALCULATE(
    COUNTROWS(vw_complaints_master),
    vw_complaints_master[status] IN {"RESOLVED", "CLOSED"}
)

-- Active Pending Complaints
Pending Complaints = 
CALCULATE(
    COUNTROWS(vw_complaints_master),
    NOT(vw_complaints_master[status] IN {"RESOLVED", "CLOSED", "REJECTED"})
)

-- Active Overdue Complaints
Active Overdue Complaints = 
CALCULATE(
    COUNTROWS(vw_complaints_master),
    vw_complaints_master[sla_performance_status] = "PENDING_OVERDUE"
)

-- Overall SLA Compliance Percentage
SLA Compliance % = 
VAR MetCount = CALCULATE(COUNTROWS(vw_complaints_master), vw_complaints_master[sla_performance_status] = "MET_SLA")
VAR ResolvedLateCount = CALCULATE(COUNTROWS(vw_complaints_master), vw_complaints_master[sla_performance_status] = "RESOLVED_LATE")
VAR TotalResolved = MetCount + ResolvedLateCount
RETURN
IF(TotalResolved > 0, DIVIDE(MetCount, TotalResolved, 0) * 100, 100)

-- Average Resolution Duration in Hours
Avg Resolution Hours = 
AVERAGEX(
    FILTER(vw_complaints_master, NOT(ISBLANK(vw_complaints_master[resolution_duration_hours]))),
    vw_complaints_master[resolution_duration_hours]
)

-- Average Customer CSAT Rating
Average CSAT Rating = 
AVERAGEX(
    FILTER(vw_complaints_master, NOT(ISBLANK(vw_complaints_master[customer_rating]))),
    vw_complaints_master[customer_rating]
)
```

### 7.3 Opening the Power BI Desktop Report (.pbix)
1. **Download or Locate the Report File**:
   - The master report file is stored at `powerbi/ResolveHub_PowerBI_Dashboard.pbix` in the project root.
   - It can also be downloaded directly from the web application by clicking **"Download Power BI Report (.pbix)"** on the **Reports & Business Intelligence** page.
2. **Inspect in Power BI Desktop**:
   - Open **Microsoft Power BI Desktop**.
   - Select **File $\rightarrow$ Open report** and choose `ResolveHub_PowerBI_Dashboard.pbix`.
   - Explore all four completed analytical report pages:
     1. **Executive Overview**
     2. **Complaint Analysis**
     3. **Staff Performance**
     4. **SLA & Breach Analysis**
3. **Refresh with Live Data**:
   - Click **Transform Data $\rightarrow$ Data source settings** to update your Neon PostgreSQL host and credentials if connecting to your custom database instance.
   - Click **Refresh** to query your PostgreSQL database views (`vw_*`) in real time.

---






<div align="center">
  <sub>ResolveHub &copy; 2026. Built with Spring Boot, React, PostgreSQL, and Power BI. Fictional Starbucks demonstration for academic and technical evaluation.</sub>
</div>