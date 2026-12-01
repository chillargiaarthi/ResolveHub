# ResolveHub – Customer Complaint & Service Request Management Platform

## Starbucks Demo Environment

> [!IMPORTANT]
> **Disclaimer**
>
> This project is a fictional academic and portfolio demonstration simulating how a large coffeehouse and retail organization, such as **Starbucks**, could manage customer complaints, support staff assignments, service-level agreements (SLAs), customer feedback, and business reporting.
>
> ResolveHub is an independent software project developed solely for academic and technical evaluation. It is **not affiliated with, endorsed by, or an official product of Starbucks Corporation**.

---

## Table of Contents

1. [Executive Overview & Business Problem](#1-executive-overview--business-problem)
2. [System Architecture](#2-system-architecture)
3. [Technology Stack](#3-technology-stack)
4. [Database Architecture & Flyway Migrations](#4-database-architecture--flyway-migrations)
5. [Starbucks Demo Organization Accounts](#5-starbucks-demo-organization-accounts)
6. [Notification System](#6-notification-system)
7. [Power BI Analytics & Business Intelligence](#7-power-bi-analytics--business-intelligence)

---

## 1. Executive Overview & Business Problem

In retail and hospitality businesses, customer complaints can become difficult to manage when requests are scattered across different communication channels. Delayed responses, missed deadlines, and limited visibility into support performance can affect customer satisfaction.

**ResolveHub** is a web-based complaint and service request management system designed to organize and simplify this process.

### Key Features

- **Customer Portal:** Customers can register complaints, select categories and priorities, track complaint status, view updates, and submit feedback after resolution.
- **Support Staff Portal:** Support staff can view assigned complaints, update their status, and manage resolution progress.
- **Administrator Dashboard:** Administrators can manage users, assign complaints, monitor workloads, and track SLA performance.
- **Business Intelligence:** Power BI reports provide insights into complaint trends, staff performance, customer feedback, and SLA compliance.

---

## 2. System Architecture

ResolveHub follows a three-tier application architecture, with Power BI providing a separate analytics layer.

```mermaid
flowchart TD
    A["React Frontend"] --> B["Spring Boot REST API"]
    B --> C["Spring Security & JWT Authentication"]
    B --> D["Business Logic & Services"]
    D --> E["PostgreSQL Database"]
    E --> F["Analytical SQL Views"]
    F --> G["Microsoft Power BI"]
```

### Architecture Overview

1. **Frontend:** React provides the user interface for customers, support staff, and administrators.
2. **Backend:** Spring Boot handles application logic, REST APIs, authentication, complaint management, and notifications.
3. **Database:** PostgreSQL stores user accounts, complaints, categories, activities, feedback, and notifications.
4. **Analytics:** PostgreSQL analytical views provide data for Power BI reports.

---

## 3. Technology Stack

| Layer                 | Technology                  | Version        | Purpose                                  |
| --------------------- | --------------------------- | -------------- | ---------------------------------------- |
| Backend Language      | Java                        | 17             | Backend development                      |
| Backend Framework     | Spring Boot                 | 3.3.5          | REST APIs and application logic          |
| Security              | Spring Security & JJWT      | 6.x / 0.12.5   | JWT authentication and role-based access |
| ORM                   | Spring Data JPA / Hibernate | 6.5+           | Database operations                      |
| Connection Pooling    | HikariCP                    | 5.1.0          | Database connection management           |
| Database Migrations   | Flyway                      | 10.11.1        | Version-controlled schema changes        |
| Database              | PostgreSQL (Neon Cloud)     | 16+            | Relational data storage                  |
| Frontend              | React                       | 18.2.0         | User interface                           |
| Language & Build Tool | TypeScript / Vite           | 5.2.2 / 5.4.21 | Type safety and frontend development     |
| Styling               | Tailwind CSS                | 3.4.1          | Responsive UI styling                    |
| Icons                 | Lucide React                | 0.344.0        | Interface icons                          |
| HTTP Client           | Axios                       | 1.6.7          | Frontend-to-backend communication        |
| Business Intelligence | Microsoft Power BI          | Desktop        | Data visualization and reporting         |

---

## 4. Database Architecture & Flyway Migrations

ResolveHub uses **PostgreSQL** to store application data. Flyway manages database schema changes through versioned SQL migration files.

### 4.1 Main Database Entities

- **Users:** Stores customer, support staff, and administrator account information.
- **Roles:** Defines the different access levels in the application.
- **Categories:** Stores complaint categories and their associated SLA targets.
- **Complaints:** Stores complaint details, status, priority, assignment, and resolution information.
- **Complaint Activities:** Maintains a history of complaint updates.
- **Feedback:** Stores customer ratings and comments.
- **Notifications:** Stores notifications generated by application events.

### 4.2 Flyway Migrations

| Migration                                    | Purpose                                                  |
| -------------------------------------------- | -------------------------------------------------------- |
| `V1__init_schema.sql`                        | Creates the main database tables and relationships.      |
| `V2__seed_initial_data.sql`                  | Adds application roles and default complaint categories. |
| `V3__create_analytics_views.sql`             | Creates SQL views for Power BI reporting.                |
| `V4__fix_timestamps_and_analytics_views.sql` | Corrects timestamp handling and analytics calculations.  |

### 4.3 Analytical Database Views

The following views provide data for Power BI reports:

- **`vw_complaints_master`** – Complaint details, status, priority, resolution duration, SLA performance, and customer ratings.
- **`vw_staff_performance`** – Staff workload, resolved complaints, SLA performance, and customer ratings.
- **`vw_category_monthly_trends`** – Monthly complaint trends by category and priority.
- **`vw_sla_metrics`** – Overall SLA compliance and average resolution metrics.

---

## 5. Starbucks Demo Organization Accounts

ResolveHub includes **10 demo accounts** to demonstrate different roles and workflows.

| #  | Role          | Name            | Email                                 |
| -- | ------------- | --------------- | ------------------------------------- |
| 1  | Admin         | Marcus Vance    | `admin@demo.resolvehub.com`           |
| 2  | Support Staff | Elena Rostova   | `rewards.support@demo.resolvehub.com` |
| 3  | Support Staff | David Kim       | `tech.support@demo.resolvehub.com`    |
| 4  | Support Staff | Sarah Jenkins   | `store.ops@demo.resolvehub.com`       |
| 5  | Support Staff | Michael Chang   | `billing.support@demo.resolvehub.com` |
| 6  | Customer      | Sophia Martinez | `sophia.martinez@demo.resolvehub.com` |
| 7  | Customer      | Liam Chen       | `liam.chen@demo.resolvehub.com`       |
| 8  | Customer      | Olivia Taylor   | `olivia.taylor@demo.resolvehub.com`   |
| 9  | Customer      | Noah Patel      | `noah.patel@demo.resolvehub.com`      |
| 10 | Customer      | Emma Wilson     | `emma.wilson@demo.resolvehub.com`     |

These accounts are intended for demonstration purposes only. Demo login options are available through the application.

---

## 6. Notification System

ResolveHub includes an in-app notification system that informs users about important complaint-related activities.

Notifications cover events such as:

- **Ticket Assigned:** Notifies support staff when a complaint is assigned to them.
- **Status Updated:** Informs customers when their complaint status changes.
- **Ticket Resolved:** Notifies customers when their complaint is resolved.
- **Feedback Received:** Notifies relevant staff and administrators when customers submit feedback.
- **SLA Breach:** Alerts relevant staff and administrators about complaints that breach their SLA deadline.

### Notification Deduplication

ResolveHub uses a database uniqueness constraint to help prevent duplicate notifications for the same recipient, complaint, and notification type.

This helps avoid repeated alerts when automated checks run more than once.

---

## 7. Power BI Analytics & Business Intelligence

ResolveHub integrates **Microsoft Power BI** to provide visual reports that help administrators understand complaint trends and support performance.

### 7.1 Power BI Report

The project includes a Power BI report:

`ResolveHub_PowerBI_Dashboard.pbix`

Repository location:

`powerbi/ResolveHub_PowerBI_Dashboard.pbix`

The report contains four pages:

| Report Page           | Main Purpose                                                        |
| --------------------- | ------------------------------------------------------------------- |
| Executive Overview    | Overall complaint statistics, SLA compliance, and monthly trends.   |
| Complaint Analysis    | Complaint categories, priority distribution, and resolution trends. |
| Staff Performance     | Staff workload, resolution performance, and customer ratings.       |
| SLA & Breach Analysis | SLA compliance, overdue complaints, and breach monitoring.          |

### 7.2 Opening the Power BI Report

1. Locate the PBIX file in the `powerbi` folder.
2. Open Microsoft Power BI Desktop.
3. Open the report file.
4. Explore all four report pages.

To refresh the report using your own database, configure the PostgreSQL data source settings with your database connection details and refresh the report. The required analytical views must be available in that database.

---

\<div align="center">   \<sub>ResolveHub © 2026. Built with Java, Spring Boot, React, PostgreSQL, and Microsoft Power BI. Fictional Starbucks demonstration for academic and technical evaluation.\</sub> \</div>
