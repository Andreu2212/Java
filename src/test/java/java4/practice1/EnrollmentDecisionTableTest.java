package java4.practice1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Задание 13. Существенные строки таблицы решений без дублирующих случаев.
 */
class EnrollmentDecisionTableTest {

    @ParameterizedTest(name = "[{index}] {0}, мест={1}, prerequisite={2}, повторно={3} -> {4}/{5}")
    @CsvSource({
            "OPEN,1,true,false,ACCEPTED,OK",
            "CLOSED,1,true,false,REJECTED,COURSE_CLOSED",
            "OPEN,1,false,false,REJECTED,PREREQUISITE_NOT_MET",
            "OPEN,0,true,false,WAITLISTED,COURSE_FULL",
            "OPEN,1,true,true,REJECTED,DUPLICATE_APPLICATION",
            "CLOSED,0,false,true,REJECTED,DUPLICATE_APPLICATION",
            "OPEN,0,false,false,REJECTED,PREREQUISITE_NOT_MET"
    })
    void decisionTableRow(CourseStatus status,
                          int freeSeats,
                          boolean prerequisiteMet,
                          boolean alreadyApplied,
                          EnrollmentDecisionTable.Action expectedAction,
                          ErrorCode expectedCode) {
        EnrollmentDecisionTable.Decision decision =
                EnrollmentDecisionTable.decide(status, freeSeats, prerequisiteMet, alreadyApplied);

        assertEquals(expectedAction, decision.action());
        assertEquals(expectedCode, decision.code());
    }

    @Test
    void negativeSeatsAreProgrammingError() {
        assertThrows(IllegalArgumentException.class,
                () -> EnrollmentDecisionTable.decide(CourseStatus.OPEN, -1, true, false));
    }
}
