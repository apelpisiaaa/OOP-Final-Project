package university.interfaces;

public interface Enrollable {
    void enrollCourse(String courseCode, double units);
    void dropCourse(String courseCode);
}
