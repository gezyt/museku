package id.pakgun.slotmuse;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Layar utama Museku: daftar slot akun. Tiap slot membuka muse.ai
 * di proses WebView tersendiri sehingga login/cookie tidak tercampur.
 * UI dibangun dari kode (tanpa library tambahan) agar APK tetap kecil.
 */
public class MainActivity extends Activity {

    private static final int BG = Color.rgb(232, 243, 251);
    private static final int CARD = Color.WHITE;
    private static final int INK = Color.rgb(23, 43, 66);
    private static final int MUTED = Color.rgb(90, 112, 135);
    private static final int ACCENT = Color.rgb(21, 101, 192);
    private static final int ACCENT_SOFT = Color.rgb(210, 232, 248);

    private LinearLayout listBox;
    private String[] names;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        names = SlotStore.readNames(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(root);

        TextView title = text("Museku", 30, INK, true);
        root.addView(title);
        TextView sub = text("Slot Muse dalam satu aplikasi. Tiap slot login sendiri, "
                + "cookie dan datanya terpisah total dari slot lain. "
                + "Kurang? Tambah slot di bawah daftar.", 14, MUTED, false);
        sub.setPadding(0, dp(4), 0, dp(18));
        root.addView(sub);

        root.addView(keepAliveRow());

        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        TextView note = text("Ketuk lama kartu slot untuk mengganti nama atau mereset "
                + "(menghapus login) slot itu.\n\n"
                + "Aplikasi pribadi, bukan aplikasi resmi Meta. Data login tersimpan "
                + "hanya di HP ini, per slot.", 12, MUTED, false);
        note.setPadding(dp(2), dp(14), dp(2), 0);
        root.addView(note);

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        names = SlotStore.readNames(this);
        rebuildList();
    }

