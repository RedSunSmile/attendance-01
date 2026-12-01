package attendance.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static attendance.domain.AttendanceStatus.*;
import static attendance.domain.RiskGrade.*;

public class AttendanceJudge {
    public static String judge(LocalDateTime time) {
        LocalTime start = LocalTime.of(10, 0);
        if (time == null) {
            return ABSENT.takeName();
        }
        if (time.getDayOfWeek() == DayOfWeek.MONDAY) {
            start = LocalTime.of(13, 0);
        }
        LocalTime arrival = time.toLocalTime();
        if (arrival.isAfter(start.plusMinutes(30))) {
            return ABSENT.takeName();
        }
        if (arrival.isAfter(start.plusMinutes(5))) {
            return LATE.takeName();
        }

        return ATTEND.takeName();
    }

    public static String judgeCrew(int late, int absent) {
        int total = absent + late / 3;
        if (total > 5) {
            return OUT.takeRiskKind();
        }
        if (total >= 3) {
            return SAY.takeRiskKind();
        }

        if (total >= 2) {
            return WARNING.takeRiskKind();
        }
        return NONE.takeRiskKind();
    }

    public static boolean isNotSchoolDay(LocalDate today) {
        return today.getDayOfWeek() == DayOfWeek.SATURDAY
                || today.getDayOfWeek() == DayOfWeek.SUNDAY
                || (today.getMonthValue() == 12 && today.getDayOfMonth() == 25);
    }
}