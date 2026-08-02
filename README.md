# Banker's Algorithm – Deadlock Avoidance Simulator

A Java console application that implements the **Banker's Algorithm** for deadlock avoidance, modeled around a fictional **University Registration System**. Built as an Operating Systems course project.

## Overview

The program simulates how an OS can safely allocate resources among competing processes without risking deadlock. Instead of generic `P0, P1, P2...` and `R0, R1, R2...`, resources and processes are mapped to a relatable scenario:

**Processes**
- Student Login
- View Courses
- Course Registration
- Drop Course
- Payment Processing

**Resources**
- DB Connections
- Server Memory
- Payment Gateway

## Features

- **Safety Algorithm** – computes the Need matrix and determines whether the system is in a safe state, printing a valid safe sequence if one exists.
- **Resource Request Handling** – a process can request additional resources. The request is validated against its declared maximum need and current availability, tentatively granted, and rolled back automatically if it would lead to an unsafe state.
- **Resource Release** – a process can release resources back to the pool, with the system re-checked for safety afterward.
- **Two Input Modes**
  - **Default test cases** – a pre-built safe state (normal registration period) and unsafe state (peak-day resource exhaustion) using consistent total resources.
  - **Custom input** – enter your own number of processes, resource types, Allocation matrix, Maximum matrix, and Available vector, with input validation (no negative values, Allocation ≤ Maximum, re-prompts on bad input).
- **Interactive menu** on any loaded state to run requests, releases, or re-display the current state.

## Sample Output

```
====================================================
       BANKER'S ALGORITHM - DEADLOCK AVOIDANCE
       University Registration System | Group 12
====================================================

  =============================
  1. Run Default Project Test Cases
  2. Enter Custom Test Case
  3. Interactive Features on Default Safe State
  0. Exit
  =============================
  Enter choice: 1

====================================================
  TEST CASE 1: SAFE STATE (Normal Registration Period)
====================================================
...
  RESULT: SYSTEM IS IN A SAFE STATE
  Safe Sequence: P1 -> P3 -> P4 -> P0 -> P2
```

## Getting Started

### Prerequisites
- JDK 8 or later

### Compile & Run
```bash
javac BankersAlgorithm.java
java BankersAlgorithm
```

## How It Works

The Banker's Algorithm treats resource allocation as a claim against a bank's reserves:

1. **Need = Maximum − Allocation** for every process.
2. A state is **safe** if there exists some ordering of processes such that each one's remaining need can be satisfied by the currently available resources plus what earlier-finishing processes release.
3. **Resource requests** are only granted if, after tentatively applying them, the resulting state is still safe — otherwise the request is denied and rolled back, preventing the system from ever entering an unsafe state.

## Project Structure

```
BankersAlgorithm.java   # Single-file implementation
├── SystemState          # Holds process/resource names, Allocation, Maximum, Available
├── Input helpers         # Validated integer input (positive / non-negative)
├── Display helpers        # Matrix and safe-sequence printing
├── calcNeed / isSafeState # Core Banker's Algorithm logic
├── resourceRequestHandling # Feature 1
├── resourceRelease         # Feature 2
├── runTestCase              # Runs and prints a full scenario
├── readCustomState           # Custom input mode
└── main / interactiveMenu     # Menu-driven entry point
```

## Authors

Course: Operating Systems | Phase 3 | Group 12

- Odai Al-Khalaileh
- Nathem Al-khawaldeh
- Mostafa Al-zaarer

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.
