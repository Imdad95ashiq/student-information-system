package sis;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console menu. Every action calls one repository method. */
public class Main {

    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        Database db = new Database("students.db");
        StudentRepository students = new StudentRepository(db);
        CourseRepository courses = new CourseRepository(db);

        try {
            db.createTables();
        } catch (SQLException e) {
            System.out.println("Could not open the database: " + e.getMessage());
            return;
        }

        while (true) {
            printMenu();
            String choice = IN.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        int id = students.add(ask("Matriculation no."), ask("First name"),
                                ask("Last name"), ask("Email"));
                        System.out.println("Student saved with id " + id);
                    }
                    case "2" -> print(students.findAll());
                    case "3" -> print(students.search(ask("Search for")));
                    case "4" -> System.out.println(
                            students.updateEmail(askInt("Student id"), ask("New email"))
                                    ? "Email updated." : "No student with that id.");
                    case "5" -> System.out.println(
                            students.delete(askInt("Student id")) ? "Student deleted." : "No student with that id.");
                    case "6" -> {
                        courses.add(ask("Course code"), ask("Title"), askInt("Credit points"));
                        System.out.println("Course saved.");
                    }
                    case "7" -> print(courses.findAll());
                    case "8" -> {
                        courses.enroll(askInt("Student id"), askInt("Course id"));
                        System.out.println("Enrolled.");
                    }
                    case "9" -> System.out.println(
                            courses.setGrade(askInt("Student id"), askInt("Course id"), askGrade())
                                    ? "Grade saved." : "That student is not enrolled in that course.");
                    case "10" -> showTranscript(courses, askInt("Student id"));
                    case "0" -> {
                        System.out.println("Bye.");
                        return;
                    }
                    default -> System.out.println("Please choose a number from the menu.");
                }
            } catch (SQLException e) {
                // e.g. duplicate matriculation number, unknown id, grade out of range
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("""

                --- Student Information System ---
                1  Add student          6  Add course
                2  List students        7  List courses
                3  Search students      8  Enroll student in course
                4  Update email         9  Enter grade
                5  Delete student       10 Show transcript
                0  Exit""");
        System.out.print("> ");
    }

    private static void showTranscript(CourseRepository courses, int studentId) throws SQLException {
        List<String> lines = courses.transcript(studentId);
        if (lines.isEmpty()) {
            System.out.println("No courses for this student.");
            return;
        }
        lines.forEach(System.out::println);
        Double avg = courses.weightedAverage(studentId);
        System.out.println(avg == null ? "No grades yet." : String.format("Weighted average: %.2f", avg));
    }

    private static void print(List<?> rows) {
        if (rows.isEmpty()) {
            System.out.println("Nothing found.");
        } else {
            rows.forEach(System.out::println);
        }
    }

    private static String ask(String label) {
        System.out.print(label + ": ");
        return IN.nextLine().trim();
    }

    private static int askInt(String label) {
        return Integer.parseInt(ask(label));
    }

    private static double askGrade() {
        return Double.parseDouble(ask("Grade (1.0 - 5.0)").replace(',', '.'));
    }
}
