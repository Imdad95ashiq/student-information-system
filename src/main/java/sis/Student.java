package sis;

public record Student(int id, String matricNo, String firstName, String lastName, String email) {

    @Override
    public String toString() {
        return String.format("%-4d %-10s %-25s %s", id, matricNo, firstName + " " + lastName, email);
    }
}
