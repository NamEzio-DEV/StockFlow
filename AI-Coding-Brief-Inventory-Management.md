# AI Coding Brief Inventory Management Desktop Application

Use this document as the project specification when generating the application. Build a working, beginner-friendly Java desktop inventory management system that can be run locally after the database is configured. Follow the requirements below, make reasonable small decisions without asking unnecessary questions, and explain any assumptions in the README.

## 1. Project Goal

Create a desktop application for managing products, warehouses, suppliers, stock receipts, stock issues, and inventory balances. The project is for a Java course assignment, so the code must be clear, organized, demonstrable, and suitable for a student to explain.

## 2. Required Technology

- Java (use a current LTS version and document the exact version).
- Java Swing for all user interfaces. Do not build a web application.
- Maven for dependency and build management.
- MySQL as the default database.
- JDBC for database access.
- Flyway for versioned database migrations.
- `PreparedStatement` for parameterized SQL. Never concatenate user input into SQL.

Keep database connection settings outside source code. Provide a safe example configuration file with placeholder values and document how to provide local credentials.

## 3. Features

### Authentication

- Login with username and password.
- Reject invalid credentials with a clear message and keep the user on the login screen.
- Provide a demo account for local development and document its credentials in the README.
- Store password hashes, not plaintext passwords.
- Implement role-based access control (RBAC) with the roles `ADMIN` and `STAFF`. Do not treat roles as display-only labels; enforce the permissions below in the application.
- Show the signed-in user and provide a logout action.

### Role and Permission Rules

| Feature/action | `ADMIN` | `STAFF` |
|---|---:|---:|
| View dashboard and inventory balances | Yes | Yes |
| Search/view products, categories, suppliers, warehouses | Yes | Yes |
| Create/edit/deactivate products and categories | Yes | No |
| Create/edit/deactivate suppliers and warehouses | Yes | No |
| Create and edit own draft receipt/issue | Yes | Yes |
| Confirm own draft receipt/issue | Yes | Yes |
| View transaction history and details | Yes | Yes |
| Cancel a confirmed transaction / create adjustment | Yes | No |
| View basic inventory and transaction summaries | Yes | Yes |
| Create/edit/deactivate users and assign roles | Yes | No |
| Change own password and log out | Yes | Yes |

For every denied action, hide or disable the related menu/button and also reject the action in the controller/service layer with a clear message. UI visibility alone is not authorization. The service must use the authenticated user and role from the active session; never trust a role or user ID supplied by a form. Record `created_by`, `confirmed_by`, and cancellation/adjustment reasons where applicable. Prevent deactivating or demoting the last active administrator. A user may create and confirm only their own drafts; admins may view all drafts and transactions. If this ownership rule is too complex for the course scope, document the simplification and apply it consistently.

### User and Access Management Features

Implement an admin-only **User Management** screen with a `JTable` and search. Admins must be able to create staff accounts, edit name and contact details, assign `ADMIN` or `STAFF`, activate/deactivate accounts, and reset a user's password. Require confirmation before deactivation. Prevent an admin from deactivating or demoting the last active admin. Do not physically delete users referenced by transactions.

Implement **Change My Password** for both roles. Require the current password, a new password, and confirmation of the new password; validate them and store only a secure password hash. Admin password reset should require the admin to set a temporary password or initiate a documented reset flow; never reveal an existing password. Add logout and display the signed-in user's name and role in the main window.

On successful login, create an application session containing the authenticated user ID, display name, and role. Every protected action must check this session in the controller/service layer. Do not accept a role or actor ID from form input as proof of authorization. Show a clear access-denied message and leave data unchanged when the user lacks permission. The admin-only navigation and controls should be hidden or disabled for staff as a usability aid, in addition to service-layer checks.

### Master Data Management

Provide list, create, edit, delete/deactivate, search, and clear-form actions for:

- Products
- Categories
- Suppliers
- Warehouses
- Users and roles (admin only)

Use Swing `JTable` for lists. Selecting a row should populate the form for editing. Refresh the list after successful changes. Ask for confirmation before deleting. Prefer deactivation over physical deletion when a record is referenced by transactions.

### Stock Operations

- Create stock receipt drafts with a warehouse, supplier, date, note, and one or more product lines.
- Create stock issue drafts with a warehouse, recipient, date, note, and one or more product lines.
- Create inventory adjustment transactions with a reason and positive or negative quantity changes.
- Support transaction states `DRAFT`, `CONFIRMED`, and `CANCELLED`.
- Draft transactions must not change inventory balances.
- Confirming a receipt increases stock; confirming an issue decreases stock.
- Reject an issue that would make stock negative.
- Update transaction status, transaction lines, and stock balances atomically in a database transaction.
- Do not allow confirmed transactions to be silently edited or deleted. Use cancellation or an adjustment with an audit trail.
- Show transaction details and search transactions by code, type, date range, warehouse, and status.

### Inventory and Reports

- Display on-hand quantity by product and warehouse.
- Search inventory by product SKU/name and warehouse.
- Highlight products at or below their minimum stock level.
- Provide basic date-range summaries for receipts, issues, and current inventory.

### User Experience and Validation

