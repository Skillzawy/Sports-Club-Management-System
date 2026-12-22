# 🏆 Kinetix — Sports Club Management System

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-25A162?style=for-the-badge&logo=junit5&logoColor=white)

A Java desktop management system built with Maven for sports club operations. It combines a custom-styled dashboard GUI with a modular object-oriented domain model, custom exception handling, and JUnit payment validation tests.

---

## 📸 Preview

<img width="1918" height="1017" alt="DashBoard.png" src="https://github.com/user-attachments/assets/4758340f-3636-4af4-ba41-f10a41833d04" />

---

## ✨ Features

- **Dashboard & Reporting:** Summary cards for members, coaches, activities, and grounds, plus capacity breakdowns, sport category tracking, and revenue reports.
- **Club Operations:** Management dialogs and workflows for members, coaches, sports activities, playgrounds, time slots, schedules, reservations, and payments.
- **OOP Architecture:**
  - **Abstract Classes:** `Person`, `SportActivity`
  - **Interfaces:** `Payable`, `Bookable`
  - **Inheritance & Polymorphism:** `TeamSport`, `IndividualSport`, `SportsMember`, `ClubAdmin`, overridden `displayInfo()`, and overloaded `schedulesOf()`
  - **Generics:** Custom generic sorting using `Comparable` and `Comparator` (`MonthlyRevenueComparator`)
- **Custom Exception Handling:** Structured `ClubException` hierarchy covering invalid payments, full activities, unavailable grounds, and schedule conflicts.
- **Unit Testing:** JUnit test cases verifying valid, invalid, zero, and negative payment validation rules.

---

## 📂 Project Structure

```text
FinalProject/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/          # Domain classes, managers, exceptions, UI/dialogs
    │   └── resources/     # Custom CSS, fonts, and dashboard graphics
    └── test/
        └── java/          # JUnit test suites
```

---

## 🚀 Getting Started

### Prerequisites

- **Java JDK** (compatible with the project's Maven compiler settings)
- **Apache Maven**

### Build & Test

```bash
cd FinalProject
mvn clean test
mvn package
```

### Run the Application

Run the packaged JAR or launch directly from your IDE using `DashboardLauncher` or `ClubDashboardApp`.

---

## 👥 Team & Context

Developed collaboratively as an Object-Oriented Programming course project at **Ain Shams University**.

| Team Member | Main Contributions |
| :--- | :--- |
| **Marcelino Samir** | Club management, Admin workflows, and Person/Member/Coach hierarchy |
| **Catherine Albert** | Sports activities, Sport subtypes, and Revenue comparison |
| **Yassmeen Mohamed** | Exceptions hierarchy, Testing, and GUI support |
| **Mina Hani** | Reservations, Schedules, Payments, Playgrounds, Time slots, and GUI |
