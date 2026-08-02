/*
 * ============================================================
 *  Banker's Algorithm – Deadlock Avoidance
 *  System: University Registration System
 *  Course: Operating Systems | Phase 3 | Group 12
 *  Members: Odai Al-Khalaileh | Nathem Al-khawaldeh | Mostafa Al-zaarer
 * ============================================================
 *
 *  NOTE:
 *  This version removes the fixed-input issue.
 *  The program can now accept:
 *    - Number of processes
 *    - Number of resource types
 *    - Allocation Matrix
 *    - Maximum Matrix
 *    - Available Resources
 *
 *  It also keeps the project default University Registration test cases.
 * ============================================================
 */

import java.util.*;

public class BankersAlgorithm {

    static Scanner scanner = new Scanner(System.in);

    static class SystemState {
        int nProc;
        int nRes;
        String[] processNames;
        String[] resourceNames;
        int[][] allocation;
        int[][] maximum;
        int[] available;

        SystemState(int nProc, int nRes, String[] processNames, String[] resourceNames,
                    int[][] allocation, int[][] maximum, int[] available) {
            this.nProc = nProc;
            this.nRes = nRes;
            this.processNames = processNames;
            this.resourceNames = resourceNames;
            this.allocation = allocation;
            this.maximum = maximum;
            this.available = available;
        }
    }

