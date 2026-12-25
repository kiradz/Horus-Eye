package com.horus.eye;

import android.app.Activity;
import android.content.DialogInterface;
import android.hardware.biometrics.BiometricPrompt;
import android.os.CancellationSignal;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import java.util.HashSet;
import java.util.Set;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Handler;
import android.widget.ScrollView;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class MainActivity extends Activity {

    private static final int PIN_LENGTH = 6;
    private static final int MAX_TRIES = 5;
    private static final long LOCK_MS = 30000;

    private SharedPreferences prefs;
    private final StringBuilder pin = new StringBuilder();
    private String firstPin = null;
    private boolean unlocked = false;
    private boolean waiting = false;
    private boolean editWhite = false;
    private boolean inWhite = false;
    private Runnable pending = null;
    private TextView title, dots;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // منع لقطات الشاشة وتسجيلها
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        prefs = getSharedPreferences("guard", MODE_PRIVATE);
        // تسجيل سبب الانهيار لعرضه عند الفتح التالي
        final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                prefs.edit().putString("crash", android.util.Log.getStackTraceString(e)).commit();
                old.uncaughtException(t, e);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (prefs.contains("crash")) {
            showCrash();
            return;
        }
        if (GuardVpn.running) showSession();
        else if (!unlocked) gate();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (waiting) return;
        unlocked = false;
        editWhite = false;
        pending = null;
        firstPin = null;
        pin.setLength(0);
    }

    private LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setLayoutDirection("ar".equals(prefs.getString("language", "ar")) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setFilterTouchesWhenObscured(true);
        root.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        return root;
    }

    private void display(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(4, 14, 8));
        scroll.addView(root);
        inWhite = false;
        setContentView(scroll);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private Button button(String label, int color, final Runnable action) {
        Button b = new Button(this);
        b.setText(Lang.tr(MainActivity.this, label));
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setTextColor(Color.WHITE);
        b.setBackground(shape(color, 18));
        b.setStateListAnimator(null);
        b.setFilterTouchesWhenObscured(true);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { action.run(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(14);
        b.setLayoutParams(lp);
        b.setPadding(dp(16), dp(14), dp(16), dp(14));
        return b;
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(Lang.tr(MainActivity.this, value));
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(24, 24, 24, 24);
        return t;
    }

    // الفحص قبل ظهور خانة الرمز
    private void gate() {
        unlocked = false;
        final java.util.List<Scanner.Risk> risks = Scanner.scan(this);
        if (!Scanner.blocked(risks)) {
            showLock();
            return;
        }
        LinearLayout root = page();
        logo(root, 96);
        root.addView(text("⛔ الدخول مرفوض", 24));
        root.addView(text("اضغط على التطبيق لتعطيله أو حذفه", 15));
        list(root, risks);
        root.addView(button("حول وإدارة الحماية", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { showAbout(); }
        }));
        root.addView(button("إعادة الفحص", Color.rgb(37, 99, 235), new Runnable() {
            public void run() { gate(); }
        }));
        root.addView(button("التطبيقات الموثوقة (بالرمز)", Color.rgb(161, 124, 30), new Runnable() {
            public void run() { editWhite = true; showLock(); }
        }));
        display(root);
    }

    private void list(LinearLayout root, java.util.List<Scanner.Risk> risks) {
        for (final Scanner.Risk r : risks) {
            root.addView(button(r.text, r.block ? Color.rgb(153, 27, 27) : Color.rgb(133, 77, 14),
                    new Runnable() {
                public void run() { showRisk(r); }
            }));
        }
    }

    // شرح الخطر مع زر للإعداد المناسب وزر للحذف
    private void showRisk(final Scanner.Risk r) {
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this)
                .setTitle(Lang.tr(MainActivity.this, r.text))
                .setMessage(Scanner.explain(this, r.kind))
                .setNeutralButton(Lang.tr(MainActivity.this, "إغلاق"), null)
                .setPositiveButton(Lang.tr(MainActivity.this, "فتح الإعداد"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { openSetting(r); }
                });
        if (r.pkg != null) b.setNegativeButton(Lang.tr(MainActivity.this, "حذف"), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                if (Fortress.shellReady()) {
                    auth(new Runnable() {
                        public void run() { confirmDelete(r.pkg); }
                    });
                } else startActivity(new Intent(Intent.ACTION_DELETE,
                        Uri.parse("package:" + r.pkg)));
            }
        });
        secure(b.create()).show();
    }

    private android.app.AlertDialog secure(android.app.AlertDialog d) {
        d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        View v = d.getWindow().getDecorView();
        v.setFilterTouchesWhenObscured(true);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        return d;
    }

    private void openSetting(Scanner.Risk r) {
        String action = Scanner.settingsAction(r.kind);
        Intent i = new Intent(action);
        if (action.endsWith("APPLICATION_DETAILS_SETTINGS")) {
            if (r.pkg == null) i = new Intent("android.settings.SETTINGS");
            else i.setData(Uri.parse("package:" + r.pkg));
        }
        try {
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent("android.settings.SETTINGS"));
        }
    }

    private void showLock() {
        pin.setLength(0);
        LinearLayout root = page();
        logo(root, 160);
        title = text(prefs.contains("hash")
                ? "أدخل رمز Horus-Eye" : "أنشئ رمزاً من 6 أرقام", 20);
        dots = text("", 26);
        root.addView(title);
        root.addView(dots);
        root.addView(keypad(), new LinearLayout.LayoutParams(-2, -2));
        if (prefs.contains("hash") && Build.VERSION.SDK_INT >= 28) {
            root.addView(button("👆 فتح بالبصمة", Color.rgb(161, 124, 30), new Runnable() {
                public void run() { fingerprint(); }
            }));
        }
        root.addView(text(CREDIT, 12));
        display(root);
        updateDots();
    }

    private GridLayout keypad() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        List<String> keys = new ArrayList<String>();
        for (int i = 0; i < 10; i++) keys.add(String.valueOf(i));
        Collections.shuffle(keys, new SecureRandom());
        keys.add(9, "⌫");
        keys.add("");
        for (final String key : keys) {
            Button b = button(key, Color.rgb(16, 48, 28), new Runnable() {
                public void run() { press(key); }
            });
            b.setTextSize(24);
            b.setPadding(0, 0, 0, 0);
            b.setBackground(shape(Color.rgb(16, 48, 28), 36));
            if (key.length() == 0) b.setVisibility(View.INVISIBLE);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = dp(72);
            lp.height = dp(72);
            lp.setMargins(dp(10), dp(8), dp(10), dp(8));
            grid.addView(b, lp);
        }
        return grid;
    }

    private void press(String key) {
        long wait = prefs.getLong("lockedUntil", 0) - System.currentTimeMillis();
        if (wait > 0) {
            title.setText(Lang.tr(MainActivity.this, "انتظر") + " " + (wait / 1000 + 1) + " " + Lang.tr(MainActivity.this, "ثانية"));
            return;
        }
        if (key.equals("⌫")) {
            if (pin.length() > 0) pin.deleteCharAt(pin.length() - 1);
        } else if (pin.length() < PIN_LENGTH) {
            pin.append(key);
        }
        updateDots();
        if (pin.length() == PIN_LENGTH) submit();
    }

    private void updateDots() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < PIN_LENGTH; i++) s.append(i < pin.length() ? "● " : "○ ");
        dots.setText(s.toString());
    }

    private void submit() {
        String entered = pin.toString();
        pin.setLength(0);
        try {
            if (!prefs.contains("hash")) {
                create(entered);
            } else {
                check(entered);
            }
        } catch (Exception e) {
            title.setText(Lang.tr(MainActivity.this, "خطأ") + ": " + e.getMessage());
        }
    }

    private void create(String entered) throws Exception {
        if (firstPin == null) {
            firstPin = entered;
            title.setText(Lang.tr(MainActivity.this, "أعد كتابة الرمز"));
            updateDots();
        } else if (firstPin.equals(entered)) {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            prefs.edit()
                    .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                    .putString("hash", Base64.encodeToString(hash(entered, salt), Base64.NO_WRAP))
                    .commit();
            firstPin = null;
            showHome();
        } else {
            firstPin = null;
            title.setText(Lang.tr(MainActivity.this, "غير متطابق، أنشئ الرمز من جديد"));
            updateDots();
        }
    }

    private void check(String entered) throws Exception {
        byte[] salt = Base64.decode(prefs.getString("salt", ""), Base64.NO_WRAP);
        byte[] saved = Base64.decode(prefs.getString("hash", ""), Base64.NO_WRAP);
        if (MessageDigest.isEqual(saved, hash(entered, salt))) {
            prefs.edit().remove("tries").remove("lockedUntil").commit();
            showHome();
            return;
        }
        int tries = prefs.getInt("tries", 0) + 1;
        if (tries >= MAX_TRIES) {
            prefs.edit().putInt("tries", 0)
                    .putLong("lockedUntil", System.currentTimeMillis() + LOCK_MS)
                    .commit();
            title.setText(Lang.tr(MainActivity.this, "محاولات كثيرة، انتظر 30 ثانية"));
        } else {
            prefs.edit().putInt("tries", tries).commit();
            title.setText(Lang.tr(MainActivity.this, "رمز خاطئ"));
        }
        updateDots();
    }

    // لا نحفظ الرمز نفسه، بل بصمته فقط
    private byte[] hash(String value, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(value.toCharArray(), salt, 20000, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).getEncoded();
    }

    private void showHome() {
        unlocked = true;
        if (pending != null) {
            Runnable next = pending;
            pending = null;
            next.run();
            return;
        }
        if (editWhite) {
            editWhite = false;
            showWhite();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            waiting = true;
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
        }
        LinearLayout root = page();
        logo(root, 130);
        root.addView(text("✅ لم يُكتشف خطر مانع", 22));
        list(root, Scanner.scan(this));
        root.addView(button("الدخول إلى بريدي موب بأمان", Color.rgb(5, 150, 105), new Runnable() {
            public void run() { prepare(); }
        }));
        root.addView(button("التطبيقات الموثوقة", Color.rgb(161, 124, 30), new Runnable() {
            public void run() { showWhite(); }
        }));
        final boolean on = prefs.getBoolean("lockbank", false);
        root.addView(button(on ? "إيقاف قفل بريدي موب" : "تفعيل قفل بريدي موب",
                Color.rgb(30, 90, 60), new Runnable() {
            public void run() { toggleBankLock(on); }
        }));
        // إعادة تشغيل المراقبة إن كان النظام قد أوقفها
        if (on) startForegroundService(new Intent(this, BankWatch.class));
        root.addView(button("تعليمات الاستعمال", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { showHelp(); }
        }));
        root.addView(button("حول وإدارة الحماية", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { showAbout(); }
        }));
        if (prefs.getBoolean("alarm", false)) startForegroundService(new Intent(this, BankWatch.class));
        root.addView(button("قفل", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { gate(); }
        }));
        root.addView(text(CREDIT, 12));
        display(root);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        waiting = false;
    }

    private void prepare() {
        if (Scanner.blocked(Scanner.scan(this))) {
            gate();
            return;
        }
        if (getPackageManager().getLaunchIntentForPackage(GuardVpn.BANK) == null) {
            android.widget.Toast.makeText(this, Lang.tr(MainActivity.this, "بريدي موب غير مثبت"), 1).show();
            return;
        }
        Intent ask = VpnService.prepare(this);
        if (ask != null) {
            waiting = true;
            startActivityForResult(ask, 1);
        } else {
            start();
        }
    }

    @Override
    protected void onActivityResult(int code, int result, Intent data) {
        waiting = false;
        if (code == 1 && result == RESULT_OK) start();
    }

    private void start() {
        startForegroundService(new Intent(this, GuardVpn.class));
        new Handler().postDelayed(new Runnable() {
            public void run() {
                if (GuardVpn.running) {
                    showSession();
                    startActivity(getPackageManager().getLaunchIntentForPackage(GuardVpn.BANK));
                } else {
                    android.widget.Toast.makeText(MainActivity.this,
                            Lang.tr(MainActivity.this, "تعذر تشغيل الحماية"), 1).show();
                }
            }
        }, 800);
    }

    private void showSession() {
        LinearLayout root = page();
        logo(root, 160);
        root.addView(text("🟢 الجلسة الآمنة مفعلة", 22));
        root.addView(text("الإنترنت مقطوع عن باقي التطبيقات", 16));
        root.addView(button("العودة إلى بريدي موب", Color.rgb(5, 150, 105), new Runnable() {
            public void run() {
                startActivity(getPackageManager().getLaunchIntentForPackage(GuardVpn.BANK));
            }
        }));
        root.addView(button("إيقاف الخدمة والقفل", Color.rgb(185, 28, 28), new Runnable() {
            public void run() {
                startService(new Intent(MainActivity.this, GuardVpn.class).setAction("STOP"));
                GuardVpn.running = false;
                gate();
            }
        }));
        display(root);
    }

    private void logo(LinearLayout root, int size) {
        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.logo);
        root.addView(image, new LinearLayout.LayoutParams(dp(size), dp(size)));
    }

    // القائمة البيضاء: لا تُفتح إلا بعد إدخال الرمز
    private void showWhite() {
        final PackageManager pm = getPackageManager();
        final Set<String> white = Trust.white(this);
        List<ApplicationInfo> apps = new ArrayList<ApplicationInfo>();
        for (ApplicationInfo a : pm.getInstalledApplications(0)) {
            if ((a.flags & ApplicationInfo.FLAG_SYSTEM) == 0
                    && !a.packageName.equals(getPackageName())) apps.add(a);
        }
        Collections.sort(apps, new ApplicationInfo.DisplayNameComparator(pm));

        LinearLayout root = page();
        logo(root, 80);
        root.addView(text("اختر التطبيقات التي تثق بها", 18));
        for (final ApplicationInfo a : apps) {
            CheckBox box = new CheckBox(this);
            boolean changed = white.contains(a.packageName) && Trust.changed(this, a.packageName);
            if (a.packageName.equals(GuardVpn.BANK)) {
                String saved = prefs.getString("banksig", null);
                changed = saved != null && !saved.equals(Trust.signature(this, a.packageName));
            }
            // تغير التوقيع: تلغى الثقة حتى يعيد المستعمل منحها بنفسه
            if (changed) white.remove(a.packageName);
            box.setText(a.loadLabel(pm) + "\n" + a.packageName
                    + (changed ? "\n⚠️ تغير توقيعه" : ""));
            box.setTextColor(Color.WHITE);
            Drawable icon = a.loadIcon(pm);
            icon.setBounds(0, 0, dp(36), dp(36));
            box.setCompoundDrawablesRelative(null, null, icon, null);
            box.setChecked(white.contains(a.packageName));
            box.setBackground(shape(Color.rgb(16, 40, 24), 14));
            box.setPadding(dp(12), dp(10), dp(12), dp(10));
            box.setFilterTouchesWhenObscured(true);
            box.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton v, boolean on) {
                    if (on) white.add(a.packageName);
                    else white.remove(a.packageName);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            root.addView(box, lp);
        }
        root.addView(button("رجوع دون حفظ", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { leaveWhite(); }
        }));
        root.addView(button("حفظ", Color.rgb(5, 150, 105), new Runnable() {
            public void run() {
                Trust.save(MainActivity.this, white);
                leaveWhite();
            }
        }));
        display(root);
        inWhite = true;
    }

    private void leaveWhite() {
        if (!unlocked || Scanner.blocked(Scanner.scan(this))) gate();
        else showHome();
    }

    @Override
    public void onBackPressed() {
        if (inWhite) leaveWhite();
        else super.onBackPressed();
    }

    private void toggleBankLock(boolean on) {
        Intent service = new Intent(this, BankWatch.class);
        if (on) {
            prefs.edit().putBoolean("lockbank", false).commit();
            startForegroundService(service);
        } else {
            android.app.AppOpsManager ops =
                    (android.app.AppOpsManager) getSystemService(APP_OPS_SERVICE);
            if (ops.checkOpNoThrow("android:get_usage_stats",
                    getApplicationInfo().uid, getPackageName()) != 0) {
                android.widget.Toast.makeText(this, Lang.tr(MainActivity.this, "فعّل: الوصول إلى الاستخدام"), 1).show();
                startActivity(new Intent("android.settings.USAGE_ACCESS_SETTINGS"));
                return;
            }
            if (!android.provider.Settings.canDrawOverlays(this)) {
                android.widget.Toast.makeText(this, Lang.tr(MainActivity.this, "فعّل: الظهور فوق التطبيقات"), 1).show();
                startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION",
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            prefs.edit().putBoolean("lockbank", true).commit();
            startForegroundService(service);
        }
        showHome();
    }

    private static final String CREDIT = "Created by Khalid\nusing just vibe coding";

    private void showHelp() {
        LinearLayout root = page();
        logo(root, 100);
        root.addView(text("طريقة الاستعمال", 22));
        root.addView(text(Lang.tr(MainActivity.this, "1. أنشئ رمزاً من 6 أرقام، ويمكنك الفتح بالبصمة.\n\n2. إن رُفض الدخول فراجع التطبيقات المعروضة: احذف المشبوه، وأضف ما تثق به إلى القائمة.\n\n3. لوحة المفاتيح يجب أن تكون Gboard.\n\n4. اضغط (الدخول إلى بريدي موب بأمان) ووافق على VPN.\n\n5. عند الانتهاء أغلق بريدي موب ثم أوقف الخدمة.\n\n6. قفل بريدي موب يعيدك إلى Horus-Eye إن فتحته دون حماية.\n\nتنبيه: هذا التطبيق طبقة حماية وليس ضماناً."), 16));
        root.addView(button("رجوع", Color.rgb(5, 150, 105), new Runnable() {
            public void run() { showHome(); }
        }));
        root.addView(text(CREDIT, 12));
        display(root);
        inWhite = true;
    }

    // يطلب البصمة أو الرمز قبل أي إجراء حساس
    private void auth(Runnable action) {
        pending = action;
        showLock();
    }

    private void toast(String s) {
        android.widget.Toast.makeText(this, Lang.tr(MainActivity.this, s), 1).show();
    }

    private void confirmDelete(final String pkg) {
        gate();
        new android.app.AlertDialog.Builder(this).setMessage(Lang.tr(MainActivity.this, "حذف ") + pkg + Lang.tr(MainActivity.this, " وكل بياناته؟"))
                .setPositiveButton(Lang.tr(MainActivity.this, "حذف"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        if (pkg.matches("[A-Za-z0-9_.]+") && !pkg.equals(getPackageName()))
                            toast(Fortress.run("pm", "uninstall", pkg));
                        gate();
                    }
                }).setNegativeButton(Lang.tr(MainActivity.this, "إلغاء"), null).show();
    }

    private void action(LinearLayout root, String label, int color, final Runnable run) {
        root.addView(button(label, color, new Runnable() {
            public void run() {
                auth(new Runnable() {
                    public void run() { run.run(); }
                });
            }
        }));
    }

    private void showAbout() {
        final boolean admin = Fortress.isAdminActive(this);
        final boolean alarm = prefs.getBoolean("alarm", false);
        LinearLayout root = page();
        logo(root, 100);
        root.addView(text("Horus-Eye 3.2", 22));
        root.addView(text(Lang.tr(MainActivity.this, "حماية إضافية لبريدي موب ضد برمجيات التجسس. تطبيق غير رسمي، ولا يضمن حماية كاملة.")
                + "\n\n" + Lang.tr(MainActivity.this, "Shizuku: ") + (Fortress.shellReady() ? "✅" : "❌")
                + "\n" + Lang.tr(MainActivity.this, "مشرف الجهاز: ") + (admin ? "✅" : "❌"), 15));

        root.addView(button("اللغة / Language / Langue", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { chooseLanguage(); }
        }));
        int green = Color.rgb(5, 120, 85), red = Color.rgb(153, 27, 27);
        action(root, admin ? "إدارة مشرف الجهاز (مفعّل)" : "تفعيل مشرف الجهاز (Device Admin)", green, new Runnable() {
            public void run() {
                if (Fortress.isAdminActive(MainActivity.this)) {
                    startActivity(new Intent("android.settings.DEVICE_ADMIN_SETTINGS"));
                } else {
                    Intent intent = new Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                    intent.putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                            Fortress.admin(MainActivity.this));
                    intent.putExtra(android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                            Lang.tr(MainActivity.this, "تفعيل مشرف الجهاز لحماية إعدادات Horus-Eye."));
                    startActivity(intent);
                }
            }
        });
        action(root, alarm ? "إيقاف إنذار ADB" : "تفعيل إنذار ADB", green, new Runnable() {
            public void run() {
                prefs.edit().putBoolean("alarm", !alarm).commit();
                startForegroundService(new Intent(MainActivity.this, BankWatch.class));
                showAbout();
            }
        });
        if (Fortress.shellReady()) action(root, "قطع ADB الآن", red, new Runnable() {
            public void run() {
                Fortress.run("sh", "-c",
                        "settings put global adb_wifi_enabled 0; settings put global adb_enabled 0");
                showAbout();
            }
        });
        action(root, "إزالة الحارس", red, new Runnable() {
            public void run() {
                // Device Admin is deactivated through Android's system UI, not by pretending
                // this app is Device Owner. The user remains in control of removal.
                prefs.edit().putBoolean("alarm", false).putBoolean("lockbank", false).commit();
                stopService(new Intent(MainActivity.this, BankWatch.class));
                if (Fortress.isAdminActive(MainActivity.this)) {
                    Intent disable = new Intent("android.settings.DEVICE_ADMIN_SETTINGS");
                    disable.putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                            Fortress.admin(MainActivity.this));
                    startActivity(disable);
                } else {
                    startActivity(new Intent(Intent.ACTION_DELETE,
                            Uri.parse("package:" + getPackageName())));
                }
            }
        });
        root.addView(button("رجوع", Color.rgb(51, 65, 85), new Runnable() {
            public void run() { leaveWhite(); }
        }));
        root.addView(text(CREDIT, 12));
        display(root);
        inWhite = true;
    }

    private void chooseLanguage() {
        final String[] codes = new String[]{"ar", "fr", "en"};
        final String[] labels = new String[]{"العربية", "Français", "English"};
        int selected = 0;
        String current = prefs.getString("language", "ar");
        for (int i = 0; i < codes.length; i++) if (codes[i].equals(current)) selected = i;
        new android.app.AlertDialog.Builder(this)
                .setTitle("Language / Langue / اللغة")
                .setSingleChoiceItems(labels, selected, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        prefs.edit().putString("language", codes[which]).apply();
                        dialog.dismiss();
                        showAbout();
                    }
                }).setNegativeButton(Lang.tr(MainActivity.this, "إغلاق"), null).show();
    }

    // الخطأ كاملا مع التشخيص (أنواع الحسابات فقط، دون عناوينها)
    private void showError(String out) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("Account \\{name=[^}]*type=([^}]+)\\}")
                .matcher(Fortress.run("dumpsys", "account"));
        Set<String> types = new HashSet<String>();
        while (m.find()) types.add(m.group(1));
        final String report = out + "\n\nAccounts: " + types
                + "\n\n" + Fortress.run("pm", "list", "users");
        new android.app.AlertDialog.Builder(this).setTitle("فشل التفعيل").setMessage(report)
                .setPositiveButton("نسخ", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                                .setPrimaryClip(android.content.ClipData.newPlainText("error", report));
                    }
                }).setNegativeButton("إغلاق", null).show();
    }

    private void showCrash() {
        final String error = prefs.getString("crash", "");
        LinearLayout root = page();
        root.addView(text("سبب الانهيار", 20));
        root.addView(button("نسخ الخطأ", Color.rgb(161, 124, 30), new Runnable() {
            public void run() {
                ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                        .setPrimaryClip(android.content.ClipData.newPlainText("error", error));
            }
        }));
        root.addView(button("متابعة", Color.rgb(5, 150, 105), new Runnable() {
            public void run() {
                prefs.edit().remove("crash").commit();
                gate();
            }
        }));
        root.addView(text(error, 12));
        display(root);
    }

    private void fingerprint() {
        new BiometricPrompt.Builder(this)
                .setTitle("Horus-Eye")
                .setSubtitle("ضع إصبعك لفتح التطبيق")
                .setNegativeButton("استعمال الرمز", getMainExecutor(),
                        new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) { }
                })
                .build()
                .authenticate(new CancellationSignal(), getMainExecutor(),
                        new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) {
                        showHome();
                    }

                    @Override
                    public void onAuthenticationError(int code, CharSequence message) {
                        title.setText(message);
                    }
                });
    }
}
