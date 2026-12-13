package university.Person;

import university.interfaces.DiscountEligible;

public class InternationalExchangeStudent extends Student implements DiscountEligible {
    private static final double adminFee = 5000.0;
    private static final double foreignStudentSurcharge = 7500.0;

    private final String homeUniversity;
    private String visaStatus;
    private double discountRate = 0.0;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
        this.visaStatus = visaStatus.toUpperCase();
    }

    /** The menu uses this to keep asking until the visa text is valid. */
    public static boolean isValidVisa(String text) {
        return text.equalsIgnoreCase("ACTIVE") || text.equalsIgnoreCase("EXPIRED");
    }

    public String getHomeUniversity() { return homeUniversity; }
    public String getVisaStatus() { return visaStatus; }

    public void setVisaStatus(String status) {
        this.visaStatus = status.toUpperCase();
    }

    private boolean visaIsActive() { return visaStatus.equals("ACTIVE"); }

    @Override public String getTypeLabel() { return "EXCHANGE"; }
    @Override public String getDetail() { return homeUniversity; }
    @Override protected String getRecordTitle() { return "EXCHANGE RECORD"; }

    @Override
    protected double computeCharges() {
        return adminFee + foreignStudentSurcharge - (foreignStudentSurcharge * discountRate);
    }

    @Override
    protected String checkEnrollmentRule(double units) {
        return visaIsActive() ? null : "Cannot enroll. Visa is not ACTIVE.";
    }

    @Override
    protected String getClearanceProblem() {
        return visaIsActive() ? null : "visa status is " + visaStatus;
    }

    @Override
    public void applyDiscountRate(double rate) {
        if (Double.isNaN(rate) || rate < 0.0 || rate > 1.0) {
            System.out.println("[ERROR] Discount rate must be between 0.0 and 1.0.");
            return;
        }
        this.discountRate = rate;
        System.out.println("[GRANT] Applied partner discount to surcharge for " + getFullName());
    }

    @Override
    protected void printExtraRecordLines() {
        System.out.println("Home University: " + homeUniversity);
        System.out.println("Visa: " + visaStatus);
    }
}
