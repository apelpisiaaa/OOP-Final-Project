package university.controller;

import java.util.ArrayList;
import java.util.Scanner;
import university.interfaces.DiscountEligible;
import university.interfaces.GrantEligible;
import university.Person.ExternalAuditor;
import university.Person.GraduateStudent;
import university.Person.InternationalExchangeStudent;
import university.Person.Student;
import university.Person.RegularUndergrad;
import university.Person.TeachingAssistant;

/** The menu. It never casts blindly: every type-specific action is guarded by instanceof. */
public class ConsoleMenu {
    private final ArrayList<Student> database;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(ArrayList<Student> database) {
        this.database = database;
    }

    private void printMenu() {
        System.out.println("\n=======================================================");
        System.out.println("      UNIVERSITY ENROLLMENT & BILLING SYSTEM (v2)      ");
        System.out.println("=======================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Student");
        System.out.println("3. Enroll / Drop Course");
        System.out.println("4. Assess Tuition / Billing & Apply Grant");
        System.out.println("5. Process Payment");
        System.out.println("6. View Official Record & Check Clearance");
        System.out.println("7. Special Administrative Update");
        System.out.println("0. Exit System");
    }


    public void run() {
        while (true) {
            printMenu();
            String choice = readLine("Select option: ");
            switch (choice) {
                case "1": listRecords(); break;
                case "2": registerStudent(); break;
                case "3": enrollOrDrop(); break;
                case "4": assessAndGrant(); break;
                case "5": makePayment(); break;
                case "6": viewRecord(); break;
                case "7": specialUpdate(); break;
                case "0":
                    System.out.println("Shutting down University Enrollment & Billing System...");
                    scanner.close();
                    return;
                default: System.out.println("Invalid option.");
            }
        }
    }
   

