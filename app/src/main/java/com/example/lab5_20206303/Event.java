package com.example.lab5_20206303;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

public class Event {

    public static final String PERIODICITY_ONCE = "once";
    public static final String PERIODICITY_ANNUAL = "annual";

    private final String id;
    private String name;
    private int year;
    private int month;
    private int day;
    private int hour;
    private int minute;
    private boolean hasTime;
    private String periodicity;
    private int leadDays;

    public Event() {
        this.id = UUID.randomUUID().toString();
        this.periodicity = PERIODICITY_ONCE;
        this.leadDays = 1;
        this.hour = 9;
        this.minute = 0;
        this.hasTime = false;
    }

    public Event(String id) {
        this.id = id;
        this.periodicity = PERIODICITY_ONCE;
        this.leadDays = 1;
        this.hour = 9;
        this.minute = 0;
        this.hasTime = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public boolean hasTime() {
        return hasTime;
    }

    public void setHasTime(boolean hasTime) {
        this.hasTime = hasTime;
    }

    public String getPeriodicity() {
        return periodicity;
    }

    public void setPeriodicity(String periodicity) {
        this.periodicity = periodicity;
    }

    public int getLeadDays() {
        return leadDays;
    }

    public void setLeadDays(int leadDays) {
        this.leadDays = leadDays;
    }

    public boolean isAnnual() {
        return PERIODICITY_ANNUAL.equals(periodicity);
    }

    public LocalDateTime getEventDateTime() {
        LocalTime time = hasTime ? LocalTime.of(hour, minute) : LocalTime.of(9, 0);
        return LocalDateTime.of(year, month, day, time.getHour(), time.getMinute());
    }

    public LocalDateTime getNextOccurrenceDateTime() {
        LocalDateTime baseDateTime = getEventDateTime();
        if (!isAnnual()) {
            return baseDateTime;
        }

        LocalDateTime now = LocalDateTime.now();
        int safeDay = Math.min(day, java.time.YearMonth.of(now.getYear(), month).lengthOfMonth());
        LocalDateTime thisYear = LocalDateTime.of(now.getYear(), month, safeDay, baseDateTime.getHour(), baseDateTime.getMinute());
        if (thisYear.isBefore(now)) {
            return thisYear.plusYears(1);
        }
        return thisYear;
    }

    public LocalDate getNextOccurrenceDate() {
        return getNextOccurrenceDateTime().toLocalDate();
    }

    public long getNotificationTriggerMillis() {
        LocalDateTime next = getNextOccurrenceDateTime().minusDays(leadDays);
        return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public boolean matchesMonthDay(int monthValue, int dayValue) {
        return month == monthValue && day == dayValue;
    }

    public String getDisplayDate() {
        return String.format("%02d/%02d/%04d", day, month, year);
    }

    public String getDisplayTime() {
        if (!hasTime) {
            return "";
        }
        return String.format("%02d:%02d", hour, minute);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("year", year);
        json.put("month", month);
        json.put("day", day);
        json.put("hour", hour);
        json.put("minute", minute);
        json.put("hasTime", hasTime);
        json.put("periodicity", periodicity);
        json.put("leadDays", leadDays);
        return json;
    }

    public static Event fromJson(JSONObject json) throws JSONException {
        Event event = new Event(json.getString("id"));
        event.setName(json.optString("name", ""));
        event.setYear(json.optInt("year", 0));
        event.setMonth(json.optInt("month", 0));
        event.setDay(json.optInt("day", 0));
        event.setHour(json.optInt("hour", 9));
        event.setMinute(json.optInt("minute", 0));
        event.setHasTime(json.optBoolean("hasTime", false));
        event.setPeriodicity(json.optString("periodicity", PERIODICITY_ONCE));
        event.setLeadDays(json.optInt("leadDays", 1));
        return event;
    }
}
