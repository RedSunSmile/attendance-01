package attendance.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static camp.nextstep.edu.missionutils.test.Assertions.assertNowTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CrewsTest {

    @Test
    void 닉네임과_등교시간으로_출석추가한다() {
        Crews crews = new Crews(List.of("쿠키"));
        crews.addRecord("쿠키", LocalDateTime.of(2024, 12, 13, 10, 0));
        assertThat(crews.takeRecord("쿠키")).contains(LocalDateTime.of(2024, 12, 13, 10, 0));
    }

    @Test
    void 닉네임과_수정하려는_날짜와_등교시간을_입력하여_기록을_수정한다() {
        Crews crew = new Crews(List.of("이든"));
        crew.modifyRecord("이든", LocalDateTime.of(2024, 12, 13, 10, 7), LocalDateTime.of(2025, 1, 13, 10, 0));
        assertThat(crew.takeRecord("이든")).doesNotContain(LocalDateTime.of(2024, 12, 13, 10, 7));
        assertThat(crew.takeRecord("이든")).contains(LocalDateTime.of(2025, 1, 13, 10, 0));
    }

    @Test
    void 닉네임으로_전날까지의_크루출석기록을_확인한다() {
        String name = "빙티";
        Crews crews = new Crews(List.of(name));

        assertNowTest(() -> {
            AttendanceCount count = crews.countAttendance(name);
            assertThat(count.takeLate()).isEqualTo(3);
        }, LocalDate.of(2024, 12, 13).atStartOfDay());
    }

    @Test
    void 등록되지_않은_닉네임은_예외처리한다() {
        Crews crews = new Crews(List.of("빙티"));
        assertThatThrownBy(() -> crews.validNicknames("븅티"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("[ERROR] 등록되지 않은 닉네임입니다.");
    }

    @Test
    void 닉네임과_날짜로_등교시간을_찾는다() {
        String name = "빙티";
        Crews crews = new Crews(List.of(name));
        assertThat(crews.findRecord(name, LocalDate.of(2024, 12, 9))).isEmpty();
        assertThat(crews.findRecord("빙티", LocalDate.of(2024, 12, 3)))
                .contains(LocalDateTime.of(2024, 12, 3, 10, 7));
    }


    @Test
    void 제적_위험자는_전날까지_크루출석기록을_바탕으로_제적_위험자를_파악한다() {
        Crews crews = new Crews(Crews.readNickname());
        assertNowTest(() -> {
            List<RiskCrew> riskCrews1 = crews.takeRiskCrews();
            assertThat(riskCrews1.get(0).takeNickName()).isEqualTo("빙티");
            List<RiskCrew> riskCrews2 = crews.takeRiskCrews();
            assertThat(riskCrews2.get(1).takeNickName()).isEqualTo("이든");
            List<RiskCrew> riskCrews3 = crews.takeRiskCrews();
            assertThat(riskCrews3.get(2).takeNickName()).isEqualTo("빙봉");
        }, LocalDate.of(2024, 12, 13).atStartOfDay());
    }
}

