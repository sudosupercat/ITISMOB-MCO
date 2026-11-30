package com.itismob.s03.group5.cinemoto;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Iterator;

public class ReminderManager {
    // Per the flow: event dialog appears 5 days, 3 days and 1 day before the screening
    private static final int[] EVENT_MILESTONES = {5, 3, 1};

    private static ReminderManager instance;

    private final ArrayList<Screening> reminders = new ArrayList<>();
    private final HashSet<String> eventsShown = new HashSet<>();
    private final HashSet<Screening> feedbackAsked = new HashSet<>();

    private ReminderManager() {}

    public static synchronized ReminderManager getInstance() {
        if (instance == null) instance = new ReminderManager();
        return instance;
    }

    // ---------- Confirmation ----------
    public boolean addReminder(Screening s) {
        if (hasReminder(s)) return false;
        reminders.add(s);
        return true;
    }

    public boolean hasReminder(Screening s) {
        for (Screening r : reminders) {
            if (isSame(r, s)) return true;
        }
        return false;
    }

    public void removeReminder(Screening s) {
        Iterator<Screening> it = reminders.iterator();
        while (it.hasNext()) {
            Screening r = it.next();
            if (isSame(r, s)) {
                PhoneReminders.cancel(r);
                it.remove();
            }
        }
    }

    private boolean isSame(Screening a, Screening b) {
        return a.getStartMillis() == b.getStartMillis()
                && a.getMovie().getTitle().equals(b.getMovie().getTitle())
                && a.getCinema().getName().equals(b.getCinema().getName());
    }

    public boolean hasReminderForMovie(Movie movie) {
        for (Screening r : reminders) {
            if (r.getMovie().getTitle().equals(movie.getTitle())) return true;
        }
        return false;
    }

    // ---------- Profile > Notifications list ----------
    public ArrayList<Notification> getReminderNotifications() {
        ArrayList<Notification> list = new ArrayList<>();
        for (Screening s : reminders) {
            list.add(new Notification(s.getMovie().getTitle(),
                    s.getCinema().getName(), s.getFormattedDateTime()));
        }
        return list;
    }

    public void removeRemindersForMovie(String movieTitle) {
        Iterator<Screening> it = reminders.iterator();
        while (it.hasNext()) {
            Screening r = it.next();
            if (r.getMovie().getTitle().equals(movieTitle)) {
                PhoneReminders.cancel(r);
                it.remove();
            }
        }
    }

    public void removeReminder(String movieTitle, String cinemaName, String dateTimeStr) {
        Iterator<Screening> it = reminders.iterator();
        while (it.hasNext()) {
            Screening s = it.next();
            if (s.getMovie().getTitle().equals(movieTitle)
                    && s.getCinema().getName().equals(cinemaName)
                    && s.getFormattedDateTime().equals(dateTimeStr)) {
                PhoneReminders.cancel(s);
                it.remove();
            }
        }
    }

    // ---------- Event Notification ----------
    public Screening getNextDueEvent() {
        long now = System.currentTimeMillis();
        for (Screening s : reminders) {
            if (s.getEndMillis() <= now) continue;
            int days = s.getDaysUntil();
            for (int milestone : EVENT_MILESTONES) {
                if (days == milestone && !eventsShown.contains(eventKey(s, milestone))) {
                    return s;
                }
            }
        }
        return null;
    }

    public void markEventShown(Screening s) {
        eventsShown.add(eventKey(s, s.getDaysUntil()));
    }

    private String eventKey(Screening s, int days) {
        return s.getStartMillis() + "|" + s.getMovie().getTitle() + "|"
                + s.getCinema().getName() + "|" + days;
    }

    // ---------- Feedback Notification ----------

    public Screening getPendingFeedback() {
        long now = System.currentTimeMillis();
        for (Screening s : reminders) {
            if (s.getEndMillis() < now && !feedbackAsked.contains(s)) return s;
        }
        return null;
    }

    public void markFeedbackAsked(Screening s) {
        feedbackAsked.add(s);
    }

    // ---------- Demo ----------
    public void loadDemoData() {
        if (!reminders.isEmpty()) return;
        ArrayList<Movie> movies = DataGenerator.generateMovieData();
        ArrayList<Cinema> cinemas = DataGenerator.generateCinemaData();
        reminders.add(new Screening(movies.get(0), cinemas.get(0), fromNow(3, 0)));   // 3 days
        reminders.add(new Screening(movies.get(2), cinemas.get(1), fromNow(1, 0)));   // tomorrow
        reminders.add(new Screening(movies.get(1), cinemas.get(2), fromNow(0, -4)));  // ended -> feedback
    }

    private static long fromNow(int days, int hours) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        c.add(Calendar.HOUR_OF_DAY, hours);
        return c.getTimeInMillis();
    }
}
