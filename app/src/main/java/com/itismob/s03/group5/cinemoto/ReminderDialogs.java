package com.itismob.s03.group5.cinemoto;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ReminderDialogs {

    // ---------- 1) CONFIRMATION ----------

    public static void showConfirmation(Context context, Screening screening, Runnable onYes) {
        ReminderManager.getInstance().init(context);
        if (screening.getStartMillis() <= System.currentTimeMillis()) {
            Toast.makeText(context, "This screening has already started.", Toast.LENGTH_SHORT).show();
            return;
        }
        String message = "Would you like to be reminded about the selected screening of "
                + screening.getMovie().getTitle() + " at "
                + screening.getCinema().getName() + " on "
                + screening.getFormattedDate() + ", "
                + screening.getFormattedTime() + "?";

        showYesNo(context, null, message,
                () -> {
                    boolean added = ReminderManager.getInstance().addReminder(screening);
                    if (added) {
                        // Phone notifications (status bar): ask permission, then schedule 5, 3, 1 day before
                        PhoneReminders.requestPermissionIfNeeded(context);
                        PhoneReminders.schedule(context, screening);
                    }
                    String title = screening.getMovie().getTitle();
                    Toast.makeText(context,
                            added ? "Notification for " + title + " has been added."
                                    : "A notification for " + title + " is already set.",
                            Toast.LENGTH_SHORT).show();
                    if (onYes != null) onYes.run();
                },
                null);
    }

    // ---------- 2) EVENT NOTIFICATION ----------
    public static boolean maybeShowEventNotification(Activity activity) {
        if (activity.isFinishing()) return false;
        ReminderManager manager = ReminderManager.getInstance();
        manager.init(activity);
        Screening due = manager.getNextDueEvent();
        if (due == null) return false;

        manager.markEventShown(due); // so this milestone won't pop up again

        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_event_notification, null);
        ((TextView) view.findViewById(R.id.tvEventTitle)).setText(getEventTitle(due.getDaysUntil()));
        ((TextView) view.findViewById(R.id.tvEventBody)).setText("See you there!");
        ((TextView) view.findViewById(R.id.tvEventDetails)).setText(due.getMovie().getTitle()
                + " • " + due.getCinema().getName() + "\n" + due.getFormattedDateTime());

        AlertDialog dialog = buildDialog(activity, view);
        view.findViewById(R.id.btnEventClose).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
        return true;
    }

    private static String getEventTitle(int daysUntil) {
        if (daysUntil <= 0) return "Your screening is today!";
        if (daysUntil == 1) return "Your screening is tomorrow!";
        return "Screening in " + daysUntil + " days!";
    }

    // ---------- 3) FEEDBACK ----------
    public static boolean maybeShowFeedbackPrompt(Activity activity) {
        if (activity.isFinishing()) return false;
        ReminderManager manager = ReminderManager.getInstance();
        manager.init(activity);
        Screening pending = manager.getPendingFeedback();
        if (pending == null) return false;

        manager.markFeedbackAsked(pending); // so it won't pop up again on every onResume

        showYesNo(activity, "How was the movie!",
                "Would you like to share your movie experience? Thank you!",
                () -> {
                    // YES -> Feedback screen [10]. false = movie review (true would be cinema review)
                    Intent intent = new Intent(activity, FeedbackActivity.class);
                    intent.putExtra("isCinemaReview", false);
                    activity.startActivity(intent);
                },
                null);
        return true;
    }
    private static String lastCheckedUid = null;

    /**
     * Shows at most ONE popup per app launch (per logged-in user): the Event dialog first,
     * and if there isn't one, the Feedback prompt. Returning to the home screen from
     * another screen does not show it again. Fully close and reopen the app to check again.
     */
    public static void maybeShowPopups(Activity activity) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || activity.isFinishing()) return;      // not logged in yet
        if (user.getUid().equals(lastCheckedUid)) return;        // already checked this launch
        lastCheckedUid = user.getUid();

        if (!maybeShowEventNotification(activity)) {
            maybeShowFeedbackPrompt(activity);
        }
    }

    // ---------- shared helpers ----------

    private static AlertDialog buildDialog(Context context, View view) {
        AlertDialog dialog = new AlertDialog.Builder(context).setView(view).create();
        dialog.setCancelable(true);           // tapping the background closes it
        dialog.setCanceledOnTouchOutside(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }

    private static void showYesNo(Context context, String title, String message,
                                  Runnable onYes, Runnable onNo) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_yes_no, null);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = view.findViewById(R.id.tvDialogMessage);

        if (title == null) {
            tvTitle.setVisibility(View.GONE);
        } else {
            tvTitle.setText(title);
        }
        tvMessage.setText(message);

        AlertDialog dialog = buildDialog(context, view);

        view.findViewById(R.id.btnDialogYes).setOnClickListener(v -> {
            dialog.dismiss();
            if (onYes != null) onYes.run();
        });
        view.findViewById(R.id.btnDialogNo).setOnClickListener(v -> {
            dialog.dismiss();
            if (onNo != null) onNo.run();
        });
        view.findViewById(R.id.btnDialogClose).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