- Main window with a clear title, menu or toolbar, navigation, and consistent layout.
- Use clear labels and buttons, appropriate numeric/date fields, `JOptionPane` messages, and confirmation dialogs for deletion.
- Validate required fields, string lengths, unique codes, valid dates, positive prices, and valid quantities before saving.
- Display useful errors for database connection failures, invalid login, duplicate codes, missing records, and query failures. Do not crash on routine errors.
- Refresh affected tables after create, edit, delete, confirm, or cancel operations.

## 4. Database Design

Create at least the following tables with primary keys, foreign keys, unique constraints, and useful indexes:

1. `roles`: `role_id`, `role_name`, `description`
2. `users`: `user_id`, `role_id`, `username`, `password_hash`, `full_name`, `phone`, `is_active`, `created_at`
3. `categories`: `category_id`, `category_name`, `description`, `is_active`
4. `products`: `product_id`, `category_id`, `sku`, `product_name`, `unit`, `barcode`, `default_price`, `min_stock`, `is_active`, `created_at`
5. `suppliers`: `supplier_id`, `supplier_code`, `supplier_name`, `phone`, `email`, `address`, `is_active`
6. `warehouses`: `warehouse_id`, `warehouse_code`, `warehouse_name`, `address`, `is_active`
7. `stock_transactions`: `transaction_id`, `transaction_code`, `transaction_type`, `transaction_date`, `warehouse_id`, `supplier_id` (nullable except for receipts), `recipient_name`, `status`, `note`, `created_by`, `created_at`, `confirmed_by`, `confirmed_at`, `cancelled_by`, `cancelled_at`, `cancellation_reason`
8. `stock_transaction_details`: `detail_id`, `transaction_id`, `product_id`, `quantity`, `unit_price`, `line_note`
9. `stock_balances`: `warehouse_id`, `product_id`, `quantity_on_hand`, `updated_at`; use (`warehouse_id`, `product_id`) as a composite primary key.

Use transaction types `IN`, `OUT`, and `ADJUST`. Use a suitable decimal type for money and an appropriate decimal or integer type for quantities. Add database constraints where practical. Keep transaction history as the source of audit information; `stock_balances` is the current per-warehouse balance for fast lookup.

## 5. Migrations and Example Database

The project must be reproducible on another computer from a clean checkout. Do not rely on a database dump that exists only on the developer's machine.

- Put Flyway SQL migrations under `src/main/resources/db/migration/`.
- `V1__create_schema.sql` creates all tables, keys, constraints, and indexes.
- `V2__seed_example_data.sql` inserts coherent demo data: roles, a documented demo user, categories, products, suppliers, warehouses, and example receipt/issue transactions with matching initial balances.
- Add later schema changes as new versioned migrations. Never edit a migration that has already been shared or applied; add a new version instead.
- Configure Flyway so the documented Maven command can locate the migration files.
- Document that the target MySQL server must be installed and an empty database such as `quanlykho_example` must exist before migration, unless the chosen setup explicitly creates it.
- Document database URL, username, and password configuration without committing real credentials.
- The README must include the exact setup and migrate steps, including `mvn flyway:migrate`, and the steps to build and launch the application.

## 6. Suggested Project Structure

```text
inventory-management/
├── pom.xml
├── README.md
├── src/main/java/<package>/
│   ├── Main.java
│   ├── config/       # Database and application configuration
│   ├── model/        # Product, Supplier, Warehouse, Transaction, etc.
│   ├── dao/          # JDBC queries and persistence
│   ├── service/      # Inventory rules and transaction workflows
│   ├── controller/  # Coordinates view actions and services
│   ├── view/         # Swing windows, forms, dialogs, and table models
│   └── util/         # Validation, formatting, and shared helpers
└── src/main/resources/
    ├── db/migration/ # Flyway migration and sample-data SQL files
    └── images/       # Optional icons
```

Keep SQL out of Swing view classes. Keep business rules out of table rendering code. Use try-with-resources for JDBC connections, statements, and result sets. Use clear class and method names, small classes with focused responsibilities, and comments for non-obvious business rules.

## 7. Implementation Order

Build in small, runnable steps and keep the project compiling after each step:

1. Create Maven project structure, configuration, README, and Flyway migrations.
2. Implement JDBC connection handling and login with role-aware navigation.
3. Implement CRUD screens for categories, products, suppliers, and warehouses.
4. Implement draft receipts and confirmation that updates balances atomically.
5. Implement draft issues, stock validation, confirmation, and cancellation rules.
6. Implement inventory search, low-stock view, transaction history, and basic summaries.
7. Add validation, useful error messages, and polish the Swing layouts.

Before finishing, provide a concise list of created files, database setup instructions, demo login, and known limitations. Do not leave core flows as TODOs or fake buttons. If a feature cannot be completed, identify it clearly and keep the rest of the application runnable.

## 8. Acceptance Checklist

- A new developer can create an empty database, configure credentials, run `mvn flyway:migrate`, and receive the schema plus sample data.
- The application builds and launches using the documented commands.
- Login works with the documented demo user and rejects invalid credentials.
- CRUD, search, selection-to-edit, delete confirmation, and refresh work for master data.
- Draft transactions do not affect stock; confirmed receipts/issues update stock exactly once.
- Issues cannot reduce stock below zero; invalid transactions provide clear feedback.
- Database exceptions do not terminate the application unexpectedly.
- The code is layered, uses JDBC `PreparedStatement`, closes resources, and keeps SQL out of views.
