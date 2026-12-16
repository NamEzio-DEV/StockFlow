# Sơ đồ CSDL

```mermaid
erDiagram
    roles ||--o{ users : has
    categories ||--o{ products : has
    warehouses ||--o{ stock_transactions : has
    warehouses ||--o{ stock_balances : holds
    suppliers ||--o{ stock_transactions : supplies
    users ||--o{ stock_transactions : creates
    stock_transactions ||--|{ stock_transaction_details : contains
    products ||--o{ stock_transaction_details : appears_in
    products ||--o{ stock_balances : stocked_as
```

- `stock_transactions.transaction_type`: `IN`, `OUT`, `ADJUST`.
- `stock_transactions.status`: `DRAFT`, `CONFIRMED`, `CANCELLED`.
- `stock_transaction_details.quantity`: dương với nhập/xuất; khác 0 (âm được) với điều chỉnh.
- `stock_balances.quantity_on_hand >= 0` (ràng buộc `CHECK`).
- Cột bổ sung so với phác thảo: `stock_transactions.cancelled_at`.
