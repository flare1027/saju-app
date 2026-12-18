package com.saju.app.reading;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 일주(日柱)와 십신 계산. 프론트의 manseryeok 라이브러리 기본 옵션(자정 기준, 진태양시 보정 없음)과 같은 결과를 낸다.
 */
public final class Ganji {

    public static final String STEMS = "갑을병정무기경신임계";
    public static final String BRANCHES = "자축인묘진사오미신유술해";
    public static final String STEMS_HANJA = "甲乙丙丁戊己庚辛壬癸";
    public static final String BRANCHES_HANJA = "子丑寅卯辰巳午未申酉戌亥";

    /** 1992-10-24 = 계유일 (60갑자 순번 9) */
    private static final LocalDate ANCHOR = LocalDate.of(1992, 10, 24);
    private static final int ANCHOR_INDEX = 9;

    private Ganji() { }

    public record Pillar(char stem, char branch) {
        public String korean() { return "" + stem + branch; }
        public String hanja() {
            return "" + STEMS_HANJA.charAt(STEMS.indexOf(stem)) + BRANCHES_HANJA.charAt(BRANCHES.indexOf(branch));
        }
    }

    /** 양력 생년월일의 일주 */
    public static Pillar dayPillar(LocalDate solarDate) {
        long days = ChronoUnit.DAYS.between(ANCHOR, solarDate);
        int idx = (int) Math.floorMod(ANCHOR_INDEX + days, 60L);
        return new Pillar(STEMS.charAt(idx % 10), BRANCHES.charAt(idx % 12));
    }

    /** "갑자"처럼 두 글자 간지가 실제로 있는 조합인지 (천간·지지의 음양이 같아야 한다) */
    public static boolean isValid(String ganji) {
        if (ganji == null || ganji.length() != 2) return false;
        int s = STEMS.indexOf(ganji.charAt(0)), b = BRANCHES.indexOf(ganji.charAt(1));
        return s >= 0 && b >= 0 && s % 2 == b % 2;
    }

    public static Pillar of(String ganji) {
        if (!isValid(ganji)) throw new IllegalArgumentException("간지가 아니에요: " + ganji);
        return new Pillar(ganji.charAt(0), ganji.charAt(1));
    }

    /** 60갑자 순서 번호 (갑자 = 0) */
    public static int index(Pillar p) {
        return Math.floorMod(6 * STEMS.indexOf(p.stem()) - 5 * BRANCHES.indexOf(p.branch()), 60);
    }

    public static Pillar byIndex(int idx) {
        int i = Math.floorMod(idx, 60);
        return new Pillar(STEMS.charAt(i % 10), BRANCHES.charAt(i % 12));
    }

    public static boolean isYang(char stem) {
        return STEMS.indexOf(stem) % 2 == 0;
    }

    /** 월두법: 연간과 월지로 정해지는 월간 */
    public static char monthStem(char yearStem, char monthBranch) {
        int s = (STEMS.indexOf(yearStem) % 5) * 2 + 2 + Math.floorMod(BRANCHES.indexOf(monthBranch) - 2, 12);
        return STEMS.charAt(s % 10);
    }

    /** 시두법: 일간과 시지로 정해지는 시간 */
    public static char hourStem(char dayStem, char hourBranch) {
        int s = (STEMS.indexOf(dayStem) % 5) * 2 + BRANCHES.indexOf(hourBranch);
        return STEMS.charAt(s % 10);
    }

    /** 해당 연도의 세운(연주). 입춘 이후 기준 */
    public static Pillar yearPillar(int year) {
        int idx = Math.floorMod(year - 4, 60);
        return new Pillar(STEMS.charAt(idx % 10), BRANCHES.charAt(idx % 12));
    }

    /** 지장간: 여기 → 중기 → 정기 순 */
    private static final String[] HIDDEN = {"임계", "계신기", "무병갑", "갑을", "을계무", "무경병", "병기정", "정을기", "무임경", "경신", "신정무", "무갑임"};

    public static String hiddenStems(char branch) {
        return HIDDEN[BRANCHES.indexOf(branch)];
    }

    /** 지지의 십신은 정기(지장간 마지막 글자)로 본다 */
    public static String branchTenGod(char dayStem, char branch) {
        String h = hiddenStems(branch);
        return tenGod(dayStem, h.charAt(h.length() - 1));
    }

    private static final String[] STAGES = {"장생", "목욕", "관대", "건록", "제왕", "쇠", "병", "사", "묘", "절", "태", "양"};
    /** 일간별 장생 자리 (갑~계) */
    private static final String BIRTH = "해오인유인유사자신묘";

    /** 일간 기준 12운성. 양간은 순행, 음간은 역행 */
    public static String twelveStage(char dayStem, char branch) {
        int s = STEMS.indexOf(dayStem);
        int start = BRANCHES.indexOf(BIRTH.charAt(s));
        int b = BRANCHES.indexOf(branch);
        return STAGES[Math.floorMod(s % 2 == 0 ? b - start : start - b, 12)];
    }

    /** 일주(또는 연주) 기준 공망 두 지지 */
    public static String voidBranches(Pillar p) {
        int s = STEMS.indexOf(p.stem()), b = BRANCHES.indexOf(p.branch());
        int idx = Math.floorMod(6 * s - 5 * b, 60);
        int start = (idx - idx % 10) % 12;
        return "" + BRANCHES.charAt((start + 10) % 12) + BRANCHES.charAt((start + 11) % 12);
    }

    public static char elementOfStem(char stem) {
        return "목화토금수".charAt(STEMS.indexOf(stem) / 2);
    }

    public static char elementOfBranch(char branch) {
        return "수토목목토화화토금금토수".charAt(BRANCHES.indexOf(branch));
    }

    /** 일간(dayStem) 기준으로 본 다른 천간(other)의 십신 */
    public static String tenGod(char dayStem, char other) {
        int a = STEMS.indexOf(dayStem), b = STEMS.indexOf(other);
        if (a < 0 || b < 0) throw new IllegalArgumentException("천간이 아니에요: " + dayStem + ", " + other);
        int me = a / 2, it = b / 2;           // 오행: 0목 1화 2토 3금 4수
        boolean same = a % 2 == b % 2;        // 음양이 같은지
        if (it == me) return same ? "비견" : "겁재";
        if ((me + 1) % 5 == it) return same ? "식신" : "상관";   // 내가 생하는 것
        if ((me + 2) % 5 == it) return same ? "편재" : "정재";   // 내가 극하는 것
        if ((it + 2) % 5 == me) return same ? "편관" : "정관";   // 나를 극하는 것
        return same ? "편인" : "정인";                            // 나를 생하는 것
    }
}
