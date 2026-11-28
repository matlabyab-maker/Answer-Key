package com.answerkey;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.IBinder;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.database.Cursor;

public class FloatingButtonsService extends Service {
    private WindowManager wm;
    private LinearLayout group;
    private WindowManager.LayoutParams params;
    private float downX, downY;
    private int startX, startY;
    private boolean moved;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        group = new LinearLayout(this);
        group.setOrientation(LinearLayout.HORIZONTAL);
        group.setGravity(Gravity.CENTER);
        group.setClipToOutline(true);
        group.setBackground(roundBg());

        TextView file = makeButton("File", true);
        TextView answer = makeButton("Answer", false);
        group.addView(file, new LinearLayout.LayoutParams(dp(104), dp(52)));
        group.addView(answer, new LinearLayout.LayoutParams(dp(132), dp(52)));

        file.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("*/*");
            pick.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try { startActivity(pick); }
            catch (Exception e) { Toast.makeText(this, "امکان بازکردن فایل‌منیجر نیست", Toast.LENGTH_SHORT).show(); }
        });

        answer.setOnClickListener(v ->
            Toast.makeText(this, "عملکرد دکمه Answer هنوز نیاز به تعیین دارد", Toast.LENGTH_SHORT).show()
        );

        group.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX(); downY = event.getRawY();
                    startX = params.x; startY = params.y; moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
                    if (Math.abs(dx) > dp(4) || Math.abs(dy) > dp(4)) moved = true;
                    params.x = startX + (int) dx;
                    params.y = startY + (int) dy;
                    wm.updateViewLayout(group, params);
                    return true;
                case MotionEvent.ACTION_UP:
                    return true;
            }
            return false;
        });

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = dp(16); params.y = dp(180);
        wm.addView(group, params);
    }

    private TextView makeButton(String label, boolean left) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Color.BLACK);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xBFFFEB00);
        float r = dp(15);
        bg.setCornerRadii(left
            ? new float[]{r,r,0,0,0,0,r,r}
            : new float[]{0,0,r,r,r,r,0,0});
        t.setBackground(bg);
        return t;
    }

    private GradientDrawable roundBg() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0x00FFFFFF);
        d.setCornerRadius(dp(15));
        return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onDestroy() {
        if (group != null) { try { wm.removeView(group); } catch (Exception ignored) {} }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
