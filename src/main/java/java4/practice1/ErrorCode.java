package java4.practice1;

/**
 * Стабильные коды ошибок публичного слоя CourseHub.
 */
public enum ErrorCode {
    OK,
    VALIDATION_ERROR,
    COURSE_CLOSED,
    PREREQUISITE_NOT_MET,
    DUPLICATE_APPLICATION,
    COURSE_FULL,
    IMPORT_MALFORMED_RECORD,
    IMPORT_IO_ERROR
}
