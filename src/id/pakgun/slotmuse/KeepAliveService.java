package id.pakgun.slotmuse;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/**
 * Layanan latar depan opsional per slot: menjaga proses slot tetap hidup
 * saat pengguna berpindah aplikasi. Hanya berjalan bila pengguna
 * menyalakan sakelar "Jaga slot tetap hidup" dan membuka slotnya.
 */
public abstract class KeepAliveService extends Service {

    private static final String CHANNEL = "slotmuse-keepalive";
    static final String ACTION_STOP = "id.pakgun.slotmuse.STOP_KEEPALIVE";

    protected abstract int slot();

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        String name = intent != null ? intent.getStringExtra("slotName") : null;
        if (name == null || name.isEmpty()) name = "Akun " + slot();
        startForegroundWithNotification(name);
        return START_STICKY;
    }

    private void startForegroundWithNotification(String name) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26 && nm != null
                && nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL,
                    "Slot tetap hidup", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Menjaga slot akun yang dibuka tetap berjalan");
            nm.createNotificationChannel(ch);
        }

        Intent open = new Intent(this, SlotStore.accountClass(slot()));
        open.putExtra("slotName", name);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent openPi = PendingIntent.getActivity(this, slot(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stop = new Intent(this, SlotStore.serviceClass(slot()));
        stop.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 100 + slot(), stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL)
                : new Notification.Builder(this);
        Notification n = b
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(name + " tetap hidup")
                .setContentText("SlotMuse menjaga slot ini berjalan di latar belakang")
                .setContentIntent(openPi)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Berhenti", stopPi).build())
                .build();

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1000 + slot(), n,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1000 + slot(), n);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
