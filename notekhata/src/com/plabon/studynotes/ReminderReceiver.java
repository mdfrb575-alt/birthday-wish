package com.plabon.studynotes;
import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
import java.io.*;

public class ReminderReceiver extends BroadcastReceiver {
  public void onReceive(Context ctx, Intent intent) {
    if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) { reschedule(ctx); return; }
    String title = intent.getStringExtra("title");
    if (title == null) title = "নোট";
    NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationChannel ch = new NotificationChannel("revision", "Revision reminder",
          NotificationManager.IMPORTANCE_DEFAULT);
      ch.setDescription("নোট আবার পড়ার মনে করিয়ে দেওয়া");
      nm.createNotificationChannel(ch);
    }
    Intent open = new Intent(ctx, MainActivity.class);
    open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    PendingIntent pi = PendingIntent.getActivity(ctx, 7, open,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b = Build.VERSION.SDK_INT >= 26
        ? new Notification.Builder(ctx, "revision") : new Notification.Builder(ctx);
    b.setSmallIcon(android.R.drawable.ic_dialog_info)
     .setContentTitle("🔔 Revision-এর সময়")
     .setContentText("আজ পড়ো: " + title)
     .setStyle(new Notification.BigTextStyle().bigText("আজ এই নোটটা আবার পড়ো: " + title))
     .setContentIntent(pi).setAutoCancel(true);
    try { nm.notify((int) (System.currentTimeMillis() % 100000), b.build()); } catch (Exception e) {}
  }
  void reschedule(Context ctx) {
    try {
      File f = new File(ctx.getFilesDir(), "notes.json");
      if (!f.exists()) return;
      ByteArrayOutputStream bos = new ByteArrayOutputStream();
      FileInputStream in = new FileInputStream(f); byte[] buf = new byte[8192]; int n;
      while ((n = in.read(buf)) > 0) bos.write(buf, 0, n); in.close();
      JSONArray notes = new JSONArray(bos.toString("UTF-8"));
      AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
      long now = System.currentTimeMillis();
      for (int i = 0; i < notes.length(); i++) {
        JSONObject o = notes.optJSONObject(i);
        if (o == null || o.optBoolean("trash")) continue;
        long t = o.optLong("remindAt");
        if (t <= now) continue;
        Intent intent = new Intent(ctx, ReminderReceiver.class);
        intent.putExtra("title", o.optString("title"));
        intent.putExtra("id", o.optString("id"));
        PendingIntent pi = PendingIntent.getBroadcast(ctx, o.optString("id").hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.set(AlarmManager.RTC_WAKEUP, t, pi);
      }
    } catch (Exception e) {}
  }
}
