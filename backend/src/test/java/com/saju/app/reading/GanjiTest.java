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
