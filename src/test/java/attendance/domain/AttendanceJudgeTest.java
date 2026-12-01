package attendance.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class AttendanceJudgeTest {

    @Test
    void 출석과_지각_결석_기록이_있는지_테스트한다() {
        LocalDateTime start = LocalDateTime.of(2024, 12, 3, 10, 5);
        LocalDateTime after = LocalDateTime.of(2024, 12, 2, 13, 0);
        LocalDateTime blank = null;
        LocalDateTime other = LocalDateTime.of(2024, 12, 4, 10, 30);
        LocalDateTime otherLate = LocalDateTime.of(2024, 12, 5, 11, 30);

        String date = AttendanceJudge.judge(start);
        assertThat(date).isEqualTo("출석");

        String afterAttendance = AttendanceJudge.judge(after);
        assertThat(afterAttendance).isEqualTo("출석");

        String empty = AttendanceJudge.judge(blank);
        assertThat(empty).isEqualTo("결석");

        String lateAbsent = AttendanceJudge.judge(otherLate);
        assertThat(lateAbsent).isEqualTo("결석");

        String another = AttendanceJudge.judge(other);
        assertThat(another).isEqualTo("지각");

    }

    @Test
    void 지각과_결석을_총합하여_2번은_경고_3번은_면담_5번_초과는_제적으로_크루를_평가한다() {
        String add = AttendanceJudge.judgeCrew(0, 1);
        assertThat(add).isEqualTo("");

        String sum = AttendanceJudge.judgeCrew(3, 1);
        assertThat(sum).isEqualTo("경고");

        String total = AttendanceJudge.judgeCrew(3, 2);
        assertThat(total).isEqualTo("면담");

        String plus = AttendanceJudge.judgeCrew(6, 4);
        assertThat(plus).isEqualTo("제적");
    }

    @Test
    void 토요일과_일요일_또는_성탄절은_학교가_휴무이다() {
        LocalDate saturday = LocalDate.of(2024, 12, 7);
        LocalDate sunday = LocalDate.of(2024, 12, 1);
        LocalDate christmas = LocalDate.of(2024, 12, 25);
        LocalDate day = LocalDate.of(2024, 12, 3);

        assertThat(AttendanceJudge.isNotSchoolDay(christmas)).isTrue();
        assertThat(AttendanceJudge.isNotSchoolDay(sunday)).isTrue();
        assertThat(AttendanceJudge.isNotSchoolDay(saturday)).isTrue();
        assertThat(AttendanceJudge.isNotSchoolDay(day)).isFalse();
    }
}