    // ===================== Input Helpers =====================

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);

            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }

            System.out.println("  [ERROR] Please enter a valid integer.");
            scanner.next();
        }
    }

    static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);

            if (value > 0) {
                return value;
            }

            System.out.println("  [ERROR] Value must be greater than 0.");
        }
    }

    static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);

            if (value >= 0) {
                return value;
            }

            System.out.println("  [ERROR] Value cannot be negative.");
        }
    }

    // ===================== Copy Helpers =====================

    static int[] copyVector(int[] vector) {
        return vector.clone();
    }

    static int[][] copyMatrix(int[][] matrix) {
        int[][] copy = new int[matrix.length][matrix[0].length];

        for (int i = 0; i < matrix.length; i++) {
            copy[i] = matrix[i].clone();
        }

        return copy;
    }

    static SystemState copyState(SystemState state) {
        return new SystemState(
                state.nProc,
                state.nRes,
                state.processNames.clone(),
                state.resourceNames.clone(),
                copyMatrix(state.allocation),
                copyMatrix(state.maximum),
                copyVector(state.available)
        );
    }

    // ===================== Display Helpers =====================

    static void printMatrix(String title, int[][] mat, SystemState state) {
        System.out.println("\n  " + title);
        System.out.println("  " + "-".repeat(40));

        System.out.printf("  %-28s", "Process");

        for (int j = 0; j < state.nRes; j++) {
            System.out.printf("%-18s", state.resourceNames[j]);
        }

        System.out.println();
        System.out.println("  " + "-".repeat(28 + state.nRes * 18));

        for (int i = 0; i < state.nProc; i++) {
            System.out.printf("  %-28s", state.processNames[i]);

            for (int j = 0; j < state.nRes; j++) {
                System.out.printf("%-18d", mat[i][j]);
            }

            System.out.println();
        }
    }

    static void printAvailable(SystemState state) {
        System.out.println("\n  Available Resources:");

        for (int j = 0; j < state.nRes; j++) {
            System.out.print("  " + state.resourceNames[j] + ": " + state.available[j]);
        }

        System.out.println();
    }

    static void printSafeSequence(ArrayList<Integer> safeSeq) {
        for (int k = 0; k < safeSeq.size(); k++) {
            System.out.print("P" + safeSeq.get(k));

            if (k < safeSeq.size() - 1) {
                System.out.print(" -> ");
            }
        }

        System.out.println();
    }

    // ===================== Core Banker Algorithm =====================

    static int[][] calcNeed(SystemState state) {
        int[][] need = new int[state.nProc][state.nRes];

        for (int i = 0; i < state.nProc; i++) {
            for (int j = 0; j < state.nRes; j++) {
                need[i][j] = state.maximum[i][j] - state.allocation[i][j];
            }
        }

        return need;
    }

    static boolean isSafeState(SystemState state, int[][] need, ArrayList<Integer> safeSeq) {
        boolean[] finish = new boolean[state.nProc];
        int[] work = state.available.clone();
        int count = 0;

        safeSeq.clear();

        while (count < state.nProc) {
            boolean found = false;

            for (int i = 0; i < state.nProc; i++) {
                if (!finish[i]) {
                    boolean canRun = true;

                    for (int j = 0; j < state.nRes; j++) {
                        if (need[i][j] > work[j]) {
                            canRun = false;
                            break;
                        }
                    }

                    if (canRun) {
                        for (int j = 0; j < state.nRes; j++) {
                            work[j] += state.allocation[i][j];
                        }

                        finish[i] = true;
                        safeSeq.add(i);
                        count++;
                        found = true;
                    }
                }
            }

            if (!found) {
                break;
            }
        }

        return count == state.nProc;
    }

    // ===================== Extra Feature 1: Resource Request =====================

    static void resourceRequestHandling(SystemState state) {
        System.out.println("\n====================================================");
        System.out.println("       FEATURE 1: Resource Request Handling");
        System.out.println("====================================================");

        int pid = readInt("\n  Enter process number requesting resources (0-" + (state.nProc - 1) + "): ");

        if (pid < 0 || pid >= state.nProc) {
            System.out.println("  [ERROR] Invalid process ID.");
            return;
        }

        int[] request = new int[state.nRes];

        System.out.println("  Enter request vector (" + state.nRes + " values):");

        for (int j = 0; j < state.nRes; j++) {
            request[j] = readNonNegativeInt("    " + state.resourceNames[j] + ": ");
        }

        int[][] need = calcNeed(state);

        // Step 1: request <= need
        for (int j = 0; j < state.nRes; j++) {
            if (request[j] > need[pid][j]) {
                System.out.println("\n  [DENIED] Request exceeds declared Maximum Need.");
                return;
            }
        }

        // Step 2: request <= available
        for (int j = 0; j < state.nRes; j++) {
            if (request[j] > state.available[j]) {
                System.out.println("\n  [BLOCKED] Insufficient available resources. Process must WAIT.");
                return;
            }
        }

        // Step 3: Pretend to allocate
        for (int j = 0; j < state.nRes; j++) {
            state.available[j] -= request[j];
            state.allocation[pid][j] += request[j];
        }

        int[][] newNeed = calcNeed(state);
        ArrayList<Integer> safeSeq = new ArrayList<>();

        if (isSafeState(state, newNeed, safeSeq)) {
            System.out.println("\n  [GRANTED] Request is safe to grant.");
            System.out.print("  New Safe Sequence: ");
            printSafeSequence(safeSeq);
        } else {
            // Roll back because the new state is unsafe
            for (int j = 0; j < state.nRes; j++) {
                state.available[j] += request[j];
                state.allocation[pid][j] -= request[j];
            }

            System.out.println("\n  [UNSAFE STATE WARNING]");
            System.out.println("  Granting this request would lead to an unsafe state.");
            System.out.println("  Request DENIED. Resources were NOT allocated.");
            System.out.println("  Deadlock may occur if this allocation proceeds.");
        }
    }

    // ===================== Extra Feature 2: Resource Release =====================

    static void resourceRelease(SystemState state) {
        System.out.println("\n====================================================");
        System.out.println("          FEATURE 2: Resource Release");
        System.out.println("====================================================");

        int pid = readInt("\n  Enter process number releasing resources (0-" + (state.nProc - 1) + "): ");

        if (pid < 0 || pid >= state.nProc) {
            System.out.println("  [ERROR] Invalid process ID.");
            return;
        }

        int[] release = new int[state.nRes];

        System.out.println("  Enter release vector (" + state.nRes + " values):");

        for (int j = 0; j < state.nRes; j++) {
            release[j] = readNonNegativeInt("    " + state.resourceNames[j] + ": ");

            if (release[j] > state.allocation[pid][j]) {
                System.out.println("  [ERROR] Cannot release more than currently allocated. Aborting.");
                return;
            }
        }

        for (int j = 0; j < state.nRes; j++) {
            state.allocation[pid][j] -= release[j];
            state.available[j] += release[j];
        }

        System.out.println("\n  Resources released successfully.");
        printAvailable(state);

        int[][] newNeed = calcNeed(state);
        ArrayList<Integer> safeSeq = new ArrayList<>();
        boolean safe = isSafeState(state, newNeed, safeSeq);

        System.out.println("\n  System state after release: " + (safe ? "SAFE" : "UNSAFE"));

        if (safe) {
            System.out.print("  Safe Sequence: ");
            printSafeSequence(safeSeq);
        }
    }

    // ===================== Test Case Runner =====================

    static void runTestCase(int testNum, String description, SystemState state) {
        System.out.println("\n====================================================");
        System.out.println("  TEST CASE " + testNum + ": " + description);
        System.out.println("====================================================");

        printMatrix("Allocation Matrix", state.allocation, state);
        printMatrix("Maximum Matrix", state.maximum, state);
        printAvailable(state);

        int[][] need = calcNeed(state);
        printMatrix("Need Matrix (Max - Allocation)", need, state);

        ArrayList<Integer> safeSeq = new ArrayList<>();
        boolean safe = isSafeState(state, need, safeSeq);

        System.out.println("\n  -----------------------------------------");

        if (safe) {
            System.out.println("  RESULT: SYSTEM IS IN A SAFE STATE");
            System.out.print("  Safe Sequence: ");
            printSafeSequence(safeSeq);
        } else {
            System.out.println("  RESULT: SYSTEM IS IN AN UNSAFE STATE");
            System.out.println("  UNSAFE STATE WARNING");
            System.out.println("  The current resource state has no safe sequence.");
            System.out.println("  Granting more resources may lead to deadlock.");
        }

        System.out.println("  -----------------------------------------");
    }

    // ===================== Custom Input =====================

    static SystemState readCustomState() {
        System.out.println("\n====================================================");
        System.out.println("          CUSTOM BANKER'S ALGORITHM INPUT");
        System.out.println("====================================================");

        int nProc = readPositiveInt("  Enter number of processes: ");
        int nRes = readPositiveInt("  Enter number of resource types: ");

        String[] processNames = new String[nProc];
        String[] resourceNames = new String[nRes];

        for (int i = 0; i < nProc; i++) {
            processNames[i] = "P" + i;
        }

        for (int j = 0; j < nRes; j++) {
            resourceNames[j] = "R" + j;
        }

        int[][] allocation;
        int[][] maximum;

        while (true) {
            allocation = new int[nProc][nRes];
            maximum = new int[nProc][nRes];

            System.out.println("\n  Enter Allocation Matrix:");
            for (int i = 0; i < nProc; i++) {
                System.out.println("  Process P" + i + ":");

                for (int j = 0; j < nRes; j++) {
                    allocation[i][j] = readNonNegativeInt("    R" + j + ": ");
                }
            }

            System.out.println("\n  Enter Maximum Matrix:");
            for (int i = 0; i < nProc; i++) {
                System.out.println("  Process P" + i + ":");

                for (int j = 0; j < nRes; j++) {
                    maximum[i][j] = readNonNegativeInt("    R" + j + ": ");
                }
            }

            boolean valid = true;

            for (int i = 0; i < nProc; i++) {
                for (int j = 0; j < nRes; j++) {
                    if (allocation[i][j] > maximum[i][j]) {
                        valid = false;
                    }
                }
            }

            if (valid) {
                break;
            }

            System.out.println("\n  [ERROR] Allocation cannot be greater than Maximum.");
            System.out.println("  Please re-enter the Allocation and Maximum matrices.");
        }

        int[] available = new int[nRes];

        System.out.println("\n  Enter Available Resources:");
        for (int j = 0; j < nRes; j++) {
            available[j] = readNonNegativeInt("    R" + j + ": ");
        }

        return new SystemState(nProc, nRes, processNames, resourceNames, allocation, maximum, available);
    }

    // ===================== Default Project Data =====================

    static String[] defaultProcessNames() {
        return new String[] {
                "P0 (Student Login)",
                "P1 (View Courses)",
                "P2 (Course Registration)",
                "P3 (Drop Course)",
                "P4 (Payment Processing)"
        };
    }

    static String[] defaultResourceNames() {
        return new String[] {
                "DB Connections",
                "Server Memory",
                "Payment Gateway"
        };
    }

    static SystemState defaultSafeState() {
        int[][] allocation = {
                {0, 1, 0},
                {2, 0, 0},
                {3, 0, 2},
                {2, 1, 1},
                {0, 0, 2}
        };

        int[][] maximum = {
                {7, 5, 3},
                {3, 2, 2},
                {9, 0, 2},
                {2, 2, 2},
                {4, 3, 3}
        };

        int[] available = {3, 3, 2};

        return new SystemState(
                5,
                3,
                defaultProcessNames(),
                defaultResourceNames(),
                allocation,
                maximum,
                available
        );
    }

    static SystemState defaultUnsafeState() {
        /*
         * Total resources remain consistent with Test Case 1:
         * Total = Allocation + Available = [10, 5, 7]
         */
        int[][] allocation = {
                {2, 3, 1},
                {2, 0, 0},
                {3, 0, 2},
                {2, 1, 1},
                {0, 1, 3}
        };

        int[][] maximum = {
                {7, 5, 3},
                {3, 2, 2},
                {9, 0, 2},
                {2, 2, 2},
                {4, 3, 3}
        };

        int[] available = {1, 0, 0};

        return new SystemState(
                5,
                3,
                defaultProcessNames(),
                defaultResourceNames(),
                allocation,
                maximum,
                available
        );
    }

    // ===================== Interactive Menu =====================

    static void interactiveMenu(SystemState state) {
        int choice;

        do {
            System.out.println("\n  =============================");
            System.out.println("  1. Resource Request Handling");
            System.out.println("  2. Resource Release");
            System.out.println("  3. Display Current State");
            System.out.println("  0. Return to Main Menu");
            System.out.println("  =============================");

            choice = readInt("  Enter choice: ");

            if (choice == 1) {
                resourceRequestHandling(state);
            } else if (choice == 2) {
                resourceRelease(state);
            } else if (choice == 3) {
                runTestCase(0, "CURRENT STATE", state);
            } else if (choice != 0) {
                System.out.println("  [ERROR] Invalid choice.");
            }

        } while (choice != 0);
    }

    // ===================== Main =====================

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("       BANKER'S ALGORITHM - DEADLOCK AVOIDANCE");
        System.out.println("       University Registration System | Group 12");
        System.out.println("====================================================");

        int choice;

        do {
            System.out.println("\n  =============================");
            System.out.println("  1. Run Default Project Test Cases");
            System.out.println("  2. Enter Custom Test Case");
            System.out.println("  3. Interactive Features on Default Safe State");
            System.out.println("  0. Exit");
            System.out.println("  =============================");

            choice = readInt("  Enter choice: ");

            if (choice == 1) {
                runTestCase(1, "SAFE STATE (Normal Registration Period)", copyState(defaultSafeState()));
                runTestCase(2, "UNSAFE STATE (Peak-Day Resource Exhaustion)", copyState(defaultUnsafeState()));
            } else if (choice == 2) {
                SystemState customState = readCustomState();
                runTestCase(1, "CUSTOM USER INPUT", customState);
                interactiveMenu(customState);
            } else if (choice == 3) {
                interactiveMenu(copyState(defaultSafeState()));
            } else if (choice != 0) {
                System.out.println("  [ERROR] Invalid choice.");
            }

        } while (choice != 0);

        System.out.println("\n  Program terminated. Thank you.\n");
    }
}
