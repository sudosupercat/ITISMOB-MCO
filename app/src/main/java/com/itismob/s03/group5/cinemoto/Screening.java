package com.itismob.s03.group5.cinemoto;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Screening {
    private final Movie movie;
    private final Cinema cinema;
    private final long startMillis;

    public Screening(Movie movie, Cinema cinema, long startMillis) {
        this.movie = movie;
        this.cinema = cinema;
        this.startMillis = startMillis;
    }

    public static Screening fromTimeLabel(Movie movie, Cinema cinema, Calendar date, String timeLabel) {
        try {
            Date parsed = new SimpleDateFormat("h:mm a", Locale.ENGLISH).parse(timeLabel.trim());
            if (parsed == null) return null;
            Calendar time = Calendar.getInstance();
            time.setTime(parsed);
            Calendar c = (Calendar) date.clone();
            c.set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY));
            c.set(Calendar.MINUTE, time.get(Calendar.MINUTE));
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            return new Screening(movie, cinema, c.getTimeInMillis());
        } catch (ParseException e) {
            return null;
        }
    }

    public Movie getMovie() { return movie; }
    public Cinema getCinema() { return cinema; }
    public long getStartMillis() { return startMillis; }

    public String getFormattedDate() {
        return new SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH).format(new Date(startMillis));
    }

    public String getFormattedTime() {
        return new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date(startMillis));
    }

    // Same style as DataGenerator: "December 25, 2026 @ 4:30 PM"
    public String getFormattedDateTime() {
        return getFormattedDate() + " @ " + getFormattedTime();
    }
    public int getDaysUntil() {
        Calendar today = Calendar.getInstance();
        zeroTime(today);
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(startMillis);
        zeroTime(day);
        return (int) Math.round((day.getTimeInMillis() - today.getTimeInMillis()) / 86400000.0);
    }
    public long getEndMillis() {
        String runtime = movie.getRuntime() == null ? "" : movie.getRuntime();
        int hours = 0, minutes = 0;
        Matcher h = Pattern.compile("(\\d+)\\s*h").matcher(runtime);
        Matcher m = Pattern.compile("(\\d+)\\s*m").matcher(runtime);
        if (h.find()) hours = Integer.parseInt(h.group(1));
        if (m.find()) minutes = Integer.parseInt(m.group(1));
        return startMillis + (hours * 60L + minutes) * 60_000L;
    }

    private static void zeroTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }
}
