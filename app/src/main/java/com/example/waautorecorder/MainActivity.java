package com.example.waautorecorder;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;

public class MainActivity extends Activity {
    private TextView status;
    private void runRecord(String action) {
        Intent intent = new Intent(this, RecordService.class).setAction(action);
        try {
            if (RecordService.START.equals(action)) startForegroundService(intent);
            else startService(intent);
        } catch (Exception ex) { Toast.makeText(this, ex.getMessage(), Toast.LENGTH_LONG).show(); }
    }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(32,48,32,32);
        TextView title = new TextView(this); title.setText("WA Recorder Prototype\nHONOR X9b / MagicOS 9\n\nUse with consent. Keep WhatsApp on speakerphone.\n\nCall detection shows a notification: tap it to open this screen, then tap Start. Android does not reliably permit background microphone auto-start."); title.setTextSize(18); panel.addView(title);
        Button permissions = new Button(this); permissions.setText("1. Grant microphone / notification permissions"); permissions.setOnClickListener(v -> {
            if (android.os.Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS}, 12);
            else requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 12);
        }); panel.addView(permissions);
        Button access = new Button(this); access.setText("2. Enable notification access"); access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))); panel.addView(access);
        Button start = new Button(this); start.setText("3. Start recording (when call is connected)"); start.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) { Toast.makeText(this,"Grant microphone permission first",Toast.LENGTH_SHORT).show(); return; }
            runRecord(RecordService.START);
        }); panel.addView(start);
        Button stop = new Button(this); stop.setText("Stop and save recording"); stop.setOnClickListener(v -> runRecord(RecordService.STOP)); panel.addView(stop);
        status = new TextView(this); status.setTextSize(15); panel.addView(status);
        Button refresh = new Button(this); refresh.setText("Refresh saved recording list"); refresh.setOnClickListener(v -> refresh()); panel.addView(refresh);
        setContentView(panel); refresh();
    }
    @Override protected void onResume() { super.onResume(); if (status != null) refresh(); }
    private void refresh() {
        File dir = getExternalFilesDir("Recordings");
        File[] files = dir == null ? null : dir.listFiles((f, name) -> name.endsWith(".m4a"));
        StringBuilder text = new StringBuilder("Recordings (app-specific files):\n");
        if (files == null || files.length == 0) text.append("None yet");
        else for (File f : files) text.append(f.getName()).append(" (" ).append(f.length()/1024).append(" KB)\n");
        status.setText(text.toString());
    }
}
