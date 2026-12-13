package university.Person;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import university.interfaces.Payments;
import university.interfaces.Clearance;
import university.interfaces.Enrollable;

public abstract class Student implements Enrollable, Payments, Clearance {
    private final String id;
    private String fullName;
    private final ArrayList<Course> courses = new ArrayList<>();
    private double amountDue = 0.0;   // set by calculateTuition()
    private double amountPaid = 0.0;  // grows with each payment
    private boolean cleared = false;

    protected Student(String id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    protected static String php(double amount) {
        return String.format("PHP %,.2f", amount);
    }

    // ---- getters ----
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }

    public int getTotalUnits() {
        int total = 0;
        for (Course c : courses) {
            total += (int) c.getUnits();
        }
        return total;
    }

    // ---- what each subclass may provide ----
    public abstract String getTypeLabel();          // e.g. "GRAD"
    public abstract String getDetail();             // e.g. "Thesis: AI"
    protected abstract double computeCharges();     // the fee formula

    protected String checkEnrollmentRule(double units) { return null; }   // return message to block
    protected boolean countsUnits() { return true; }                   // auditors: false
    protected String getClearanceProblem() { return null; }            // extra hold
    protected String getRecordTitle() { return "OFFICIAL RECORD"; }
    protected void printExtraRecordLines() { }

    //registration
    public String describe() {
        return "[" + getTypeLabel() + "] " + id + " - " + fullName + " (" + getDetail() + ")";
    }

    public void registerToSystem() {
        System.out.println("[REG] " + getTypeLabel() + " " + fullName + " (" + id + ") - " + getDetail());
    }

    //  Enrollable
    private int findCourse(String code) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCode().equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void enrollCourse(String courseCode, double units) {
        if (courseCode == null || courseCode.equals("")) {
            System.out.println("[ERROR] Course code must not be blank.");
            return;
        }
        if (countsUnits() && units <= 0) {
            System.out.println("[ERROR] Units must be a positive number.");
            return;
        }
        if (findCourse(courseCode) >= 0) {
            System.out.println("[ERROR] " + fullName + " is already enrolled in " + courseCode.toUpperCase() + ".");
            return;
        }
        double actualUnits = countsUnits() ? units : 0;
        String problem = checkEnrollmentRule(actualUnits);
        if (problem != null) {
            System.out.println("[ERROR] " + problem);
            return;
        }
        courses.add(new Course(courseCode, actualUnits));
        System.out.println("[ENROLL] Added " + courseCode.toUpperCase() + " to " + fullName);
    }

    @Override
    public void dropCourse(String courseCode) {
        int index = (courseCode == null) ? -1 : findCourse(courseCode);
        if (index < 0) {
            System.out.println("[WARN] Course not found.");
            return;
        }
        Course removed = courses.remove(index);
        System.out.println("[DROP] Dropped " + removed.getCode() + " for " + fullName);
    }

    //  Billable
    @Override
    public double calculateTuition() {
        amountDue = Math.max(0.0, computeCharges());
        return amountDue;
    }

    @Override
    public double getBalance() { return amountDue - amountPaid; }

    @Override
    public void processPayment(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) { //Ai assisted: the use of Double.isNaN(amount) and Double.isInfinite(amount) is to check for invalid payment amounts, such as NaN (Not a Number) or infinite values.
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        double owed = getBalance();
        if (owed <= 0.005) {
            System.out.println("[BILLING] Nothing is owed. Assess tuition first if charges are expected.");
            return;
        }
        double applied = Math.min(amount, owed);
        double change = amount - applied;
        amountPaid += applied;
        String message = "[BILLING] Payment of " + php(applied) + " received. Remaining balance: " + php(getBalance());
        if (change > 0.005) {
            message += ". Change to return: " + php(change);
        }
        System.out.println(message);
    }

    // Clearable
    @Override
    public void approveClearance() {
        String problem = null;
        if (getBalance() > 0.005) {
            problem = "owes " + php(getBalance());
        } else if (getClearanceProblem() != null) {
            problem = getClearanceProblem();
        }
        cleared = (problem == null);
        if (cleared) {
            System.out.println("[CLEARANCE] " + fullName + " is CLEARED.");
        } else {
            System.out.println("[CLEARANCE] HOLD: " + fullName + " - " + problem);
        }
    }

    @Override
    public boolean isCleared() { return cleared; }

    //  record
    public void printRecord() {
        System.out.println("=== " + getRecordTitle() + ": " + fullName + " [" + id + "] ===");
        printExtraRecordLines();
        System.out.println("Units: " + getTotalUnits());
        System.out.println("Courses: " + courses);
        System.out.println("Current Balance: " + php(getBalance()));
    }
}
