package com.saju.app.reading;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** 기대값은 프론트가 쓰는 manseryeok 라이브러리로 계산한 결과 */
class GanjiTest {

    private static void check(String date, String dayPillar, String vsJeong, String vsGye, String vsGyeong) {
        Ganji.Pillar p = Ganji.dayPillar(LocalDate.parse(date));
        assertEquals(dayPillar, p.korean(), date);
        assertEquals(vsJeong, Ganji.tenGod(p.stem(), '정'), date);
        assertEquals(vsGye, Ganji.tenGod(p.stem(), '계'), date);
        assertEquals(vsGyeong, Ganji.tenGod(p.stem(), '경'), date);
    }

    @Test
    void matchesManseryeok() {
        check("1990-05-15", "경진", "정관", "상관", "비견");
        check("1992-10-24", "계유", "편재", "비견", "정인");
        check("2000-01-01", "무오", "정인", "정재", "식신");
        check("1985-12-31", "갑진", "상관", "정인", "편관");
        check("1970-03-03", "임오", "정재", "겁재", "편인");
        check("2010-08-20", "임인", "정재", "겁재", "편인");
        check("1955-07-07", "기사", "편인", "편재", "상관");
    }

    @Test
    void chartDetailsMatchReferenceManseryeok() {
        // 1992-02-03 13:10 (30분 보정) = 신미년 신축월 기유일 경오시. 기준 만세력 앱과 비교한 값
        char ds = '기';
        assertEquals("병기정", Ganji.hiddenStems('오'));
        assertEquals("경신", Ganji.hiddenStems('유'));
        assertEquals("계신기", Ganji.hiddenStems('축'));
        assertEquals("정을기", Ganji.hiddenStems('미'));
        assertEquals("건록", Ganji.twelveStage(ds, '오'));
        assertEquals("장생", Ganji.twelveStage(ds, '유'));
        assertEquals("묘", Ganji.twelveStage(ds, '축'));
        assertEquals("관대", Ganji.twelveStage(ds, '미'));
        assertEquals("편인", Ganji.branchTenGod(ds, '오'));
        assertEquals("식신", Ganji.branchTenGod(ds, '유'));
        assertEquals("비견", Ganji.branchTenGod(ds, '축'));
        assertEquals("인묘", Ganji.voidBranches(Ganji.of("기유")));
        assertEquals("술해", Ganji.voidBranches(Ganji.of("신미")));
        assertEquals("병오", Ganji.yearPillar(2026).korean());
        assertEquals("정미", Ganji.yearPillar(2027).korean());
        assertTrue(Ganji.isValid("갑자"));
        assertFalse(Ganji.isValid("갑축"));
        assertFalse(Ganji.isValid("abc"));
    }

    @Test
    void readingMarksClashMonth() {
        // 경진일주: 일지 진(辰)은 술(戌)과 충 → 10월(경술월)이 표시돼야 한다
        NewYearReading.Result r = NewYearReading.of(LocalDate.parse("1990-05-15"));
        assertEquals("정관", r.tenGod());
        assertEquals(12, r.months().size());
        assertTrue(r.months().get(9).clash());
        assertEquals(1, r.months().stream().filter(NewYearReading.Month::clash).count());
        assertEquals("庚辰", r.dayPillarHanja());
    }
}
