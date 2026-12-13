package university.Person;

/** A TA pays graduate-rate tuition. The stipend is separate and does not change tuition. */
public class TeachingAssistant extends Student {
    private final String assignedCourse;
    private double monthlyStipend = 18000.0;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        this.assignedCourse = assignedCourse;
    }

    public String getAssignedCourse() { return assignedCourse; }
    public double getMonthlyStipend() { return monthlyStipend; }

    /** Returns true if the stipend was changed, false if the amount was invalid. */
    public boolean setMonthlyStipend(double amount) {
        if (amount < 0) {
            System.out.println("[ERROR] Stipend must be zero or greater.");
            return false;
        }
        this.monthlyStipend = amount;
        return true;
    }
  
    @Override public String getTypeLabel() { return "TA"; }
    @Override public String getDetail() { return "Assisting: " + assignedCourse; }
    @Override protected String getRecordTitle() { return "TA RECORD"; }
    
    public void raiseStipend(double percentage) {
    monthlyStipend += (monthlyStipend * percentage);
    System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
}

    @Override
    protected double computeCharges() {
        return getTotalUnits() * 2800.0 + 6000.0;
    }
    
    @Override
    protected void printExtraRecordLines() {
        System.out.println("Assisting: " + assignedCourse);
        System.out.println("Monthly Stipend: " + php(monthlyStipend));
    }
}