    private View keepAliveRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(CARD, 16));
        row.setElevation(dp(2));
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16);
        row.setLayoutParams(lp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text("Jaga slot tetap hidup", 16, INK, true));
        texts.addView(text("Slot yang dibuka tetap berjalan di latar belakang "
                + "(muncul notifikasi). Berlaku saat slot dibuka.", 12, MUTED, false));
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setChecked(SlotStore.keepAliveEnabled(this));
        sw.setOnCheckedChangeListener((v, on) -> {
            SlotStore.setKeepAlive(this, on);
            if (on) requestNotificationPermission();
            Toast.makeText(this, on
                    ? "Keep-alive aktif untuk slot yang dibuka berikutnya"
                    : "Keep-alive mati; slot yang sedang berjalan berhenti saat ditutup",
                    Toast.LENGTH_SHORT).show();
        });
        row.addView(sw);
        return row;
    }

    private void rebuildList() {
        listBox.removeAllViews();
        int count = SlotStore.visibleCount(this);
        for (int slot = 1; slot <= count; slot++) {
            listBox.addView(slotCard(slot));
        }
        if (count < SlotStore.MAX_SLOTS) {
            Button add = new Button(this);
            add.setText("+ Tambah Slot");
            add.setTextColor(ACCENT);
            add.setAllCaps(false);
            add.setTextSize(16);
            add.setBackground(rounded(ACCENT_SOFT, 16));
            add.setPadding(dp(16), dp(14), dp(16), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            add.setLayoutParams(lp);
            add.setOnClickListener(v -> {
                SlotStore.setVisibleCount(this, count + 1);
                Toast.makeText(this, "Slot " + (count + 1) + " ditambahkan",
                        Toast.LENGTH_SHORT).show();
                rebuildList();
            });
            listBox.addView(add);
        }
    }

    private View slotCard(final int slot) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(rounded(CARD, 16));
        card.setElevation(dp(2));
        card.setPadding(dp(14), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        TextView badge = text(String.valueOf(slot), 17, ACCENT, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(rounded(ACCENT_SOFT, 24));
        card.addView(badge, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(12), 0, dp(8), 0);
        texts.addView(text(names[slot - 1], 17, INK, true));
        long last = SlotStore.lastOpened(this, slot);
        String status = last == 0 ? "Belum pernah dibuka" : waktuRelatif(last);
        texts.addView(text(status, 12, MUTED, false));
        card.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button open = new Button(this);
        open.setText("Buka");
        open.setTextColor(Color.WHITE);
        open.setAllCaps(false);
        open.setBackground(rounded(ACCENT, 12));
        open.setPadding(dp(18), dp(8), dp(18), dp(8));
        open.setOnClickListener(v -> openSlot(slot));
        card.addView(open);

        card.setOnClickListener(v -> openSlot(slot));
        card.setOnLongClickListener(v -> {
            slotMenu(slot);
            return true;
        });
        return card;
    }

    private void openSlot(int slot) {
        Intent i = new Intent(this, SlotStore.accountClass(slot));
        i.putExtra("slotName", names[slot - 1]);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    private void slotMenu(final int slot) {
        boolean bisaHapus = slot == SlotStore.visibleCount(this)
                && slot > SlotStore.DEFAULT_SLOTS;
        CharSequence[] items = bisaHapus
                ? new CharSequence[]{"Ganti nama slot", "Reset slot (hapus login)",
                        "Hapus slot ini dari daftar"}
                : new CharSequence[]{"Ganti nama slot", "Reset slot (hapus login)"};
        new AlertDialog.Builder(this)
                .setTitle(names[slot - 1])
                .setItems(items, (d, which) -> {
                    if (which == 0) renameDialog(slot);
                    else if (which == 1) resetDialog(slot);
                    else removeSlotDialog(slot);
                })
                .show();
    }

    private void removeSlotDialog(final int slot) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus " + names[slot - 1] + " dari daftar?")
                .setMessage("Kartu slot ini hilang dari daftar dan loginnya ikut dihapus. "
                        + "Slot lain tidak terpengaruh. Slot bisa ditambah lagi nanti, "
                        + "tapi harus login ulang.")
                .setPositiveButton("Hapus", (d, w) -> {
                    SlotStore.resetSlot(this, slot);
                    SlotStore.setVisibleCount(this, slot - 1);
                    rebuildList();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void renameDialog(final int slot) {
        EditText input = new EditText(this);
        input.setText(names[slot - 1]);
        input.setSelectAllOnFocus(true);
        input.setHint("Nama slot, mis. Akun Sekolah");
        new AlertDialog.Builder(this)
                .setTitle("Nama slot " + slot)
                .setView(input)
                .setPositiveButton("Simpan", (d, w) -> {
                    String n = input.getText().toString().trim();
                    if (!n.isEmpty()) {
                        names[slot - 1] = n;
                        SlotStore.writeNames(this, names);
                        rebuildList();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void resetDialog(final int slot) {
        new AlertDialog.Builder(this)
                .setTitle("Reset " + names[slot - 1] + "?")
                .setMessage("Login, cookie, dan cache slot ini dihapus. "
                        + "Pastikan slotnya sedang tidak terbuka. Slot lain tidak terpengaruh.")
                .setPositiveButton("Reset", (d, w) -> {
                    boolean ok = SlotStore.resetSlot(this, slot);
                    Toast.makeText(this, ok ? "Slot direset" : "Sebagian data belum terhapus; "
                            + "tutup slotnya lalu coba lagi", Toast.LENGTH_LONG).show();
                    rebuildList();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }

    /** "Terakhir dibuka ..." dalam bahasa Indonesia, apa pun bahasa HP-nya. */
    private String waktuRelatif(long waktu) {
        long detik = Math.max(0, (System.currentTimeMillis() - waktu) / 1000);
        if (detik < 60) return "Baru saja dibuka";
        long menit = detik / 60;
        if (menit < 60) return "Terakhir dibuka " + menit + " menit lalu";
        long jam = menit / 60;
        if (jam < 24) return "Terakhir dibuka " + jam + " jam lalu";
        long hari = jam / 24;
        if (hari == 1) return "Terakhir dibuka kemarin";
        if (hari < 7) return "Terakhir dibuka " + hari + " hari lalu";
        if (hari < 30) return "Terakhir dibuka " + (hari / 7) + " minggu lalu";
        if (hari < 365) return "Terakhir dibuka " + (hari / 30) + " bulan lalu";
        return "Terakhir dibuka " + (hari / 365) + " tahun lalu";
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
