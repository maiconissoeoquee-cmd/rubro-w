package com.rubrow.panel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int BG = Color.rgb(8, 5, 7);
    private static final int CARD = Color.rgb(23, 13, 17);
    private static final int CARD_2 = Color.rgb(32, 15, 20);
    private static final int RED = Color.rgb(240, 18, 42);
    private static final int RED_DARK = Color.rgb(112, 0, 18);
    private static final int WHITE = Color.rgb(248, 241, 242);
    private static final int MUTED = Color.rgb(165, 145, 151);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private FrameLayout stage;
    private View splash;
    private boolean intro;
    private boolean glow;
    private boolean haptics;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("rubro_visual", MODE_PRIVATE);
        intro = prefs.getBoolean("intro", true);
        glow = prefs.getBoolean("glow", true);
        haptics = prefs.getBoolean("haptics", false);

        stage = new FrameLayout(this);
        stage.addView(new Backdrop(), new FrameLayout.LayoutParams(-1, -1));
        setContentView(stage);
        playIntro();
    }

    private void playIntro() {
        if (!intro) { showPanel(); return; }
        if (splash != null) stage.removeView(splash);
        final LinearLayout plate = new LinearLayout(this);
        splash = plate;
        plate.setOrientation(LinearLayout.VERTICAL);
        plate.setGravity(Gravity.CENTER);
        plate.setPadding(dp(24), dp(26), dp(24), dp(24));
        plate.setBackground(surface(CARD, RED, 2, 22));
        plate.setElevation(dp(20));
        addText(plate, "IDENTIDADE ORIGINAL", 10, RED, true, 0, 0);
        TextView crown = addText(plate, "♛", 52, RED, true, 8, 0);
        crown.setShadowLayer(dp(18), 0, 0, RED_DARK);

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER);
        TextView name = text("RUBRO", 43, RED, true);
        name.setLetterSpacing(-0.04f);
        name.setShadowLayer(dp(12), 0, dp(3), RED_DARK);
        TextView w = text(" W", 40, WHITE, true);
        brand.addView(name);
        brand.addView(w);
        plate.addView(brand);

        TextView subtitle = addText(plate, "NÚCLEO VISUAL", 12, WHITE, true, 3, 0);
        subtitle.setLetterSpacing(0.25f);
        View line = new View(this);
        GradientDrawable divider = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.TRANSPARENT, RED, Color.TRANSPARENT});
        line.setBackground(divider);
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, dp(2));
        lineLp.setMargins(0, dp(20), 0, dp(15));
        plate.addView(line, lineLp);
        TextView status = addText(plate, "PREPARANDO PAINEL", 10, MUTED, true, 0, 0);
        status.setLetterSpacing(0.16f);
        addText(plate, "CRIADO POR RUBRO W", 10, RED, true, 8, 0);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        lp.setMargins(dp(20), dp(24), dp(20), dp(24));
        plate.setAlpha(0f);
        plate.setScaleX(0.86f);
        plate.setScaleY(0.86f);
        plate.setTranslationY(-dp(180));
        stage.addView(plate, lp);
        plate.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f)
                .setDuration(720).setInterpolator(new OvershootInterpolator(0.75f))
                .withEndAction(() -> handler.postDelayed(() -> {
                    if (isFinishing() || splash != plate) return;
                    plate.animate().alpha(0f).translationY(-dp(85)).scaleX(0.96f).scaleY(0.96f)
                            .setDuration(360).setInterpolator(new DecelerateInterpolator())
                            .withEndAction(() -> {
                                stage.removeView(plate);
                                splash = null;
                                showPanel();
                            }).start();
                }, 650)).start();
    }

    private void showPanel() {
        if (splash != null) {
            stage.removeView(splash);
            splash = null;
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(19), dp(22), dp(19), dp(18));
        scroll.addView(page);
        FrameLayout.LayoutParams pageLp = new FrameLayout.LayoutParams(-1, -1);
        stage.addView(scroll, pageLp);
        scroll.setAlpha(0f);
        scroll.setTranslationY(dp(36));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView crown = text("♛", 34, RED, true);
        crown.setShadowLayer(dp(10), 0, 0, RED_DARK);
        header.addView(crown, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("RUBRO W", 23, WHITE, true);
        TextView subtitle = text("PAINEL VISUAL", 9, RED, true);
        subtitle.setLetterSpacing(0.2f);
        titleBox.addView(title);
        titleBox.addView(subtitle);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1f);
        titleLp.leftMargin = dp(7);
        header.addView(titleBox, titleLp);
        TextView online = text("● PRONTO", 9, RED, true);
        online.setPadding(dp(10), dp(8), dp(10), dp(8));
        online.setBackground(surface(CARD_2, RED_DARK, 1, 24));
        header.addView(online);
        page.addView(header);

        TextView tagline = text("Sua identidade. Sua interface.", 13, MUTED, false);
        LinearLayout.LayoutParams tagLp = wrap();
        tagLp.topMargin = dp(8);
        tagLp.bottomMargin = dp(18);
        page.addView(tagline, tagLp);

        LinearLayout hero = card();
        addText(hero, "01  /  VISÃO GERAL", 9, RED, true, 0, 0).setLetterSpacing(0.18f);
        addText(hero, "PAINEL PRINCIPAL", 20, WHITE, true, 10, 0);
        TextView info = addText(hero,
                "Central visual independente, sem tela de login e sem conexão com jogos ou serviços externos.",
                12, MUTED, false, 7, 0);
        info.setLineSpacing(dp(3), 1f);
        page.addView(hero, gapTop(0, 0));

        LinearLayout settings = card();
        LinearLayout.LayoutParams settingsLp = wrap();
        settingsLp.topMargin = dp(14);
        page.addView(settings, settingsLp);
        addText(settings, "02  /  PERSONALIZAÇÃO", 9, RED, true, 0, 8).setLetterSpacing(0.17f);
        addSwitch(settings, "Animação de abertura", "Mostrar a placa RUBRO ao iniciar.",
                "intro", intro);
        addSwitch(settings, "Brilho vermelho", "Intensificar o brilho decorativo do fundo.",
                "glow", glow);
        addSwitch(settings, "Vibração tátil", "Vibrar ao tocar nos controles locais.",
                "haptics", haptics);

        LinearLayout actions = card();
        LinearLayout.LayoutParams actionsLp = wrap();
        actionsLp.topMargin = dp(14);
        page.addView(actions, actionsLp);
        addText(actions, "03  /  AÇÕES", 9, RED, true, 0, 10).setLetterSpacing(0.17f);
        TextView replay = button("REPETIR ABERTURA");
        actions.addView(replay, gapTop(0, 10));
        replay.setOnClickListener(v -> { tap(v); playIntro(); });
        TextView about = button("SOBRE O RUBRO W");
        actions.addView(about, gapTop(0, 9));
        about.setOnClickListener(v -> {
            tap(v);
            new AlertDialog.Builder(this)
                    .setTitle("RUBRO W")
                    .setMessage("Interface independente criada por RUBRO W.\n\nEste app é apenas um painel visual local: não acessa jogos, contas ou serviços externos.")
                    .setPositiveButton("FECHAR", (d, which) -> { })
                    .show();
        });

        TextView credit = text("DESENVOLVIDO POR RUBRO W", 10, RED, true);
        credit.setGravity(Gravity.CENTER);
        credit.setLetterSpacing(0.17f);
        LinearLayout.LayoutParams creditLp = wrap();
        creditLp.topMargin = dp(22);
        creditLp.bottomMargin = dp(9);
        page.addView(credit, creditLp);
        TextView note = text("EDIÇÃO VISUAL ORIGINAL  •  OFFLINE", 9, MUTED, false);
        note.setGravity(Gravity.CENTER);
        page.addView(note);

        scroll.animate().alpha(1f).translationY(0).setDuration(480)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    private void addSwitch(LinearLayout parent, String title, String desc,
                           String key, boolean initial) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 13, WHITE, true));
        TextView detail = text(desc, 10, MUTED, false);
        LinearLayout.LayoutParams detailLp = wrap();
        detailLp.topMargin = dp(3);
        labels.addView(detail, detailLp);
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, -2, 1f);
        row.addView(labels, labelsLp);
        Switch toggle = new Switch(this);
        toggle.setShowText(false);
        toggle.setButtonTintList(ColorStateList.valueOf(RED));
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{RED, MUTED}));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{RED_DARK, Color.rgb(65, 52, 55)}));
        toggle.setChecked(initial);
        row.addView(toggle);
        toggle.setOnCheckedChangeListener((CompoundButton buttonView, boolean checked) -> {
            prefs.edit().putBoolean(key, checked).apply();
            if ("intro".equals(key)) intro = checked;
            if ("glow".equals(key)) {
                glow = checked;
                stage.invalidate();
            }
            if ("haptics".equals(key)) haptics = checked;
            tap(buttonView);
        });
        parent.addView(row);
        View separator = new View(this);
        separator.setBackgroundColor(Color.rgb(60, 27, 34));
        parent.addView(separator, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackground(surface(CARD, Color.rgb(67, 27, 36), 1, 17));
        box.setElevation(dp(5));
        return box;
    }

    private TextView button(String label) {
        TextView v = text(label, 11, WHITE, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(14), dp(15), dp(14), dp(15));
        v.setBackground(surface(CARD_2, RED_DARK, 1, 12));
        return v;
    }

    private TextView addText(LinearLayout parent, String value, int size, int color,
                             boolean bold, int top, int bottom) {
        TextView v = text(value, size, color, bold);
        LinearLayout.LayoutParams lp = wrap();
        lp.topMargin = dp(top);
        lp.bottomMargin = dp(bottom);
        parent.addView(v, lp);
        return v;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        v.setIncludeFontPadding(true);
        return v;
    }

    private GradientDrawable surface(int color, int stroke, int width, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(width), stroke);
        return d;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private LinearLayout.LayoutParams gapTop(int left, int top) {
        LinearLayout.LayoutParams lp = wrap();
        lp.leftMargin = dp(left);
        lp.topMargin = dp(top);
        return lp;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void tap(View view) {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private final class Backdrop extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Backdrop() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(BG);
            if (glow) {
                paint.setShader(new RadialGradient(getWidth() * 0.78f, getHeight() * 0.22f,
                        getWidth() * 0.92f,
                        new int[]{Color.argb(105, 170, 0, 25), Color.TRANSPARENT},
                        null, Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
                paint.setShader(null);
            }
            paint.setColor(Color.argb(26, 255, 25, 48));
            paint.setStrokeWidth(dp(1));
            for (int i = -getHeight(); i < getWidth(); i += dp(38)) {
                canvas.drawLine(i, 0, i + getHeight(), getHeight(), paint);
            }
            paint.setColor(Color.argb(18, 255, 55, 70));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            canvas.drawRoundRect(dp(9), dp(9), getWidth() - dp(9),
                    getHeight() - dp(9), dp(22), dp(22), paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
