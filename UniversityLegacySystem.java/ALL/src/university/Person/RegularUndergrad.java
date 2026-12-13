package university.Person;

import university.interfaces.DiscountEligible;

public class RegularUndergrad extends Student implements DiscountEligible {
    private static final int maxUnits = 24;
    private final String program;
    private double discountRate = 0.0;
    private static final double ratePerUnit = 1500.0;
    private static final double miscFee = 4500.0;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        this.program = program;
    }

    public String getProgram() { return program; }

    @Override
    public String getTypeLabel() {
        return "UNDERGRAD";}

    @Override
    public String getDetail() {
        return program; }

    @Override
    protected double computeCharges() {
        double gross = getTotalUnits() * ratePerUnit + miscFee;
        return gross - gross * discountRate;
    }

    @Override
    protected String checkEnrollmentRule(double units) {
        return (getTotalUnits() + units > maxUnits)
                ? "Max unit load (" + maxUnits + ") exceeded for " + getFullName() : null;
    }

    @Override
    public void applyDiscountRate(double rate) {
        if (Double.isNaN(rate) || rate < 0.0 || rate > 1.0) {
            System.out.println("[ERROR] Discount rate must be between 0.0 and 1.0.");
            return;
        }
        this.discountRate = rate;
        System.out.println("[GRANT] Applied " + (rate * 100) + "% discount to " + getFullName());
    }

    @Override
    protected void printExtraRecordLines() { System.out.println("Program: " + program); }
}
