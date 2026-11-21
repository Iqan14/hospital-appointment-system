# Hospital Appointment System (Console Version)

**Course:** CS3004 Software Design and Analysis, Assignment 4 (Fall-2026)
**Student:** Syed Muhammad Iqan Hashmi
**Reg. No:** 24P-0503 (BS CS 9A)

Java console implementation of the Hospital Appointment System designed in Assignments 1-3.
Only core Java is used (no outside libraries or frameworks).

## Classes

Package `model`
- `User` (abstract) - parent of all system users
- `Patient`, `Receptionist`, `Doctor`, `Administrator` - children of `User`
- `Department` - groups doctors
- `Schedule` - working hours of a doctor, creates the time slots
- `TimeSlot` - one bookable period (FREE / BOOKED)
- `Appointment` - booking of one slot for one patient and doctor
- `ConsultationNote` - notes of a completed appointment
- `Payment`, `Receipt`, `PaymentGateway` - online payment of the fee
- `Notification` (abstract), `EmailNotification`, `SMSNotification` - confirmation messages
- `Report` - appointment report for a period
- `Exportable` (interface) - implemented by `Receipt` and `Report`
- `AppointmentController` - holds the booking rules (search, book, cancel, reschedule, notify)

Package `main`
- `Main` - text menu that runs the program

## How to run (Eclipse)

1. File > New > Java Project, name it `HospitalAppointmentSystem`.
2. Copy the `src` folder of this repository into the project (the packages `model` and `main` appear under `src`).
3. Right-click `src/main/Main.java` > Run As > Java Application.
4. Use the menu in the Console view. Demo logins:
   - Patient: `ali@mail.com` / `ali123` (or `sara@mail.com` / `sara123`)
   - Doctor: `hina@hospital.pk` / `doc123`
   - Receptionist: `bilal@hospital.pk` / `rec123`
   - Administrator: `nida@hospital.pk` / `admin123`
5. Sample doctors are D1, D2, D3; slots exist for 2026-11-22, 2026-11-23 and 2026-11-24 (slot ids look like `D1-S5`).

## How to run (command line)

    javac -d bin src/model/*.java src/main/*.java
    java -cp bin main.Main
