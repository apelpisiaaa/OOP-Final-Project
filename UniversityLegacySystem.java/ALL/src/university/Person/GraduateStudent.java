package university.Person;

import university.interfaces.GrantEligible;

public class GraduateStudent extends Student implements GrantEligible {
    private static final int maxUnits = 12;
    private String thesisTopic;
    private double researchGrant = 0.0;
    private static final double labAndLibraryFee = 6000.0;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        this.thesisTopic = thesisTopic;
    }

    public String getThesisTopic() { return thesisTopic; }

    public void setThesisTopic(String topic) { this.thesisTopic = topic; }

    @Override public String getTypeLabel() { return "GRAD"; }
    @Override public String getDetail() { return "Thesis: " + thesisTopic; }
    @Override protected String getRecordTitle() { return "GRADUATE RECORD"; }

    @Override
    protected double computeCharges() {
        return getTotalUnits() * 2800.0 + labAndLibraryFee - researchGrant;
    }

    @Override
    protected String checkEnrollmentRule(double units) {
        return (getTotalUnits() + units > maxUnits)
                ? "Grad max unit load (" + maxUnits + ") exceeded for " + getFullName() : null;
    }

    @Override
    public void applyGrantAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            System.out.println("[ERROR] Grant amount must be zero or greater.");
            return;
        }
        this.researchGrant = amount;
        System.out.println("[GRANT] Applied research grant of " + php(amount) + " to " + getFullName());
    }

    @Override
    protected void printExtraRecordLines() { System.out.println("Thesis: " + thesisTopic); }
}
