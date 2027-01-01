package com.carrom.floatingaim;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    TextView info;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(25,25,25,25);
        layout.setBackgroundColor(Color.rgb(25,30,42));

        TextView title = new TextView(this);
        title.setText("🎯 Carrom Floating Aim Pro");
        title.setTextSize(22);
        title.setTextColor(Color.WHITE);
        layout.addView(title);

        info = new TextView(this);
        info.setText("Floating Aim Ready");
        info.setTextColor(Color.WHITE);
        info.setPadding(0,25,0,25);
        layout.addView(info);

        Button start = new Button(this);
        start.setText("ENABLE FLOATING AIM");
        layout.addView(start);

        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } else {
                startService(new Intent(this, AimService.class));
                info.setText("Floating Aim Started");
            }
        });

        setContentView(layout);
    }
}
