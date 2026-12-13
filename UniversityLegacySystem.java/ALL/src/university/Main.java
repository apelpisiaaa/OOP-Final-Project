package university;

import java.util.ArrayList;
import university.Person.Student;
import university.controller.ConsoleMenu;
import university.Person.ExternalAuditor;
import university.Person.GraduateStudent;
import university.Person.InternationalExchangeStudent;
import university.Person.RegularUndergrad;
import university.Person.TeachingAssistant;

public class Main {
    public static void main(String[] args) {
        ArrayList<Student> database = new ArrayList<>();
        database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));

        new ConsoleMenu(database).run();
    }
}
