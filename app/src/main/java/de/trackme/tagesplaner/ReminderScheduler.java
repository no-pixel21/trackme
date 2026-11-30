package de.trackme.tagesplaner;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

/** Plant Erinnerungen als Alarme, damit sie auch bei geschlossener App kommen. */
public class ReminderScheduler {

    private static final String PREFS = "reminders";
    private static final String KEY_JSON = "json";
    private static final String KEY_IDS = "ids";

    private static PendingIntent intentFor(Context c, int id, String title, String text) {
        Intent i = new Intent(c, ReminderReceiver.class);
        if (title != null) {
            i.putExtra("id", id);
            i.putExtra("title", title);
            i.putExtra("text", text);
        }
        return PendingIntent.getBroadcast(c, id, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    public static void apply(Context c, String json) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);

        String old = sp.getString(KEY_IDS, "");
        if (!old.isEmpty()) {
            for (String s : old.split(",")) {
                try {
                    am.cancel(intentFor(c, Integer.parseInt(s), null, null));
                } catch (Exception ignored) {
                }
            }
        }

        StringBuilder ids = new StringBuilder();
        try {
            JSONArray arr = new JSONArray(json);
            long now = System.currentTimeMillis();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                long at = o.getLong("at");
                if (at <= now) continue;
                int id = o.getInt("id");
                set(am, at, intentFor(c, id, o.getString("title"), o.optString("text")));
                if (ids.length() > 0) ids.append(',');
                ids.append(id);
            }
        } catch (Exception ignored) {
        }
        sp.edit().putString(KEY_JSON, json).putString(KEY_IDS, ids.toString()).apply();
    }

    public static void restore(Context c) {
        String json = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_JSON, "[]");
        apply(c, json);
    }

    private static void set(AlarmManager am, long at, PendingIntent p) {
        try {
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        }
    }
}
