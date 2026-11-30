# Community Food Rescue and Distribution Network

Team 2 final project. This is the **shared core** of the app: the full domain model, login and security,
the five workflows, reports and sample data. The Swing screens plug into it.

## Run it

Open the folder in NetBeans as a **Maven project** (or any IDE), Java 17 or newer.

    mvn test                              # 39 tests: login, permissions, validation, inventory, statuses, workflows
    mvn compile exec:java -Dexec.mainClass=com.foodrescue.Main   # console demo of all 5 workflows

## Demo accounts (password for all: `Password123`)

| Enterprise | Username | Role |
|---|---|---|
| System | `sysadmin` | System Administrator |
| Network | `netadmin` | Network Administrator |
| Food Supplier | `supplieradmin` | Enterprise Administrator |
| | `orgadmin.restaurant`, `orgadmin.grocery` | Organization Administrator |
| | `restaurant.manager` | Restaurant Manager (Restaurant Partner A) |
| | `grocery.clerk` | Grocery Inventory Clerk (Grocery Partner A) |
| Food Bank | `bankadmin` | Enterprise Administrator |
| | `orgadmin.bank`, `orgadmin.center` | Organization Administrator |
| | `donation.coordinator` | Donation Coordinator |
| | `inventory.manager` | Inventory Manager |
| | `distribution.coordinator` | Distribution Coordinator |
| | `delivery.coordinator` | Delivery and Volunteer Coordinator |
| Food Recipient | `recipientadmin` | Enterprise Administrator |
| | `orgadmin.shelter_a`, `orgadmin.shelter_b` | Organization Administrator |
| | `shelter.manager.a`, `shelter.manager.b` | Shelter Manager |
| | `shelter.intake.a`, `shelter.intake.b` | Shelter Intake Coordinator |

All four food bank roles work at Central Community Food Bank. The Distribution Center has only an organization admin for now.

## Package map

| Package | What is inside |
|---|---|
| `model.org` | `Ecosystem`, `Network`, `Enterprise` (abstract) + 3 subclasses, `Organization` |
| `model.role` | `Role` (abstract) + 12 role classes, `WorkAreaContext` |
| `model.user` | `User`, `Session` |
| `model.food` | `FoodItem`, `Donation`, `Inventory` |
| `model.request` | `WorkRequest` (abstract) + 4 request types, `RequestStatus`, `WorkQueue` |
| `model.delivery` | `Volunteer`, `Delivery` |
| `security` | `AuthService`, `AccessPolicy`, `PasswordUtil`, `UserDirectory` |
| `service` | `WorkflowService` (the 5 workflows), `ReportService` |
| `util` | `Validator`, `DataSeeder` (Java Faker) |
| `ui` | `PlaceholderPanel` (temporary screen) |

## How the screens plug in

1. Login screen calls `authService.login(username, password)` and gets a `Session`.
2. Main window calls `session.getUser().getRole().createWorkArea(new WorkAreaContext(user, user.getOrganization(), user.getEnterprise(), ecosystem))`
   and shows the returned `JPanel`.
3. **Each role owner replaces the placeholder** inside their own role class
   (for example `ShelterManagerRole.createWorkArea` returns `new ShelterManagerPanel(context)`).
   Put your panels in your own package, for example `ui.supplier`, `ui.bank`, `ui.recipient`, `ui.admin`.
4. Panels call `WorkflowService` for every action. Do not change inventory or statuses directly.

## WorkflowService cheat sheet

| Workflow | Methods | Who |
|---|---|---|
| 1 Donation | `submitDonation`, `acceptDonation`, `rejectDonation` | supplier user, Donation Coordinator |
| 2 Collection | `assignPickup`, `startPickup`, `completeCollection` | Delivery Coordinator, Inventory Manager |
| 3 Requests | `submitFoodRequest`, `allocate`, `rejectFoodRequest` | Shelter Manager, Distribution Coordinator |
| 4 Delivery | `assignDelivery`, `startDelivery`, `confirmDelivery` | Delivery Coordinator, Shelter Intake Coordinator |
| 5 Redistribution | `requestRedistribution`, `approveRedistribution`, `completeRedistribution` | Shelter Managers |

Errors to catch and show in the UI: `IllegalArgumentException` (bad input), `SecurityException` (wrong role),
`InvalidStatusTransitionException` (wrong step), `InventoryException` (not enough food),
`AuthenticationException` (bad login).

Lists for tables: `organization.getWorkQueue().getByType(FoodRequest.class)`, `organization.getInventory().getItems()`,
`organization.getAvailableVolunteers()`. Report numbers: `new ReportService().summary(ecosystem)`.

## Team rules

- Do not change classes in `model`, `security` or `service` without telling the team (open a pull request).
- Validate input with `Validator` and show errors in the UI, never stack traces.
- Keep the look from the UI guide deck: same colors, top bar, left menu and status chips.
