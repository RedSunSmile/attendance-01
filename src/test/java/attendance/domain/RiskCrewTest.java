package attendance.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RiskCrewTest {

    @Test
    void 제적위험자정렬은_경고_면담_제적대상자_3가지가_있다() {
        AttendanceCount attendanceCount1 = new AttendanceCount(3, 4, 5);
        RiskCrew riskCrew1 = new RiskCrew("이든", attendanceCount1, "제적");
        assertThat(riskCrew1.takeGradeOrder()).isEqualTo(0);

        AttendanceCount attendanceCount2 = new AttendanceCount(3, 0, 1);
        RiskCrew riskCrew2 = new RiskCrew("쿠키", attendanceCount2, "면담");
        assertThat(riskCrew2.takeGradeOrder()).isEqualTo(1);

        AttendanceCount attendanceCount3 = new AttendanceCount(3, 6, 0);
        RiskCrew riskCrew3 = new RiskCrew("빙티", attendanceCount3, "경고");
        assertThat(riskCrew3.takeGradeOrder()).isEqualTo(2);

    }

    @Test
    void 제적은_경고와_면담을_합친_대상자로_결석_5회초과이다() {
        AttendanceCount attendanceCount = new AttendanceCount(3, 3, 2);
        String grade = "면담";
        RiskCrew riskCrew = new RiskCrew("쿠키", attendanceCount,grade);
        assertThat(riskCrew.takeScore()).isEqualTo(9);
    }

    @Test
    void 제적_면담_경고가_아닌_대상자처리는_예외처리한다(){
        AttendanceCount attendanceCount = new AttendanceCount(3, 3, 2);
        RiskCrew riskCrew = new RiskCrew("쿠키", attendanceCount,"정상");
        assertThatThrownBy(()->riskCrew.takeGradeOrder())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR] 잘못된 형식을 입력하였습니다.");
    }
}
