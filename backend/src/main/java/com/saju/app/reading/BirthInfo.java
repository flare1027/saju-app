package com.saju.app.reading;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * 주문의 birthInfo 문자열. 형식: "1992-02-03 13:10 F S" (날짜 · 시각 또는 unknown · M/F · 음력 L/양력 S).
 * 날짜는 일주에 맞춘 양력 날짜다.
 */
public record BirthInfo(LocalDate date, String time, boolean male, boolean lunarInput) {

    public boolean timeKnown() { return time != null; }

    /** 읽을 수 없으면 null */
    public static BirthInfo parse(String info) {
        if (info == null) return null;
        String[] p = info.trim().split(" ");
        if (p.length != 4) return null;
        try {
            LocalDate date = LocalDate.parse(p[0]);
            String time = p[1].equals("unknown") ? null : p[1];
            if (time != null && !time.matches("([01]\\d|2[0-3]):[0-5]\\d")) return null;
            if (!p[2].equals("M") && !p[2].equals("F")) return null;
            if (!p[3].equals("L") && !p[3].equals("S")) return null;
            return new BirthInfo(date, time, p[2].equals("M"), p[3].equals("L"));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
