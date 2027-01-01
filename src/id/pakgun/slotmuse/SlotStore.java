package id.pakgun.slotmuse;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Penyimpanan sederhana berbasis berkas. Dipakai lintas proses (tiap slot
 * proses sendiri), jadi SharedPreferences dihindari: satu berkas kecil
 * per keperluan, tidak ada yang ditulis bersamaan oleh dua proses.
 */
final class SlotStore {
    /** Slot yang disiapkan di manifest; yang ditampilkan mulai dari 10 dan bisa ditambah. */
    static final int MAX_SLOTS = 30;
    static final int DEFAULT_SLOTS = 10;

    private SlotStore() {}

    static Class<?> accountClass(int slot) {
        switch (slot) {
            case 1: return Acc1Activity.class;
            case 2: return Acc2Activity.class;
            case 3: return Acc3Activity.class;
            case 4: return Acc4Activity.class;
            case 5: return Acc5Activity.class;
            case 6: return Acc6Activity.class;
            case 7: return Acc7Activity.class;
            case 8: return Acc8Activity.class;
            case 9: return Acc9Activity.class;
            case 10: return Acc10Activity.class;
            case 11: return Acc11Activity.class;
            case 12: return Acc12Activity.class;
            case 13: return Acc13Activity.class;
            case 14: return Acc14Activity.class;
            case 15: return Acc15Activity.class;
            case 16: return Acc16Activity.class;
            case 17: return Acc17Activity.class;
            case 18: return Acc18Activity.class;
            case 19: return Acc19Activity.class;
            case 20: return Acc20Activity.class;
            case 21: return Acc21Activity.class;
            case 22: return Acc22Activity.class;
            case 23: return Acc23Activity.class;
            case 24: return Acc24Activity.class;
            case 25: return Acc25Activity.class;
            case 26: return Acc26Activity.class;
            case 27: return Acc27Activity.class;
            case 28: return Acc28Activity.class;
            case 29: return Acc29Activity.class;
            case 30: return Acc30Activity.class;
            default: return Acc1Activity.class;
        }
    }

    static Class<?> serviceClass(int slot) {
        switch (slot) {
            case 1: return SlotService1.class;
            case 2: return SlotService2.class;
            case 3: return SlotService3.class;
            case 4: return SlotService4.class;
            case 5: return SlotService5.class;
            case 6: return SlotService6.class;
            case 7: return SlotService7.class;
            case 8: return SlotService8.class;
            case 9: return SlotService9.class;
            case 10: return SlotService10.class;
            case 11: return SlotService11.class;
            case 12: return SlotService12.class;
            case 13: return SlotService13.class;
            case 14: return SlotService14.class;
            case 15: return SlotService15.class;
            case 16: return SlotService16.class;
            case 17: return SlotService17.class;
            case 18: return SlotService18.class;
            case 19: return SlotService19.class;
            case 20: return SlotService20.class;
            case 21: return SlotService21.class;
            case 22: return SlotService22.class;
            case 23: return SlotService23.class;
            case 24: return SlotService24.class;
            case 25: return SlotService25.class;
            case 26: return SlotService26.class;
            case 27: return SlotService27.class;
            case 28: return SlotService28.class;
            case 29: return SlotService29.class;
            case 30: return SlotService30.class;
            default: return SlotService1.class;
        }
    }

    /** Berapa slot yang ditampilkan sekarang (10..MAX_SLOTS), tersimpan di berkas. */
    static int visibleCount(Context ctx) {
        String raw = readFile(new File(ctx.getFilesDir(), "slot-count.txt"));
        if (raw != null) {
            try {
                int n = Integer.parseInt(raw.trim());
                return Math.max(DEFAULT_SLOTS, Math.min(MAX_SLOTS, n));
            } catch (NumberFormatException ignored) {
            }
        }
        return DEFAULT_SLOTS;
    }

    static void setVisibleCount(Context ctx, int n) {
        writeFile(new File(ctx.getFilesDir(), "slot-count.txt"),
                String.valueOf(Math.max(DEFAULT_SLOTS, Math.min(MAX_SLOTS, n))));
    }

    static String[] readNames(Context ctx) {
        String[] names = new String[MAX_SLOTS];
        for (int i = 0; i < MAX_SLOTS; i++) names[i] = "Akun " + (i + 1);
        String raw = readFile(new File(ctx.getFilesDir(), "slot-names.txt"));
        if (raw != null) {
            String[] lines = raw.split("\n", -1);
            for (int i = 0; i < Math.min(lines.length, MAX_SLOTS); i++) {
                String n = lines[i].trim();
                if (!n.isEmpty()) names[i] = n;
            }
        }
        return names;
    }

    static void writeNames(Context ctx, String[] names) {
        StringBuilder sb = new StringBuilder();
        for (String n : names) sb.append(n.replace('\n', ' ')).append('\n');
        writeFile(new File(ctx.getFilesDir(), "slot-names.txt"), sb.toString());
    }

    static boolean keepAliveEnabled(Context ctx) {
        return new File(ctx.getFilesDir(), "keepalive.on").exists();
    }

    static void setKeepAlive(Context ctx, boolean on) {
        File f = new File(ctx.getFilesDir(), "keepalive.on");
        if (on) writeFile(f, "1");
        else f.delete();
    }

    static void markOpened(Context ctx, int slot) {
        writeFile(new File(ctx.getFilesDir(), "opened-" + slot + ".txt"),
                String.valueOf(System.currentTimeMillis()));
    }

    /** @return waktu terakhir dibuka (epoch ms), atau 0 bila belum pernah. */
    static long lastOpened(Context ctx, int slot) {
        String raw = readFile(new File(ctx.getFilesDir(), "opened-" + slot + ".txt"));
        if (raw == null) return 0;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Hapus seluruh data WebView (cookie, cache, storage) satu slot. */
    static boolean resetSlot(Context ctx, int slot) {
        File dir = new File(ctx.getDataDir(), "app_webview_acc" + slot);
        boolean ok = deleteTree(dir);
        new File(ctx.getFilesDir(), "opened-" + slot + ".txt").delete();
        return ok;
    }

    private static boolean deleteTree(File f) {
        if (f == null || !f.exists()) return true;
        boolean ok = true;
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) ok &= deleteTree(k);
        return f.delete() && ok;
    }

    private static String readFile(File f) {
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[(int) Math.min(f.length(), 65536)];
            int n = in.read(buf);
            if (n <= 0) return null;
            return new String(buf, 0, n, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static void writeFile(File f, String content) {
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }
}
