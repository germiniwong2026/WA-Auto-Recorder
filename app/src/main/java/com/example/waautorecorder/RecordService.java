package com.example.waautorecorder;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.media.MediaRecorder;
import android.os.IBinder;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecordService extends Service {
    public static final String START="START", STOP="STOP";
    private static final String CHANNEL="recording";
    private MediaRecorder recorder;
    private File current;
    @Override public void onCreate() { super.onCreate(); NotificationChannel ch = new NotificationChannel(CHANNEL,"Recording",NotificationManager.IMPORTANCE_LOW); getSystemService(NotificationManager.class).createNotificationChannel(ch); }
    private Notification notification(String msg) {
        Intent stop = new Intent(this, RecordService.class).setAction(STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("WA Recorder Prototype").setContentText(msg).setOngoing(true).addAction(android.R.drawable.ic_media_pause,"Stop recording",stopPi).build();
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (STOP.equals(intent == null ? null : intent.getAction())) { finishRecording(); stopSelf(); return START_NOT_STICKY; }
        if (!START.equals(intent == null ? null : intent.getAction()) || recorder != null) return START_NOT_STICKY;
        try {
            startForeground(100, notification("Recording microphone audio"), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            File dir = getExternalFilesDir("Recordings"); if (dir == null) throw new IllegalStateException("Storage unavailable");
            if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Cannot create directory");
            current = new File(dir, "WA_" + new SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(new Date()) + ".m4a");
            recorder = new MediaRecorder(this);
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(128000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(current.getAbsolutePath());
            recorder.prepare(); recorder.start();
        } catch (Exception ex) { android.util.Log.e("WARecorder","Recording start failed",ex); finishRecording(); stopSelf(); }
        return START_NOT_STICKY;
    }
    private void finishRecording() {
        if (recorder != null) {
            boolean success = true;
            try { recorder.stop(); } catch (RuntimeException ex) { success = false; }
            recorder.reset(); recorder.release(); recorder = null;
            if (!success && current != null) current.delete();
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
    }
    @Override public void onDestroy() { finishRecording(); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
