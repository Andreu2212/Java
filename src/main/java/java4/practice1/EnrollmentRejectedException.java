package java4.practice1;

import java.util.Objects;

/**
 * Ожидаемый отказ при зачислении на курс.
 *
 * <p>Исключение является checked: вызывающий код обязан явно решить, что делать
 * с отказом. Поля {@code studentId} и {@code courseId} доступны программно, но
 * не попадают в {@link #getMessage()} и {@link #toString()}, чтобы случайный лог
 * не раскрывал лишние персональные данные.</p>
 */
public class EnrollmentRejectedException extends Exception {

    /**
     * Стабильные машинно-читаемые причины отказа.
     */
    public enum ReasonCode {
        COURSE_FULL,
        PREREQUISITE_NOT_MET,
        ALREADY_ENROLLED,
        COURSE_CLOSED
    }

    private final String studentId;
    private final String courseId;
    private final ReasonCode reasonCode;

    public EnrollmentRejectedException(String studentId, String courseId, ReasonCode reasonCode) {
        this(studentId, courseId, reasonCode, null);
    }

    public EnrollmentRejectedException(String studentId,
                                       String courseId,
                                       ReasonCode reasonCode,
                                       Throwable cause) {
        super(Objects.requireNonNull(reasonCode, "reasonCode").name(), cause);
        this.studentId = Objects.requireNonNull(studentId, "studentId");
        this.courseId = Objects.requireNonNull(courseId, "courseId");
        this.reasonCode = reasonCode;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public ReasonCode getReasonCode() {
        return reasonCode;
    }

    @Override
    public String getMessage() {
        return "Enrollment rejected: " + reasonCode;
    }

    @Override
    public String toString() {
        return "EnrollmentRejectedException{reasonCode=" + reasonCode + '}';
    }
}
