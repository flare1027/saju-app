package com.saju.app.reading;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChartTest {

    private final BirthInfo me = BirthInfo.parse("1992-02-03 13:10 F S");

    @Test
    void acceptsReferenceChartAndDerivesLuck() {
        Chart c = Chart.parse("신미,신축,기유,경오,1", me);
        assertEquals("신미,신축,기유,경오,1", c.format());
        assertTrue(c.luckForward(false)); // 음년생 여자 = 순행
        List<String> luck = c.luckPillars(false).stream().map(Ganji.Pillar::korean).toList();
        assertEquals(List.of("임인", "계묘", "갑진", "을사", "병오", "정미", "무신", "기유", "경술", "신해"), luck);
    }

    @Test
    void luckDirectionMatchesManseryeok() {
        // manseryeok 계산 결과와 비교: 음년생 남자는 역행, 여자는 순행
        Chart m = Chart.parse("을축,계미,경신,경진,4", BirthInfo.parse("1985-07-20 08:00 M S"));
        assertEquals("임오", m.luckPillars(true).get(0).korean());
        assertEquals("계유", m.luckPillars(true).get(9).korean());
        Chart f = Chart.parse("을축,계미,경신,경진,6", BirthInfo.parse("1985-07-20 08:00 F S"));
        assertEquals("갑신", f.luckPillars(false).get(0).korean());
        Chart u = Chart.parse("신미,신축,기유,-,9", BirthInfo.parse("1992-02-03 unknown M S"));
        assertEquals("경자", u.luckPillars(true).get(0).korean());
    }

    @Test
    void acceptsUnknownTime() {
        Chart c = Chart.parse("신미,신축,기유,-,1", BirthInfo.parse("1992-02-03 unknown F S"));
        assertNull(c.hour());
        assertEquals(3, c.pillars().size());
    }

    @Test
    void rejectsTamperedCharts() {
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,신축,경술,경오,1", me));   // 일주가 날짜와 다름
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,임인,기유,경오,1", me));   // 연간과 안 맞는 월주
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,신축,기유,갑오,1", me));   // 일간과 안 맞는 시주
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("갑자,병인,기유,경오,1", me));   // 생년과 안 맞는 연주
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,신축,기유,-,1", me));      // 시간을 아는데 시주 없음
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,신축,기유,경오,99", me));  // 대운 나이 범위 밖
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("무시해,신축,기유,경오,1", me)); // 간지가 아님
        assertThrows(IllegalArgumentException.class, () -> Chart.parse("신미,신축,기유,경오,1", null));
    }

    @Test
    void midnightBirthUsesPreviousDayPillar() {
        // 0:10 출생은 30분 보정으로 전날(무신일) 임자시. 주문의 날짜도 전날로 온다
        Chart c = Chart.parse("신미,신축,무신,임자,1", BirthInfo.parse("1992-02-02 00:10 F S"));
        assertEquals("임자", c.hour().korean());
    }

    @Test
    void promptContainsServerComputedChart() {
        Chart c = Chart.parse("신미,신축,기유,경오,1", me);
        String p = AiPrompt.user(c, me, LocalDate.of(2026, 12, 18));
        assertTrue(p.contains("일주 | 기유(己酉) | 일간(나) | 식신 | 경신 | 장생"));
        assertTrue(p.contains("시주 | 경오(庚午) | 상관 | 편인 | 병기정 | 건록"));
        assertTrue(p.contains("목0 화1 토3 금4 수0"));
        assertTrue(p.contains("일주 기준 인묘, 연주 기준 술해"));
        assertTrue(p.contains("31세~40세 (2023년부터): 을사"));
        assertTrue(p.contains("← 지금 대운"));
        assertTrue(p.contains("2027년: 정미(丁未)"));
        assertTrue(p.contains("만 34세"));
    }
}
