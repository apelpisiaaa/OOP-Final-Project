package university.Person;

public final class Course {
    private final String code;
    private final double units;

    public Course(String code, double units) {
        this.code = code.toUpperCase();
        this.units = units;
    }

    public String getCode() {
        return code; }

    public double getUnits() {
        return units; }

    @Override
    public String toString() {
        return units == 0 ? code + " [AUDIT]" : code + " (" + units + "u)";
    }
}
