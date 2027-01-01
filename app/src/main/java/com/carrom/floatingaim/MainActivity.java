package com.carrom.floatingaim;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.content.*;
import android.provider.Settings;

public class MainActivity extends Activity {

    TextView info, angleText;
    SeekBar angleBar;
    BoardView board;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24,24,24,24);
        layout.setBackgroundColor(Color.rgb(20,25,40));

        TextView title = new TextView(this);
        title.setText("🎯 CARROM AIM PRACTICE PRO");
        title.setTextSize(23);
        title.setTextColor(Color.WHITE);
        layout.addView(title);

        info = new TextView(this);
        info.setText("Practice Mode Ready");
        info.setTextColor(Color.GREEN);
        info.setTextSize(17);
        info.setPadding(0,25,0,20);
        layout.addView(info);

        angleText = new TextView(this);
        angleText.setText("Aim Angle: 90°");
        angleText.setTextColor(Color.WHITE);
        angleText.setTextSize(18);
        layout.addView(angleText);

        board = new BoardView(this);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
            -1, 500
        );
        layout.addView(board, bp);

        angleBar = new SeekBar(this);
        angleBar.setMax(360);
        angleBar.setProgress(90);
        layout.addView(angleBar);

        angleBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar s, int p, boolean user) {
                    angleText.setText("Aim Angle: " + p + "°");
                    board.setAngle(p);
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            }
        );

        addButton(layout, "🎱 TARGET PRACTICE", () ->
            info.setText("Target Practice Selected"));

        addButton(layout, "↗ BANK SHOT PRACTICE", () ->
            info.setText("Bank Shot Practice Selected"));

        addButton(layout, "🔄 RESET ANGLE", () -> {
            angleBar.setProgress(90);
            info.setText("Angle Reset");
        });

        addButton(layout, "🟢 ENABLE FLOATING PANEL", () -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } else {
                startService(new Intent(this, AimService.class));
                info.setText("Floating Panel Started");
            }
        });

        setContentView(layout);
    }

    void addButton(LinearLayout layout, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        layout.addView(button);
        button.setOnClickListener(v -> action.run());
    }
}
