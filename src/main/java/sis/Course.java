package sis;

public record Course(int id, String code, String title, int credits) {

    @Override
    public String toString() {
        return String.format("%-4d %-8s %-35s %d CP", id, code, title, credits);
    }
}
