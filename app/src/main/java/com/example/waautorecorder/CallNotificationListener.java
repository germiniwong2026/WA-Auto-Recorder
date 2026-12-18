package com.example.waautorecorder;

import android.app.*;
import android.content.Intent;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.Locale;

public class CallNotificationListener extends NotificationListenerService {
    private static final String CHANNEL="call_detected";
    @Override public void onCreate() { super.onCreate(); getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"WhatsApp Call Detected",NotificationManager.IMPORTANCE_HIGH)); }
    @Override public void onNotificationPosted(StatusBarNotification note) {
        String pkg = note.getPackageName();
        if (!"com.whatsapp".equals(pkg) && !"com.whatsapp.w4b".equals(pkg)) return;
        Notification n = note.getNotification();
        String title = String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TITLE, ""));
        String text = String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TEXT, ""));
        String combined = (title + " " + text).toLowerCase(Locale.ROOT);
        // Heuristic only. WhatsApp notification wording varies by version and language.
        if (!combined.contains("call") && !combined.contains("calling") && !combined.contains("ringing")) return;
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 2, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification candidate = new Notification.Builder(this,CHANNEL)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Possible WhatsApp call")
            .setContentText("Tap to open recorder and start with consent")
            .setContentIntent(pi).setAutoCancel(true).build();
        getSystemService(NotificationManager.class).notify(200,candidate);
    }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        // Removal is NOT proof of call completion, so never stop a user's recording here.
    }
}
