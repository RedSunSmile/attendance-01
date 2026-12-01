package attendance.domain;

public enum RiskGrade {
    OUT("제적"),SAY("면담"),WARNING("경고"),NONE("");

    private final String riskKind;

    RiskGrade(String riskKind) {
        this.riskKind = riskKind;
    }

    public String takeRiskKind() {
        return riskKind;
    }

}
