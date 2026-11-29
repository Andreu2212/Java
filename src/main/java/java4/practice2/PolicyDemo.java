package java4.practice2;

import java.math.BigDecimal;
import java.util.Objects;

public final class PolicyDemo {
    private PolicyDemo() {
    }

    public static void run() {
        Course course = new Course("JAVA-301", "Продвинутая Java", Course.Level.ADVANCED, 48, new BigDecimal("19900"));
        EnrollmentService ageService = new EnrollmentService(new AgePolicy(16));
        EnrollmentService prerequisiteService = new EnrollmentService(new PrerequisitePolicy());
        EnrollmentService capacityService = new EnrollmentService(new CapacityPolicy());

        EnrollmentRequest young = new EnrollmentRequest("s-1", course, 15, true, 5);
        EnrollmentRequest ready = new EnrollmentRequest("s-2", course, 20, true, 5);
        EnrollmentRequest noPrerequisites = new EnrollmentRequest("s-3", course, 20, false, 5);
        EnrollmentRequest full = new EnrollmentRequest("s-4", course, 20, true, 0);

        System.out.println("Возраст: " + ageService.enroll(young));
        System.out.println("Готов к записи: " + ageService.enroll(ready));
        System.out.println("Без пререквизитов: " + prerequisiteService.enroll(noPrerequisites));
        System.out.println("Нет мест: " + capacityService.enroll(full));

        EnrollmentService activeOnly = new EnrollmentService(new ActiveStudentPolicy());
        System.out.println("Новая политика без изменения сервиса: " + activeOnly.enroll(ready));
    }

    record EnrollmentRequest(String studentId, Course course, int age, boolean prerequisitesMet, int freeSeats) {
        EnrollmentRequest {
            Objects.requireNonNull(studentId, "studentId");
            Objects.requireNonNull(course, "course");
        }
    }

    record PolicyDecision(boolean allowed, String reason) {
        static PolicyDecision allow() {
            return new PolicyDecision(true, "Запись разрешена");
        }

        static PolicyDecision reject(String reason) {
            return new PolicyDecision(false, reason);
        }
    }

    interface EnrollmentPolicy {
        PolicyDecision evaluate(EnrollmentRequest request);
    }

    static final class AgePolicy implements EnrollmentPolicy {
        private final int minimumAge;

        AgePolicy(int minimumAge) {
            this.minimumAge = minimumAge;
        }

        @Override
        public PolicyDecision evaluate(EnrollmentRequest request) {
            return request.age() >= minimumAge
                    ? PolicyDecision.allow()
                    : PolicyDecision.reject("Минимальный возраст: " + minimumAge);
        }
    }

    static final class PrerequisitePolicy implements EnrollmentPolicy {
        @Override
        public PolicyDecision evaluate(EnrollmentRequest request) {
            return request.prerequisitesMet()
                    ? PolicyDecision.allow()
                    : PolicyDecision.reject("Не выполнены пререквизиты");
        }
    }

    static final class CapacityPolicy implements EnrollmentPolicy {
        @Override
        public PolicyDecision evaluate(EnrollmentRequest request) {
            return request.freeSeats() > 0
                    ? PolicyDecision.allow()
                    : PolicyDecision.reject("Нет свободных мест");
        }
    }

    static final class ActiveStudentPolicy implements EnrollmentPolicy {
        @Override
        public PolicyDecision evaluate(EnrollmentRequest request) {
            return request.studentId().startsWith("s-")
                    ? PolicyDecision.allow()
                    : PolicyDecision.reject("Студент не активен");
        }
    }

    static final class EnrollmentService {
        private final EnrollmentPolicy policy;

        EnrollmentService(EnrollmentPolicy policy) {
            this.policy = Objects.requireNonNull(policy, "policy");
        }

        PolicyDecision enroll(EnrollmentRequest request) {
            return policy.evaluate(request);
        }
    }
}
