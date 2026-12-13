package university.Person;

import university.interfaces.DiscountEligible;

public class ExternalAuditor extends Student implements DiscountEligible {
    private static final double feePerCourse = 2000.0;
    private final String organization;
    private double discountRate = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    public String getOrganization() { return organization; }

    @Override public String getTypeLabel() { return "AUDITOR"; }
    @Override public String getDetail() { return organization; }
    @Override protected boolean countsUnits() { return false; }   // audit = no credit

    @Override
    protected double computeCharges() {
        double fee = getCourses().size() * feePerCourse;
        return fee - fee * discountRate;
    }

    @Override
    public void applyDiscountRate(double rate) {
        if (Double.isNaN(rate) || rate < 0.0 || rate > 1.0) {
            System.out.println("[ERROR] Discount rate must be between 0.0 and 1.0.");
            return;
        }
        this.discountRate = rate;
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public void printRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " ===");
        System.out.println("Organization: " + organization);
        System.out.println("Audited Courses: " + getCourses());
    }
}
