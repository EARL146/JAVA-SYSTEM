# Product Management

Administrators manage products from the **Products** screen.

| Field | Rule |
| --- | --- |
| Name | Required. |
| Category | Existing category required. |
| Price | Greater than zero. |
| Stock and threshold | Zero or greater. |
| Status | `ACTIVE` or `INACTIVE`. |
| Image path | Stored only; not currently rendered by the UI. |

Inactive products are excluded from the student catalog. Products used in orders cannot be deleted, and categories used by products cannot be deleted because of database constraints.

See [[Inventory Management]] and [[Database Tables]].
