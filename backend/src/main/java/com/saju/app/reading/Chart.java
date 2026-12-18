package com.saju.app.reading;

import java.util.ArrayList;
import java.util.List;

/**
 * 프론트에서 계산해 보낸 사주 원국. 형식: "신미,신축,기유,경오,1" (연·월·일·시주, 시간을 모르면 "-", 마지막은 대운 시작 나이).
 * 절기 계산이 필요한 연주·월주·대운 나이는 프론트(manseryeok)가 계산하고,
 * 서버는 parse에서 값이 서로 맞는지 검사한 것만 받는다. AI 프롬프트에는 검사를 통과한 간지만 들어간다.
 */
public record Chart(Ganji.Pillar year, Ganji.Pillar month, Ganji.Pillar day, Ganji.Pillar hour, int luckStartAge) {

    public static final int MAX_LENGTH = 40;

    /** 검사에 실패하면 IllegalArgumentException */
    public static Chart parse(String text, BirthInfo birth) {
        if (text == null || text.length() > MAX_LENGTH || birth == null) throw new IllegalArgumentException("사주 정보가 없어요.");
        String[] p = text.split(",");
        if (p.length != 5) throw new IllegalArgumentException("사주 정보 형식이 달라요.");

        Ganji.Pillar year = Ganji.of(p[0]), month = Ganji.of(p[1]), day = Ganji.of(p[2]);
        Ganji.Pillar hour = p[3].equals("-") ? null : Ganji.of(p[3]);
        int age;
        try {
            age = Integer.parseInt(p[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("대운 나이가 숫자가 아니에요.");
        }
        if (age < 0 || age > 10) throw new IllegalArgumentException("대운 나이가 범위를 벗어났어요.");

        int y = birth.date().getYear();
        if (!year.equals(Ganji.yearPillar(y)) && !year.equals(Ganji.yearPillar(y - 1)))
            throw new IllegalArgumentException("연주가 생년과 맞지 않아요.");
        if (Ganji.monthStem(year.stem(), month.branch()) != month.stem())
            throw new IllegalArgumentException("월주가 연주와 맞지 않아요.");
        if (!day.equals(Ganji.dayPillar(birth.date())))
            throw new IllegalArgumentException("일주가 날짜와 맞지 않아요.");
        if ((hour == null) == birth.timeKnown())
            throw new IllegalArgumentException("시주와 태어난 시간이 맞지 않아요.");
        if (hour != null && Ganji.hourStem(day.stem(), hour.branch()) != hour.stem())
            throw new IllegalArgumentException("시주가 일주와 맞지 않아요.");
        return new Chart(year, month, day, hour, age);
    }

    public String format() {
        return String.join(",", year.korean(), month.korean(), day.korean(), hour == null ? "-" : hour.korean(), String.valueOf(luckStartAge));
    }

    /** 양년생 남자·음년생 여자는 순행, 그 반대는 역행 */
    public boolean luckForward(boolean male) {
        return Ganji.isYang(year.stem()) == male;
    }

    /** 대운 10개. 월주에서 한 칸씩 나아가거나 물러난다 */
    public List<Ganji.Pillar> luckPillars(boolean male) {
        int step = luckForward(male) ? 1 : -1;
        int base = Ganji.index(month);
        List<Ganji.Pillar> list = new ArrayList<>();
        for (int i = 1; i <= 10; i++) list.add(Ganji.byIndex(base + step * i));
        return list;
    }

    /** 시주를 모르면 빠진 원국 기둥 (시·일·월·연 순서) */
    public List<Ganji.Pillar> pillars() {
        List<Ganji.Pillar> list = new ArrayList<>();
        if (hour != null) list.add(hour);
        list.add(day);
        list.add(month);
        list.add(year);
        return list;
    }
}
