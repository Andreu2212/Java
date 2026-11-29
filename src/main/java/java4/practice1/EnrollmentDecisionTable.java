package java4.practice1;

/**
 * Таблица решений для зачисления.
 *
 * <p>Порядок правил важен: повторная заявка обрабатывается первой, затем статус
 * курса, затем prerequisites и только потом наличие мест. Комбинации, которые
 * полностью перекрываются более ранним правилом, не создают новых строк
 * таблицы и не требуют отдельных тестов.</p>
 */
public final class EnrollmentDecisionTable {

    public enum Action {
        ACCEPTED,
        WAITLISTED,
        REJECTED
    }

    public record Decision(Action action, ErrorCode code, String message) {
    }

    private EnrollmentDecisionTable() {
    }

    public static Decision decide(CourseStatus status,
                                  int freeSeats,
                                  boolean prerequisiteMet,
                                  boolean alreadyApplied) {
        if (status == null) {
            throw new IllegalArgumentException("status must not be null");
        }
        if (freeSeats < 0) {
            throw new IllegalArgumentException("freeSeats must be non-negative");
        }

        if (alreadyApplied) {
            return new Decision(Action.REJECTED, ErrorCode.DUPLICATE_APPLICATION,
                    "Повторная заявка отклонена");
        }
        if (status == CourseStatus.CLOSED) {
            return new Decision(Action.REJECTED, ErrorCode.COURSE_CLOSED,
                    "Курс закрыт для приёма заявок");
        }
        if (!prerequisiteMet) {
            return new Decision(Action.REJECTED, ErrorCode.PREREQUISITE_NOT_MET,
                    "Не выполнены prerequisites");
        }
        if (freeSeats == 0) {
            return new Decision(Action.WAITLISTED, ErrorCode.COURSE_FULL,
                    "Свободных мест нет, заявка помещена в waitlist");
        }
        return new Decision(Action.ACCEPTED, ErrorCode.OK,
                "Зачисление разрешено");
    }
}
