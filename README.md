# Employee Payroll System — PT Berkah Nusantara Finance (BNF)

A desktop-based Employee Payroll Management System built with **Java Swing** and **Object-Oriented Programming (OOP)** principles, designed with zero external UI or PDF libraries.

## Overview
Manual payroll processing is prone to calculation errors—especially when managing different employee tiers, overtime rates, insurance deductions, and tax thresholds. This application automates the full workflow from employee data entry and real-time salary calculation to CSV archiving and print-ready payslips.

## Key Features
- **Tiered Employment Rules:**
  - **Permanent (`KaryawanTetap`):** Position allowance + Rp 35,000/hour overtime.
  - **Contract (`KaryawanKontrak`):** Transportation allowance + Rp 25,000/hour overtime.
  - **Intern (`KaryawanMagang`):** No allowance, Rp 15,000/hour overtime, exempt from BPJS & PPh 21.
- **Real-Time Automated Deductions:**
  - **BPJS (3%):** Automatically calculated from base salary.
  - **PPh 21 (5%):** Automatically applied to gross income exceeding the Rp 4,500,000 monthly PTKP threshold.
  - **Custom Deductions:** Optional manual deductions (e.g., cash advances or penalties).
- **Input Validation & Custom Exception:** Prevents blank fields, invalid number formats, and duplicate NIP entries using `InputTidakValidException`.
- **Full CRUD, Search, Filter & Live Dashboard:** Includes 4 real-time summary cards (Total Employees, Total Payroll, Total Overtime, Storage Status) separated from filtered table views.
- **CSV Persistence & Reporting:** Auto-saves to a 13-column `data_gaji.csv` file (backward-compatible with 11-column legacy CSVs) plus custom CSV report export.
- **Custom Visual Payslip Generator:** Rendered purely with Java `Graphics2D`, featuring automatic Indonesian amount-in-words (*Terbilang*), 2x high-resolution PNG export, and 1-page auto-scaled PDF/Print output.

## Project Structure
```text
src/
├── exception/
│   └── InputTidakValidException.java   # Custom checked exception for input validation
├── model/
│   ├── CetakSlip.java                  # Interface for text payslip generation
│   ├── Karyawan.java                   # Abstract base class (Encapsulation & Abstraction)
│   ├── KaryawanTetap.java              # Subclass for permanent employees
│   ├── KaryawanKontrak.java            # Subclass for contract employees
│   ├── KaryawanMagang.java             # Subclass for interns
│   └── TransaksiGaji.java              # Payroll calculation engine & method overloading
├── service/
│   └── DataManager.java                # CSV read/write persistence & backward compatibility
└── view/
    ├── MainFrame.java                  # Main GUI, real-time listeners, CRUD & filters
    └── SlipGajiDialog.java             # Graphics2D visual payslip, PNG & PDF export

  ```
## How to Run
1. Clone or download this repository.
2. Open the project in **Apache NetBeans** (or any Java IDE supporting JDK 8+).
3. Run `view/MainFrame.java` (`Shift + F6` in NetBeans).

## Tech Stack
- **Language:** Java (OOP)
- **GUI & Graphics:** Java Swing, AWT / `Graphics2D`
- **Storage:** Local CSV File I/O
