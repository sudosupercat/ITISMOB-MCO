package com.itismob.s03.group5.cinemoto;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String EXTRA_ID = "notif_id";
    public static final String EXTRA_TITLE = "notif_title";
    public static final String EXTRA_TEXT = "notif_text";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra(EXTRA_TITLE);
        String text = intent.getStringExtra(EXTRA_TEXT);
        NotificationHelper.show(context,
                intent.getIntExtra(EXTRA_ID, 0),
                title != null ? title : "Screening reminder",
                text != null ? text : "You have an upcoming screening.");
    }
}
