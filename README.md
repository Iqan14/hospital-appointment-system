# Hospital Appointment System (Assignment 5: SOLID, Swing GUI, Demo)

**Course:** Software Design & Analysis (CS3004), FAST-NUCES
**Student:** Syed Muhammad Iqan Hashmi, 24P-0503, BCS-9A
**Project:** Hospital Appointment System (same project as Assignments 1 to 4)

## Packages and classes
| Package | Classes |
|---|---|
| `model` | `User` (abstract), `Patient`, `Receptionist`, `Doctor`, `Administrator`, `Department`, `Schedule`, `TimeSlot`, `Appointment`, `ConsultationNote`, `Payment`, `Receipt`, `PaymentGateway`, `PaymentProcessor` (interface, new), `Notification` (abstract), `EmailNotification`, `SMSNotification`, `PushNotification` (new), `Report`, `Exportable` (interface) |
| `service` | `HospitalRepository`, `SampleData`, `AuthService`, `DoctorService`, `AppointmentService`, `NotificationService`, `FeeCalculator`, `ReportService`, `InputValidator`, `OperationResult` |
| `ui` (Swing) | `MainFrame`, `LoginPanel`, `BookingPanel`, `AppointmentsPanel`, `DoctorPanel`, `AdminPanel`, `UiHelper`, `LoginListener` |
| `main` | `Main` (composition root, starts the GUI) |

## How to run the GUI
1. Eclipse: create a Java project (JDK 8 or newer), copy the `src` folder into it.
2. Right-click `src/main/Main.java` > **Run As > Java Application**.
3. Command line: `javac -d out src/model/*.java src/service/*.java src/ui/*.java src/main/*.java` then `java -cp out main.Main`.

Demo logins (e-mail / password): patient `ali@mail.com / ali123`, `zainab@mail.com / zain123`; doctor `hina@hospital.pk / doc123`; receptionist `bilal@hospital.pk / rec123`; administrator `nida@hospital.pk / admin123`.
The system clock is simulated: "now" is 2026-11-22 08:00, slots exist for 2026-11-22 to 2026-11-28.

## GUI screens (one window, tabs)
Login / Register, Find & Book, Appointments (cancel, reschedule), Doctor Desk (daily list, consultation notes), Administration (reports, activate/deactivate users). Each role sees only the tabs returned by `User.getAllowedScreens()`.

## SOLID summary
- **SRP:** `AppointmentController` (data, search, booking rules, fees, notifications, reports) was split into `HospitalRepository`, `DoctorService`, `AppointmentService`, `FeeCalculator`, `NotificationService`, `ReportService`, `AuthService`; sample data left `Main`; the console menu became the `ui` package.
- **OCP:** the `if (defaultChannel.equals("SMS"))` choice in `sendNotification()` was replaced by polymorphism (`Notification.getChannelName()` / `createFor()`); the new `PushNotification` subclass was added without editing `Notification`, `EmailNotification`, `SMSNotification`, `NotificationService` or any GUI class.
- **DIP:** `NotificationService`, `AppointmentService`, `Payment` and `MainFrame` receive their collaborators through constructors and depend on abstractions (`Notification`, `PaymentProcessor`); only `Main` uses `new` for concrete classes.
- **LSP and ISP:** checked, not applied (no violation / no fat interface in this project); reasons are in the report.

## Screenshots
Add at least 3 screenshots of your running GUI here (login, booking, appointments, doctor desk, administration), for example `docs/login.png`:

![Login](docs/login.png)
![Booking](docs/booking.png)
![Appointments](docs/appointments.png)

Class diagram: `docs/class-diagram.png` (source `docs/class-diagram.dot`). Service-layer check: `tests/ServiceSmokeTest.java`.
