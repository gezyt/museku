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
    static final int SLOT_COUNT = 10;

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
            default: return Acc10Activity.class;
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
            default: return SlotService10.class;
        }
    }

    static String[] readNames(Context ctx) {
        String[] names = new String[SLOT_COUNT];
        for (int i = 0; i < SLOT_COUNT; i++) names[i] = "Akun " + (i + 1);
        String raw = readFile(new File(ctx.getFilesDir(), "slot-names.txt"));
        if (raw != null) {
            String[] lines = raw.split("\n", -1);
            for (int i = 0; i < Math.min(lines.length, SLOT_COUNT); i++) {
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
