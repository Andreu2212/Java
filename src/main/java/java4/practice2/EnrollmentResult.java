package java4.practice2;

public sealed interface EnrollmentResult
        permits EnrollmentResult.Accepted,
        EnrollmentResult.Rejected,
        EnrollmentResult.WaitListed,
        EnrollmentResult.Cancelled {

    record Accepted(String studentId, String courseCode) implements EnrollmentResult {
    }

    record Rejected(String studentId, String reasonCode) implements EnrollmentResult {
    }

    record WaitListed(String studentId, int position) implements EnrollmentResult {
    }

    record Cancelled(String studentId, String reason) implements EnrollmentResult {
    }
}
