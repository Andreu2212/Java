package java4.practice3;

public sealed interface AccessDecision
        permits AccessDecision.Granted,
        AccessDecision.Denied,
        AccessDecision.Pending,
        AccessDecision.Expired {

    record Granted(String studentId, String courseCode) implements AccessDecision {
    }

    record Denied(String studentId, String reason) implements AccessDecision {
    }

    record Pending(String studentId, String reason) implements AccessDecision {
    }

    record Expired(String studentId) implements AccessDecision {
    }
}
