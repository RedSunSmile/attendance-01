package attendance.domain;

import camp.nextstep.edu.missionutils.DateTimes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Crews {
    private final List<String> nickname;
    private final Map<String, List<LocalDateTime>> records;

    public Crews(List<String> nickname) {
        this.nickname = nickname;
        this.records = readRecords();
    }

    public List<String> takeNickname() {
        return nickname;
    }

//    public List<RiskCrew> takeRiskCrews() {
//        List<RiskCrew> riskCrews = new ArrayList<>();
//        for (String nickName : takeNickname()) {
//            AttendanceCount count = countAttendance(nickName);
//            String grade = AttendanceJudge.judgeCrew(count.takeLate(), count.takeAbsent());
//            if (grade.isEmpty()) {
//                continue;
//            }
//            RiskCrew riskCrew = new RiskCrew(nickName, count, grade);
//            riskCrews.add(riskCrew);
//        }
//
//        riskCrews.sort(Comparator.comparing(RiskCrew::takeGradeOrder)
//                .thenComparing(RiskCrew::takeScore, Comparator.reverseOrder())
//                .thenComparing(RiskCrew::takeNickName));
//        return riskCrews;
//    }

    public List<RiskCrew> takeRiskCrews() {

        return takeNickname().stream()
                .map(nickName -> {
                    AttendanceCount count = countAttendance(nickName);
                    String grade = AttendanceJudge.judgeCrew(count.takeLate(), count.takeAbsent());
                    return new RiskCrew(nickName, count, grade);
                })
                .filter(riskCrew -> !riskCrew.takeGrade().isEmpty())
                .sorted(Comparator.comparing(RiskCrew::takeGradeOrder)
                        .thenComparing(RiskCrew::takeScore, Comparator.reverseOrder())
                        .thenComparing(RiskCrew::takeNickName))
                .toList();
    }

    public static List<String> readNickname() {
        List<String> lines = readLines();
        return lines.stream()
                .skip(1)
                .map(line -> line.split(",")[0])
                .distinct()
                .toList();
    }

    public Map<String, List<LocalDateTime>> readRecords() {
        List<String> lines = readLines();
        Map<String,List<LocalDateTime>> grouped=lines.stream()
                .skip(1)
                .map(line -> line.split(","))
                .collect(Collectors.groupingBy(parts->parts[0],
                Collectors.mapping(
                        parts->LocalDateTime.parse(parts[1],DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                        Collectors.toCollection(ArrayList::new))));
        return grouped;
    }

    public void validNicknames(String name) {
        boolean invalidName = !(nickname.contains(name));
        if (invalidName) {
            throw new IllegalArgumentException("[ERROR] 등록되지 않은 닉네임입니다.");
        }
    }

    public static List<String> readLines() {
        try {
            return Files.readAllLines(Path.of("src/main/resources/attendances.csv"));
        } catch (IOException e) {
            throw new IllegalStateException("출석 파일을 읽을 수 없습니다.", e);
        }
    }

    public Optional<LocalDateTime> findRecord(String basket, LocalDate date) {
        Optional<LocalDateTime> dateTime = records.get(basket).stream()
                .filter(record -> record.toLocalDate().equals(date))
                .findFirst();

        return dateTime;
    }

    public void addRecord(String name, LocalDateTime dateTime) {
        records.get(name).add(dateTime);
    }

    public void modifyRecord(String name, LocalDateTime oldRecord, LocalDateTime nowDate) {
        List<LocalDateTime> list = records.get(name);
        if (oldRecord != null) {
            list.remove(oldRecord);
        }
        list.add(nowDate);
    }

    public List<LocalDateTime> takeRecord(String name) {
        return records.get(name);
    }

    public AttendanceCount countAttendance(String name) {
        List<String> results = IntStream.range(1, DateTimes.now().getDayOfMonth())
                .mapToObj(day -> DateTimes.now().toLocalDate().withDayOfMonth(day))
                .filter(date -> !AttendanceJudge.isNotSchoolDay(date))
                .map(date -> AttendanceJudge.judge(findRecord(name, date).orElse(null)))
                .toList();
        int attend = (int) results.stream().filter(result -> result.equals("출석")).count();
        int late = (int) results.stream().filter(result -> result.equals("지각")).count();
        int absent = (int) results.stream().filter(result -> result.equals("결석")).count();
        return new AttendanceCount(attend, late, absent);
    }
}
