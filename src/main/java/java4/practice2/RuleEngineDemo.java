package java4.practice2;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class RuleEngineDemo {
    private RuleEngineDemo() {
    }

    public static void run() {
        Course course = new Course("JAVA-401", "Архитектура", Course.Level.ADVANCED, 60, new BigDecimal("24900"));
        EnrollmentContext good = new EnrollmentContext(course, "s-1", true, 3, true, false, true);
        EnrollmentContext noSeats = new EnrollmentContext(course, "s-2", true, 0, true, false, true);
        EnrollmentContext duplicate = new EnrollmentContext(course, "s-1", true, 3, true, true, true);

        EnrollmentRule allRules = new AllOfRule(List.of(
                new CourseOpenRule(),
                new SeatAvailableRule(),
                new PrerequisiteRule(),
                new DuplicateApplicationRule(),
                new ActiveStudentRule()
        ));

        EnrollmentRule flexible = new AnyOfRule(List.of(
                new PrerequisiteRule(),
                new WaitListAllowedRule()
        ));

        EnrollmentEngine engine = new EnrollmentEngine(allRules);
        System.out.println("Все правила, успех: " + engine.evaluate(good));
        System.out.println("Все правила, нет мест: " + engine.evaluate(noSeats));
        System.out.println("Все правила, дубль: " + engine.evaluate(duplicate));
        System.out.println("Композиция anyOf: " + new EnrollmentEngine(flexible).evaluate(noSeats));
    }

    record EnrollmentContext(
            Course course,
            String studentId,
            boolean courseOpen,
            int freeSeats,
            boolean prerequisitesMet,
            boolean alreadyApplied,
            boolean studentActive
    ) {
    }

    record RuleResult(boolean allowed, String code, String message) {
        static RuleResult ok() {
            return new RuleResult(true, "OK", "Правило выполнено");
        }

        static RuleResult reject(String code, String message) {
            return new RuleResult(false, code, message);
        }
    }

    interface EnrollmentRule {
        RuleResult evaluate(EnrollmentContext context);
    }

    static final class CourseOpenRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return context.courseOpen()
                    ? RuleResult.ok()
                    : RuleResult.reject("COURSE_CLOSED", "Курс закрыт для записи");
        }
    }

    static final class SeatAvailableRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return context.freeSeats() > 0
                    ? RuleResult.ok()
                    : RuleResult.reject("NO_SEATS", "Нет свободных мест");
        }
    }

    static final class PrerequisiteRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return context.prerequisitesMet()
                    ? RuleResult.ok()
                    : RuleResult.reject("NO_PREREQUISITES", "Не выполнены пререквизиты");
        }
    }

    static final class DuplicateApplicationRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return context.alreadyApplied()
                    ? RuleResult.reject("DUPLICATE", "Заявка уже существует")
                    : RuleResult.ok();
        }
    }

    static final class ActiveStudentRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return context.studentActive()
                    ? RuleResult.ok()
                    : RuleResult.reject("INACTIVE", "Студент не активен");
        }
    }

    static final class WaitListAllowedRule implements EnrollmentRule {
        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            return RuleResult.ok();
        }
    }

    static final class AllOfRule implements EnrollmentRule {
        private final List<EnrollmentRule> rules;

        AllOfRule(List<EnrollmentRule> rules) {
            this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
        }

        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            for (EnrollmentRule rule : rules) {
                RuleResult result = rule.evaluate(context);
                if (!result.allowed()) {
                    return result;
                }
            }
            return RuleResult.ok();
        }
    }

    static final class AnyOfRule implements EnrollmentRule {
        private final List<EnrollmentRule> rules;

        AnyOfRule(List<EnrollmentRule> rules) {
            this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
        }

        @Override
        public RuleResult evaluate(EnrollmentContext context) {
            RuleResult lastReject = null;
            for (EnrollmentRule rule : rules) {
                RuleResult result = rule.evaluate(context);
                if (result.allowed()) {
                    return result;
                }
                lastReject = result;
            }
            return lastReject == null
                    ? RuleResult.reject("NO_RULES", "Нет правил")
                    : lastReject;
        }
    }

    static final class EnrollmentEngine {
        private final EnrollmentRule rule;

        EnrollmentEngine(EnrollmentRule rule) {
            this.rule = Objects.requireNonNull(rule, "rule");
        }

        RuleResult evaluate(EnrollmentContext context) {
            return rule.evaluate(context);
        }
    }
}
