import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Employee Salary Management System
 * Run with:
 * chcp 65001
 * [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
 * $OutputEncoding = [Console]::OutputEncoding
 * java "-Dstdout.encoding=UTF-8" Main
 */

public class Main {
    private static final Path DATA_FILE = Paths.get("employees.dat");
    private static final Path SLIP_DIR = Paths.get("salary_slips");
    private static final Scanner SC = new Scanner(System.in);
    private static final Map<String, Employee> employees = loadEmployees();

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("     EMPLOYEE SALARY MANAGEMENT");
        System.out.println("======================================");

        while (true) {
            System.out.println("\n1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Calculate Salary");
            System.out.println("4. Generate Salary Slip");
            System.out.println("5. Search Employee by ID");
            System.out.println("6. Delete Employee");
            System.out.println("7. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> viewEmployees();
                case 3 -> calculateSalary();
                case 4 -> generateSalarySlip();
                case 5 -> searchEmployee();
                case 6 -> deleteEmployee();
                case 7 -> {
                    saveEmployees();
                    System.out.println("Data saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addEmployee() {
        System.out.println("\n--- Add Employee ---");
        String id = readText("Employee ID: ");
        if (employees.containsKey(id)) {
            System.out.println("An employee with this ID already exists.");
            return;
        }

        String name = readText("Full name: ");
        String department = readText("Department: ");
        String designation = readText("Designation: ");
        double basic = readNonNegativeDouble("Basic monthly salary (₹): ");
        double hra = readNonNegativeDouble("House Rent Allowance (₹): ");
        double da = readNonNegativeDouble("Dearness Allowance (₹): ");
        double ta = readNonNegativeDouble("Travel Allowance (₹): ");
        double otherAllowance = readNonNegativeDouble("Other Allowances (₹): ");
        double pfRate = readPercentage("PF deduction rate (%, usually 12): ");
        double tax = readNonNegativeDouble("Monthly tax deduction (₹): ");
        double otherDeduction = readNonNegativeDouble("Other deductions (₹): ");

        Employee employee = new Employee(id, name, department, designation,
                basic, hra, da, ta, otherAllowance, pfRate, tax, otherDeduction);
        employees.put(id, employee);
        saveEmployees();
        System.out.println("Employee added successfully.");
    }

    private static void viewEmployees() {
        System.out.println("\n--- Employee Records ---");
        if (employees.isEmpty()) {
            System.out.println("No employee records found.");
            return;
        }
        System.out.printf("%-12s %-22s %-18s %-15s%n", "ID", "NAME", "DEPARTMENT", "DESIGNATION");
        System.out.println("-----------------------------------------------------------------------");
        for (Employee e : employees.values()) {
            System.out.printf("%-12s %-22s %-18s %-15s%n",
                    e.id, e.name, e.department, e.designation);
        }
    }

    private static void calculateSalary() {
        Employee e = findByPrompt();
        if (e == null)
            return;
        printSalarySummary(e);
    }

    private static void generateSalarySlip() {
        Employee e = findByPrompt();
        if (e == null)
            return;

        String slip = buildSalarySlip(e);
        try {
            Files.createDirectories(SLIP_DIR);
            Path file = SLIP_DIR.resolve("SalarySlip_" + safeFileName(e.id) + "_"
                    + LocalDate.now() + ".txt");
            Files.writeString(file, slip);
            System.out.println("\n" + slip);
            System.out.println("Salary slip saved to: " + file.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Could not save salary slip: " + ex.getMessage());
        }
    }

    private static void searchEmployee() {
        Employee e = findByPrompt();
        if (e == null)
            return;
        System.out.println("\n--- Employee Details ---");
        System.out.println("Employee ID : " + e.id);
        System.out.println("Name        : " + e.name);
        System.out.println("Department  : " + e.department);
        System.out.println("Designation : " + e.designation);
        printSalarySummary(e);
    }

    private static Employee findByPrompt() {
        String id = readText("Enter employee ID: ");
        Employee e = employees.get(id);
        if (e == null)
            System.out.println("No employee found with ID: " + id);
        return e;
    }

    private static void printSalarySummary(Employee e) {
        double gross = e.basic + e.hra + e.da + e.ta + e.otherAllowance;
        double pf = e.basic * e.pfRate / 100.0;
        double totalDeductions = pf + e.tax + e.otherDeduction;
        double net = gross - totalDeductions;

        System.out.printf("%nBasic Salary         : \u20B9%.2f%n", e.basic);
        System.out.printf("HRA                    : ₹%.2f%n", e.hra);
        System.out.printf("Dearness Allowance     : ₹%.2f%n", e.da);
        System.out.printf("Travel Allowance       : ₹%.2f%n", e.ta);
        System.out.printf("Other Allowances       : ₹%.2f%n", e.otherAllowance);
        System.out.printf("Gross Salary           : ₹%.2f%n", gross);
        System.out.printf("PF Deduction (%.2f%%)  : ₹%.2f%n", e.pfRate, pf);
        System.out.printf("Tax Deduction          : ₹%.2f%n", e.tax);
        System.out.printf("Other Deductions       : ₹%.2f%n", e.otherDeduction);
        System.out.printf("Total Deductions       : ₹%.2f%n", totalDeductions);
        System.out.printf("NET MONTHLY SALARY     : ₹%.2f%n", net);
    }

    private static String buildSalarySlip(Employee e) {
        double gross = e.basic + e.hra + e.da + e.ta + e.otherAllowance;
        double pf = e.basic * e.pfRate / 100.0;
        double totalDeductions = pf + e.tax + e.otherDeduction;
        double net = gross - totalDeductions;

        return """
                ==============================================
                         EMPLOYEE SALARY SLIP
                ==============================================
                Salary Month : %s
                Employee ID  : %s
                Employee Name: %s
                Department   : %s
                Designation  : %s
                ----------------------------------------------
                EARNINGS
                Basic Salary            ₹%.2f
                House Rent Allowance    ₹%.2f
                Dearness Allowance      ₹%.2f
                Travel Allowance        ₹%.2f
                Other Allowances        ₹%.2f
                Gross Salary            ₹%.2f
                ----------------------------------------------
                DEDUCTIONS
                Provident Fund          ₹%.2f
                Tax                     ₹%.2f
                Other Deductions        ₹%.2f
                Total Deductions        ₹%.2f
                ----------------------------------------------
                NET SALARY              ₹%.2f
                ==============================================
                """.formatted(LocalDate.now(), e.id, e.name, e.department, e.designation,
                e.basic, e.hra, e.da, e.ta, e.otherAllowance, gross,
                pf, e.tax, e.otherDeduction, totalDeductions, net);
    }

    private static Map<String, Employee> loadEmployees() {
        if (!Files.exists(DATA_FILE))
            return new LinkedHashMap<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            Object obj = in.readObject();
            if (obj instanceof Map<?, ?> map) {
                Map<String, Employee> result = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof String id && entry.getValue() instanceof Employee e)
                        result.put(id, e);
                }
                return result;
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Could not load saved records: " + ex.getMessage());
        }
        return new LinkedHashMap<>();
    }

    private static void saveEmployees() {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(DATA_FILE))) {
            out.writeObject(employees);
        } catch (IOException ex) {
            System.out.println("Could not save employee records: " + ex.getMessage());
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SC.nextLine().trim();
            if (!value.isEmpty())
                return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(SC.nextLine().trim());
                if (Double.isFinite(value) && value >= 0)
                    return value;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a valid amount (0 or more).");
        }
    }

    private static double readPercentage(String prompt) {
        while (true) {
            double value = readNonNegativeDouble(prompt);
            if (value <= 100)
                return value;
            System.out.println("Percentage must be between 0 and 100.");
        }
    }

    private static void deleteEmployee() {
        System.out.println("\n--- Delete Employee ---");

        String id = readText("Enter Employee ID to delete: ");

        Employee e = employees.get(id);

        if (e == null) {
            System.out.println("No employee found with ID: " + id);
            return;
        }

        System.out.println("\nEmployee Details:");
        System.out.println("Employee ID : " + e.id);
        System.out.println("Name        : " + e.name);
        System.out.println("Department  : " + e.department);

        System.out.print("\nAre you sure you want to delete this employee? (Y/N): ");

        String confirm = SC.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            employees.remove(id);
            saveEmployees();

            System.out.println("Employee deleted successfully!");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static String safeFileName(String value) {
        return value.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static class Employee implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        final String id, name, department, designation;
        final double basic, hra, da, ta, otherAllowance, pfRate, tax, otherDeduction;

        Employee(String id, String name, String department, String designation,
                double basic, double hra, double da, double ta, double otherAllowance,
                double pfRate, double tax, double otherDeduction) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.designation = designation;
            this.basic = basic;
            this.hra = hra;
            this.da = da;
            this.ta = ta;
            this.otherAllowance = otherAllowance;
            this.pfRate = pfRate;
            this.tax = tax;
            this.otherDeduction = otherDeduction;
        }
    }
}
