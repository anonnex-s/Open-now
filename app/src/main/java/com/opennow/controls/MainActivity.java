package com.opennow.controls;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<Control> controls = new ArrayList<>();
    private ControlCanvas controlCanvas;
    private TextView fpsBadge;
    private TextView sizeLabel;
    private int selectedIndex = 0;
    private float opacity = 0.78f;
    private boolean showFps = true;

    private static final int BACKGROUND = Color.rgb(12, 17, 29);
    private static final int PANEL = Color.rgb(23, 31, 48);
    private static final int ACCENT = Color.rgb(99, 224, 185);
    private static final int MUTED = Color.rgb(153, 167, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(0);

        controls.add(new Control("W", "W", 0.18f, 0.57f));
        controls.add(new Control("A", "A", 0.10f, 0.68f));
        controls.add(new Control("S", "S", 0.18f, 0.68f));
        controls.add(new Control("D", "D", 0.26f, 0.68f));
        controls.add(new Control("A", "J", 0.81f, 0.64f));
        controls.add(new Control("B", "K", 0.91f, 0.54f));
        controls.add(new Control("↗", "SPACE", 0.91f, 0.74f));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(10));
        root.setBackgroundColor(BACKGROUND);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("OPEN NOW", 18, Color.WHITE, true);
        TextView subtitle = text("TOUCH CONTROL STUDIO", 10, MUTED, true);
        titleBlock.addView(title);
        titleBlock.addView(subtitle);
        header.addView(titleBlock, new LinearLayout.LayoutParams(0, -2, 1));

        fpsBadge = text("FPS DEMO  60", 12, ACCENT, true);
        fpsBadge.setPadding(dp(10), dp(8), dp(10), dp(8));
        fpsBadge.setBackground(roundDrawable(PANEL, 18));
        fpsBadge.setOnClickListener(v -> {
            showFps = !showFps;
            fpsBadge.setText(showFps ? "FPS DEMO  60" : "FPS OFF");
            fpsBadge.setTextColor(showFps ? ACCENT : MUTED);
            controlCanvas.invalidate();
        });
        header.addView(fpsBadge);
        root.addView(header);

        TextView hint = text("اسحب الأزرار لمكانها • اضغط زرًا لتحديده", 12, MUTED, false);
        hint.setGravity(Gravity.RIGHT);
        hint.setPadding(0, dp(9), 0, dp(8));
        root.addView(hint);

        controlCanvas = new ControlCanvas();
        LinearLayout.LayoutParams canvasParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(controlCanvas, canvasParams);

        TextView editorTitle = text("محرر التحكم", 14, Color.WHITE, true);
        editorTitle.setPadding(dp(2), dp(12), 0, dp(8));
        root.addView(editorTitle);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button add = button("+ زر");
        add.setOnClickListener(v -> addControl());
        actions.addView(add, weightParams());

        Button edit = button("تعديل");
        edit.setOnClickListener(v -> editSelected());
        actions.addView(edit, weightParams());

        Button smaller = button("−");
        smaller.setOnClickListener(v -> resizeSelected(-0.1f));
        actions.addView(smaller, weightParams());

        Button larger = button("+");
        larger.setOnClickListener(v -> resizeSelected(0.1f));
        actions.addView(larger, weightParams());
        root.addView(actions);

        LinearLayout opacityRow = new LinearLayout(this);
        opacityRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView opacityLabel = text("الشفافية", 12, MUTED, false);
        opacityRow.addView(opacityLabel);
        SeekBar opacitySlider = new SeekBar(this);
        opacitySlider.setMax(100);
        opacitySlider.setProgress((int) (opacity * 100));
        opacitySlider.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        opacitySlider.setThumbTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        opacitySlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                opacity = Math.max(0.2f, progress / 100f);
                controlCanvas.invalidate();
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(0, dp(40), 1f);
        seekParams.setMargins(dp(10), 0, dp(10), 0);
        opacityRow.addView(opacitySlider, seekParams);
        sizeLabel = text("100%", 12, MUTED, false);
        opacityRow.addView(sizeLabel);
        root.addView(opacityRow);

        TextView disclaimer = text(
                "نموذج واجهة فقط — لا يرسل ضغطات إلى GeForce NOW ولا يقيس FPS الحقيقي",
                10, MUTED, false);
        disclaimer.setGravity(Gravity.CENTER);
        disclaimer.setPadding(0, dp(4), 0, 0);
        root.addView(disclaimer);

        setContentView(root);
    }

    private void addControl() {
        Control control = new Control("زر", "F", 0.5f, 0.5f);
        controls.add(control);
        selectedIndex = controls.size() - 1;
        controlCanvas.invalidate();
        editSelected();
    }

    private void resizeSelected(float delta) {
        Control selected = controls.get(selectedIndex);
        selected.scale = Math.max(0.65f, Math.min(1.7f, selected.scale + delta));
        sizeLabel.setText(String.format(Locale.getDefault(), "%d%%", (int) (selected.scale * 100)));
        controlCanvas.invalidate();
    }

    private void editSelected() {
        if (controls.isEmpty()) return;
        Control selected = controls.get(selectedIndex);
        LinearLayout fields = new LinearLayout(this);
        fields.setPadding(dp(18), dp(8), dp(18), 0);
        fields.setOrientation(LinearLayout.VERTICAL);

        EditText labelInput = new EditText(this);
        labelInput.setSingleLine(true);
        labelInput.setHint("اسم أو إيموجي الزر");
        labelInput.setText(selected.label);
        fields.addView(labelInput);

        EditText keyInput = new EditText(this);
        keyInput.setSingleLine(true);
        keyInput.setHint("المفتاح (مثال: W أو SPACE)");
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        keyInput.setText(selected.key);
        fields.addView(keyInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("تخصيص الزر")
                .setView(fields)
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("حفظ", (dialog, which) -> {
                    String label = labelInput.getText().toString().trim();
                    String key = keyInput.getText().toString().trim();
                    if (!label.isEmpty()) selected.label = label;
                    if (!key.isEmpty()) selected.key = key.toUpperCase(Locale.ROOT);
                    controlCanvas.invalidate();
                });
        if (controls.size() > 1) {
            builder.setNeutralButton("حذف", (dialog, which) -> {
                controls.remove(selectedIndex);
                selectedIndex = Math.max(0, selectedIndex - 1);
                sizeLabel.setText(String.format(Locale.getDefault(), "%d%%",
                        (int) (controls.get(selectedIndex).scale * 100)));
                controlCanvas.invalidate();
            });
        }
        builder.show();
    }

    private LinearLayout.LayoutParams weightParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(44), 1f);
        params.setMargins(dp(3), 0, dp(3), 0);
        return params;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setBackground(roundDrawable(PANEL, 12));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private android.graphics.drawable.GradientDrawable roundDrawable(int color, int radius) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class Control {
        String label;
        String key;
        float x;
        float y;
        float scale = 1f;

        Control(String label, String key, float x, float y) {
            this.label = label;
            this.key = key;
            this.x = x;
            this.y = y;
        }
    }

    private class ControlCanvas extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int dragging = -1;
        private float offsetX;
        private float offsetY;

        ControlCanvas() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            paint.setColor(Color.rgb(20, 33, 48));
            canvas.drawRoundRect(new RectF(0, 0, w, h), dp(20), dp(20), paint);

            paint.setShader(new android.graphics.LinearGradient(
                    0, 0, w, h, Color.rgb(26, 54, 65), Color.rgb(25, 30, 52),
                    android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRoundRect(new RectF(0, 0, w, h), dp(20), dp(20), paint);
            paint.setShader(null);

            paint.setColor(Color.argb(24, 255, 255, 255));
            for (int i = 0; i < 7; i++) {
                float x = w * (0.12f + i * 0.13f);
                float y = h * (0.2f + (i % 3) * 0.16f);
                canvas.drawCircle(x, y, dp(2), paint);
            }
            paint.setColor(Color.argb(55, 99, 224, 185));
            canvas.drawOval(new RectF(w * 0.32f, h * 0.30f, w * 0.72f, h * 0.47f), paint);
            paint.setColor(Color.argb(35, 255, 255, 255));
            canvas.drawRoundRect(new RectF(w * 0.38f, h * 0.53f, w * 0.62f, h * 0.56f),
                    dp(8), dp(8), paint);
            paint.setColor(Color.argb(145, 8, 12, 22));
            canvas.drawRoundRect(new RectF(dp(12), dp(12), dp(146), dp(40)),
                    dp(14), dp(14), paint);
            paint.setColor(MUTED);
            paint.setTextSize(dp(10));
            canvas.drawText("GAME PREVIEW", dp(23), dp(30), paint);
            if (showFps) {
                paint.setColor(ACCENT);
                canvas.drawText("60 FPS · DEMO", w - dp(100), dp(30), paint);
            }

            float baseRadius = Math.min(dp(25), w * 0.075f);
            for (int i = 0; i < controls.size(); i++) {
                Control control = controls.get(i);
                float cx = control.x * w;
                float cy = control.y * h;
                float buttonRadius = baseRadius * control.scale;
                boolean selected = i == selectedIndex;
                paint.setColor(Color.argb((int) (opacity * 210), 18, 27, 43));
                canvas.drawCircle(cx, cy, buttonRadius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(selected ? 2 : 1));
                paint.setColor(Color.argb((int) (opacity * 255),
                        selected ? 99 : 207, selected ? 224 : 220, selected ? 185 : 233));
                canvas.drawCircle(cx, cy, buttonRadius, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.argb((int) (opacity * 255), Color.red(Color.WHITE),
                        Color.green(Color.WHITE), Color.blue(Color.WHITE)));
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
                paint.setTextSize(dp(control.label.length() > 2 ? 11 : 16));
                canvas.drawText(control.label, cx, cy + dp(5), paint);
                paint.setColor(Color.argb((int) (opacity * 180), 170, 184, 203));
                paint.setTextSize(dp(8));
                canvas.drawText(control.key, cx, cy + buttonRadius + dp(12), paint);
                paint.setTextAlign(Paint.Align.LEFT);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                dragging = hitControl(x, y);
                if (dragging < 0) return true;
                selectedIndex = dragging;
                Control control = controls.get(dragging);
                sizeLabel.setText(String.format(Locale.getDefault(), "%d%%",
                        (int) (control.scale * 100)));
                offsetX = control.x - x / getWidth();
                offsetY = control.y - y / getHeight();
                invalidate();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_MOVE && dragging >= 0) {
                Control control = controls.get(dragging);
                control.x = clamp(x / getWidth() + offsetX, 0.04f, 0.96f);
                control.y = clamp(y / getHeight() + offsetY, 0.08f, 0.92f);
                invalidate();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                dragging = -1;
                performClick();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                dragging = -1;
                return true;
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        private int hitControl(float x, float y) {
            float baseRadius = Math.min(dp(25), getWidth() * 0.075f);
            for (int i = controls.size() - 1; i >= 0; i--) {
                Control control = controls.get(i);
                float dx = x - control.x * getWidth();
                float dy = y - control.y * getHeight();
                float radius = Math.max(baseRadius * control.scale, dp(28));
                if (dx * dx + dy * dy <= radius * radius) return i;
            }
            return -1;
        }
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
