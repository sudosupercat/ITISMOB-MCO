package com.itismob.s03.group5.cinemoto;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.ActivityCompat;

import java.util.Calendar;

public class PhoneReminders {
    private static final int[] MILESTONES = {5, 3, 1};
    private static final int NOTIFY_HOUR = 9; // 9:00 AM
    private static final int PERMISSION_REQUEST_CODE = 1001;

    private static Context appContext;

    public static void setContext(Context context) {
        appContext = context.getApplicationContext();
    }

    public static int schedule(Context context, Screening s) {
        appContext = context.getApplicationContext();
        NotificationHelper.createChannel(appContext);
        AlarmManager am = (AlarmManager) appContext.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return 0;

        int scheduled = 0;
        long now = System.currentTimeMillis();
        for (int days : MILESTONES) {
            long trigger = triggerTime(s, days);
            if (trigger <= now) continue;
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, buildIntent(appContext, s, days));
            scheduled++;
        }
        return scheduled;
    }
    public static void cancel(Screening s) {
        if (appContext == null) return;
        AlarmManager am = (AlarmManager) appContext.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        for (int days : MILESTONES) {
            am.cancel(buildIntent(appContext, s, days));
        }
    }
    public static void requestPermissionIfNeeded(Context context) {
        if (Build.VERSION.SDK_INT >= 33 && context instanceof Activity
                && !NotificationHelper.canPost(context)) {
            ActivityCompat.requestPermissions((Activity) context,
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    PERMISSION_REQUEST_CODE);
        }
    }

    private static long triggerTime(Screening s, int daysBefore) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(s.getStartMillis());
        c.add(Calendar.DAY_OF_YEAR, -daysBefore);
        c.set(Calendar.HOUR_OF_DAY, NOTIFY_HOUR);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static int requestCode(Screening s, int days) {
        String key = s.getStartMillis() + "|" + s.getMovie().getTitle() + "|" + s.getCinema().getName();
        return key.hashCode() * 31 + days;
    }

    private static PendingIntent buildIntent(Context context, Screening s, int days) {
        int code = requestCode(s, days);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(ReminderReceiver.EXTRA_ID, code);
        intent.putExtra(ReminderReceiver.EXTRA_TITLE, getTitle(days));
        intent.putExtra(ReminderReceiver.EXTRA_TEXT, s.getMovie().getTitle() + " at "
                + s.getCinema().getName() + "\n" + s.getFormattedDateTime());
        return PendingIntent.getBroadcast(context, code, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static String getTitle(int days) {
        return days == 1 ? "Your screening is tomorrow!" : "Screening in " + days + " days!";
    }
}
