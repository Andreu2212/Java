package java4.practice2;

public final class SealedResultDemo {
    private SealedResultDemo() {
    }

    public static void run() {
        EnrollmentResult[] results = {
                new EnrollmentResult.Accepted("s-1", "JAVA-101"),
                new EnrollmentResult.Rejected("s-2", "NO_SEATS"),
                new EnrollmentResult.WaitListed("s-3", 4),
                new EnrollmentResult.Cancelled("s-4", "STUDENT_REQUEST")
        };

        for (EnrollmentResult result : results) {
            System.out.println(describe(result));
        }
    }

    static String describe(EnrollmentResult result) {
        return switch (result) {
            case EnrollmentResult.Accepted accepted ->
                    "Записан: " + accepted.studentId() + " на " + accepted.courseCode();
            case EnrollmentResult.Rejected rejected ->
                    "Отказ: " + rejected.studentId() + ", причина " + rejected.reasonCode();
            case EnrollmentResult.WaitListed waitListed ->
                    "Лист ожидания: " + waitListed.studentId() + ", позиция " + waitListed.position();
            case EnrollmentResult.Cancelled cancelled ->
                    "Отмена: " + cancelled.studentId() + ", причина " + cancelled.reason();
        };
    }
}
