package com.itismob.s03.group5.cinemoto;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Iterator;

/**
 * Stores the user's reminders. They are saved on the phone (per logged-in user), so they
 * survive closing the app and deleted ones stay deleted.
 */
public class ReminderManager {
    // Per the flow: event dialog appears 5 days, 3 days and 1 day before the screening
    private static final int[] EVENT_MILESTONES = {5, 3, 1};
    private static final String PREFS_NAME = "CinemotoReminders";

    private static ReminderManager instance;

    private final ArrayList<Screening> reminders = new ArrayList<>();
    private final HashSet<String> eventsShown = new HashSet<>();
    private final HashSet<String> feedbackAsked = new HashSet<>();

    private Context appContext;
    private String loadedUid = null;

    private ReminderManager() {}

    public static synchronized ReminderManager getInstance() {
        if (instance == null) instance = new ReminderManager();
        return instance;
    }

    // ---------- Saving / loading ----------
    public synchronized void init(Context context) {
        appContext = context.getApplicationContext();
        PhoneReminders.setContext(appContext);

        String uid = currentUid();
        if (uid.equals(loadedUid)) return;

        reminders.clear();
        eventsShown.clear();
        feedbackAsked.clear();
        loadedUid = uid;
        load();

        // Phone alarms are cleared when the phone restarts, so set them again
        for (Screening s : reminders) {
            PhoneReminders.schedule(appContext, s);
        }
    }

    private String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getUid() : "guest";
    }

    private void load() {
        SharedPreferences p = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(p.getString("reminders_" + loadedUid, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Movie m = new Movie();
                m.setTitle(o.getString("title"));
                m.setRuntime(o.optString("runtime", ""));
                Cinema c = new Cinema(o.getString("cinema"), "", "", "", new String[]{});
                reminders.add(new Screening(m, c, o.getLong("start")));
            }
        } catch (JSONException ignored) {
            // corrupted data: start with an empty list
        }
        eventsShown.addAll(p.getStringSet("events_" + loadedUid, new HashSet<String>()));
        feedbackAsked.addAll(p.getStringSet("feedback_" + loadedUid, new HashSet<String>()));
    }

    private void save() {
        if (appContext == null || loadedUid == null) return;
        try {
            JSONArray arr = new JSONArray();
            for (Screening s : reminders) {
                JSONObject o = new JSONObject();
                o.put("title", s.getMovie().getTitle());
                o.put("runtime", s.getMovie().getRuntime());
                o.put("cinema", s.getCinema().getName());
                o.put("start", s.getStartMillis());
                arr.put(o);
            }
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putString("reminders_" + loadedUid, arr.toString())
                    .putStringSet("events_" + loadedUid, new HashSet<>(eventsShown))
                    .putStringSet("feedback_" + loadedUid, new HashSet<>(feedbackAsked))
                    .apply();
        } catch (JSONException ignored) {
        }
    }

    // ---------- Confirmation ----------
    public boolean addReminder(Screening s) {
        if (hasReminder(s)) return false;
        reminders.add(s);
        save();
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
        save();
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
        save();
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
        save();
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
        save();
    }

    private String screeningKey(Screening s) {
        return s.getStartMillis() + "|" + s.getMovie().getTitle() + "|" + s.getCinema().getName();
    }

    private String eventKey(Screening s, int days) {
        return screeningKey(s) + "|" + days;
    }

    // ---------- Feedback Notification ----------
    public Screening getPendingFeedback() {
        long now = System.currentTimeMillis();
        for (Screening s : reminders) {
            if (s.getEndMillis() < now && !feedbackAsked.contains(screeningKey(s))) return s;
        }
        return null;
    }

    public void markFeedbackAsked(Screening s) {
        feedbackAsked.add(screeningKey(s));
        save();
    }
    public void loadDemoData() {
    }
}