    // ---------- safe input helpers ----------
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private String readText(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.equals("")) {
                return s;
            }
            System.out.println("[ERROR] This field cannot be blank.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a valid number.");
            }
        }
    }

    private String readVisa(String prompt) {
        while (true) {
            String visa = readText(prompt);
            if (InternationalExchangeStudent.isValidVisa(visa)) {
                return visa;
            }
            System.out.println("[ERROR] Visa status must be ACTIVE or EXPIRED.");
        }
    }

    // Returns the chosen Student, or null (with a message) if the index is invalid.
    private Student selectStudent() {
        if (database.isEmpty()) {
            System.out.println("[ERROR] No records registered yet.");
            return null;
        }
        int idx = readInt("Enter Record Index (0 to " + (database.size() - 1) + "): ");
        if (idx < 0 || idx >= database.size()) {
            System.out.println("[ERROR] Invalid index.");
            return null;
        }
        return database.get(idx);
    }

    private boolean idExists(String id) {
        for (Student p : database) {
            if (p.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    // ---------- menu options ----------
    private void listRecords() {
        if (database.isEmpty()) {
            System.out.println("No records registered.");
            return;
        }
        for (int i = 0; i < database.size(); i++) {
            System.out.println(i + ": " + database.get(i).describe());
        }
    }

    private void registerStudent() {
        int type = readInt("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
        if (type < 1 || type > 5) {
            System.out.println("[ERROR] Unknown type.");
            return;
        }
        String id = readText("Enter ID: ");
        if (idExists(id)) {
            System.out.println("[ERROR] ID " + id + " is already registered.");
            return;
        }
        String name = readText("Enter Full Name: ");
        Student Student;
        switch (type) {
            case 1:
                Student = new RegularUndergrad(id, name, readText("Enter Degree Program: "));
                break;
            case 2:
                Student = new GraduateStudent(id, name, readText("Enter Thesis Topic: "));
                break;
            case 3: {
                String uni = readText("Enter Home University: ");
                String visa = readVisa("Enter Visa Status (ACTIVE/EXPIRED): ");
                Student = new InternationalExchangeStudent(id, name, uni, visa);
                break;
            }
            case 4:
                Student = new TeachingAssistant(id, name, readText("Enter Assigned Course to Assist: "));
                break;
            default:
                Student = new ExternalAuditor(id, name, readText("Enter External Organization: "));
                break;
        }
        database.add(Student);
        Student.registerToSystem();
    }

    private void enrollOrDrop() {
        Student p = selectStudent();
        if (p == null) {
            return;
        }
        String mode = readLine("(E)nroll or (D)rop? ");
        if (mode.equalsIgnoreCase("e")) {
            String code = readText("Course Code (e.g., IT202): ");
            double units = readDouble("Units (ignore for auditors): ");
            p.enrollCourse(code, units);
        } else if (mode.equalsIgnoreCase("d")) {
            p.dropCourse(readText("Course Code to drop: "));
        } else {
            System.out.println("[ERROR] Choose E or D.");
        }
    }

    private void assessAndGrant() {
        Student p = selectStudent();
        if (p == null) {
            return;
        }
        System.out.println("[ASSESSMENT] Initial Computed Amount: PHP " + String.format("%,.2f", p.calculateTuition()));

        if (p instanceof DiscountEligible) {
            if (readLine("Apply percentage discount? (y/n): ").equalsIgnoreCase("y")) {
                ((DiscountEligible) p).applyDiscountRate(readDouble("Enter discount rate (e.g., 0.20 for 20%): "));
                System.out.println("[ASSESSMENT] Updated Amount: PHP " + String.format("%,.2f", p.calculateTuition()));
            }
        } else if (p instanceof GrantEligible) {
            if (readLine("Apply flat research grant? (y/n): ").equalsIgnoreCase("y")) {
                ((GrantEligible) p).applyGrantAmount(readDouble("Enter flat research grant in PHP: "));
                System.out.println("[ASSESSMENT] Updated Amount: PHP " + String.format("%,.2f", p.calculateTuition()));
            }
        } else if (p instanceof TeachingAssistant) {
            if (readLine("Apply Grant/Discount? (y/n): ").equalsIgnoreCase("y")) {
                ((TeachingAssistant) p).raiseStipend(readDouble("Enter discount rate (e.g., 0.20 for 20%): "));
                System.out.println("[ASSESSMENT] Updated Amount: PHP " + String.format("%,.2f", p.calculateTuition()));
            }
        } else {
            System.out.println("[INFO] No discount or grant is available for this type.");
        }
    }

    private void makePayment() {
        Student p = selectStudent();
        if (p != null) {
            p.processPayment(readDouble("Enter Payment Amount (PHP): "));
        }
    }

    private void viewRecord() {
        Student p = selectStudent();
        if (p != null) {
            p.printRecord();
            p.approveClearance();
        }
    }

    private void specialUpdate() {
        Student p = selectStudent();
        if (p == null) {
            return;
        }
        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");
        String sub = readLine("Choose: ");

        if (sub.equals("1")) {
            if (p instanceof GraduateStudent) {
                ((GraduateStudent) p).setThesisTopic(readText("New Thesis Topic: "));
                System.out.println("Updated successfully.");
            } else {
                System.out.println("[ERROR] " + p.getFullName() + " is not a graduate student.");
            }
        } else if (sub.equals("2")) {
            if (p instanceof InternationalExchangeStudent) {
                ((InternationalExchangeStudent) p).setVisaStatus(readVisa("New Visa Status (ACTIVE/EXPIRED): "));
                System.out.println("Updated successfully.");
            } else {
                System.out.println("[ERROR] " + p.getFullName() + " is not an exchange student.");
            }
        } else if (sub.equals("3")) {
            if (p instanceof TeachingAssistant) {
                boolean changed = ((TeachingAssistant) p).setMonthlyStipend(readDouble("New Monthly Stipend: "));
                if (changed) {
                    System.out.println("Updated successfully.");
                }
            } else {
                System.out.println("[ERROR] " + p.getFullName() + " is not a teaching assistant.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
}
