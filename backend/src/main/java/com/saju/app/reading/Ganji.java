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
