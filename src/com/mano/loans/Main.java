package com.mano.loans;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#150C06"), CARD = Color.parseColor("#2B1A0E"), ACC = Color.parseColor("#FB923C"),
            TXT = Color.parseColor("#FFF3E8"), SUB = Color.parseColor("#BFA38C"), GRN = Color.parseColor("#4ADE80"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#4A2610");
    SharedPreferences sp; JSONArray es; LinearLayout body; String person = null;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(double v) { if (Math.abs(v - Math.rint(v)) < 0.005) return String.format(Locale.US, "%,.0f", v); return String.format(Locale.US, "%,.2f", v); }
    void save() { sp.edit().putString("e", es.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { es = new JSONArray(sp.getString("e", "[]")); } catch (Exception e) { es = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🤝 سلفة", 30, ACC, true));
        c.addView(tv("مين عليه لك فلوس ومين ليه عندك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override public void onBackPressed() { if (person != null) { person = null; render(); } else super.onBackPressed(); }

    LinkedHashMap<String, Double> balances() {
        LinkedHashMap<String, Double> m = new LinkedHashMap<>();
        for (int i = 0; i < es.length(); i++) { JSONObject o = es.optJSONObject(i); String n = o.optString("n"); Double v = m.get(n); m.put(n, (v == null ? 0 : v) + o.optDouble("a")); }
        return m;
    }

    void render() {
        body.removeAllViews();
        if (person != null) { detail(); return; }
        LinkedHashMap<String, Double> m = balances(); double owedToMe = 0, iOwe = 0;
        for (double v : m.values()) { if (v > 0.004) owedToMe += v; else if (v < -0.004) iOwe -= v; }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("ليك عند الناس: " + money(owedToMe) + " ج.م", 18, GRN, true));
        s.addView(tv("عليك للناس: " + money(iOwe) + " ج.م", 18, RD, true), lp(4));
        s.addView(tv("الصافي: " + (owedToMe - iOwe >= 0 ? "+" : "") + money(owedToMe - iOwe) + " ج.م", 14, TXT, true), lp(6));
        body.addView(s);
        TextView add = tv("＋ سلفة / دين جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addEntry(null)); body.addView(add, lp(12));
        if (m.isEmpty()) body.addView(tv("سجّل أي فلوس سلّفتها لحد أو استلفتها: اسمه والمبلغ. وبعدين سجّل السداد لما يحصل.", 14, SUB, false), lp(14));
        List<String> names = new ArrayList<>(m.keySet()); Collections.sort(names, (a, b) -> Double.compare(Math.abs(m.get(b)), Math.abs(m.get(a))));
        for (final String n : names) { double v = m.get(n);
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(14), dp(14), dp(14)); c.setBackground(bg(CARD, 14));
            TextView l = tv("👤 " + n, 17, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); c.addView(l);
            c.addView(tv(Math.abs(v) < 0.005 ? "متصافي ✅" : v > 0 ? "ليك " + money(v) : "عليك " + money(-v), 15, Math.abs(v) < 0.005 ? SUB : v > 0 ? GRN : RD, true));
            c.setOnClickListener(x -> { person = n; render(); }); body.addView(c, lp(8)); }
        body.addView(tv("دوس على الاسم لتشوف تفاصيله وتسجل سداد. الأرقام بالجنيه فقط.", 12, SUB, false), lp(14));
    }

    void detail() {
        final String n = person; double bal = balances().containsKey(n) ? balances().get(n) : 0;
        TextView back = tv("→ رجوع", 14, ACC, true); back.setPadding(0, 0, 0, dp(8)); back.setOnClickListener(v -> { person = null; render(); }); body.addView(back);
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("👤 " + n, 22, TXT, true));
        s.addView(tv(Math.abs(bal) < 0.005 ? "متصافي ✅" : bal > 0 ? "ليك عنده " + money(bal) + " ج.م" : "عليك له " + money(-bal) + " ج.م", 18, Math.abs(bal) < 0.005 ? SUB : bal > 0 ? GRN : RD, true), lp(4));
        body.addView(s);
        TextView add = tv("＋ حركة جديدة", 15, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(13), dp(14), dp(13)); add.setBackground(bg(ACC, 14)); add.setOnClickListener(v -> addEntry(n)); body.addView(add, lp(12));
        SimpleDateFormat f = new SimpleDateFormat("d/M/yyyy", Locale.US);
        for (int i = es.length() - 1; i >= 0; i--) { final int k = i; JSONObject o = es.optJSONObject(i); if (!o.optString("n").equals(n)) continue; double a = o.optDouble("a");
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(11), dp(14), dp(11)); c.setBackground(bg(CARD, 12));
            c.addView(tv((a > 0 ? "سلّفته " : a < 0 ? "استلفت منه " : "") + money(Math.abs(a)) + " ج.م", 15, a > 0 ? GRN : RD, true));
            String note = o.optString("m"); c.addView(tv(f.format(new Date(o.optLong("t")))  + (note.isEmpty() ? "" : "   •   " + note), 12, SUB, false), lp(2));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الحركة؟").setPositiveButton("حذف", (y, w) -> { es.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(7)); }
        body.addView(tv("لتسجيل سداد: أضف حركة بنوع مقابل (لو سدد لك، اختر \"استلمت\")، ضغطة طويلة تحذف حركة.", 12, SUB, false), lp(12));
    }

    void addEntry(final String fixed) {
        final EditText n = new EditText(this); n.setHint("اسم الشخص"); n.setSingleLine(true); if (fixed != null) { n.setText(fixed); n.setEnabled(false); }
        final EditText a = new EditText(this); a.setHint("المبلغ (جنيه)"); a.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); a.setSingleLine(true);
        final EditText m = new EditText(this); m.setHint("ملاحظة (اختياري)"); m.setSingleLine(true);
        final String[] ops = {"سلّفته (ليك عنده)", "استلفت منه (عليك له)", "استلمت منه (سدد لك)", "سددت له (سددت دين)"}; final int[] sign = {1, -1, -1, 1};
        final Spinner sp2 = new Spinner(this); sp2.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ops));
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(sp2); f.addView(a); f.addView(m);
        new AlertDialog.Builder(this).setTitle("حركة جديدة").setView(f).setPositiveButton("حفظ", (x, w) -> {
            double v; try { v = Double.parseDouble(a.getText().toString().trim()); } catch (Exception e) { v = -1; }
            String nm = n.getText().toString().trim(); if (nm.isEmpty() || v <= 0) { Toast.makeText(this, "اكتب الاسم والمبلغ", Toast.LENGTH_SHORT).show(); return; }
            int p = sp2.getSelectedItemPosition(); double sv = (p == 0 || p == 3) ? v : -v;
            try { JSONObject o = new JSONObject(); o.put("n", nm); o.put("a", sv); o.put("m", m.getText().toString().trim()); o.put("t", System.currentTimeMillis()); es.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
