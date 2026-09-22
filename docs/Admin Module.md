# Admin Module

Administrators select **Admin Login** from the landing screen and authenticate with a username and password.

| Screen | Purpose |
| --- | --- |
| Dashboard | Sales, order, product, and stock metrics. |
| Products / Categories | Catalog maintenance. |
| Inventory | Stock, threshold, and calculated status. |
| Orders | All orders and status changes. |
| Notifications | Operational alerts and read state. |
| Reports | Sales summary and best sellers. |
| Profile | Password change for the signed-in user. |

`AdminDao` verifies stored BCrypt hashes. The initial account is documented in [[Setup Guide]]. Also see [[Security]] and [[Product Management]].
