package com.carrom.floatingaim;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.content.*;

public class AimService extends Service {

    WindowManager wm;
    AimView view;

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        view = new AimView(this);

        WindowManager.LayoutParams p =
            new WindowManager.LayoutParams(
                230, 190,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        p.gravity = Gravity.TOP | Gravity.RIGHT;
        p.x = 20;
        p.y = 180;

        wm.addView(view, p);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if(view != null) wm.removeView(view);
    }

    class AimView extends View {
        Paint paint = new Paint(3);
        float angle = 0;

        AimView(Context c) {
            super(c);
        }

        protected void onDraw(Canvas c) {
            super.onDraw(c);

            paint.setColor(Color.rgb(25,30,43));
            c.drawRoundRect(0,0,230,190,18,18,paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(15);
            c.drawText("CARROM AIM PRO",15,25,paint);

            paint.setColor(Color.YELLOW);
            c.drawCircle(110,105,13,paint);

            paint.setColor(Color.GREEN);
            c.drawLine(110,105,
                110+(float)Math.cos(angle)*85,
                105+(float)Math.sin(angle)*65,paint);

            paint.setColor(Color.CYAN);
            c.drawText("DRAG TO AIM",65,165,paint);

            paint.setColor(Color.RED);
            c.drawText("X",207,20,paint);
        }

        public boolean onTouchEvent(android.view.MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_MOVE) {
                angle=(float)Math.atan2(
                    e.getY()-105,e.getX()-110);
                invalidate();
            }
            if(e.getAction()==MotionEvent.ACTION_UP &&
                e.getX()>190 && e.getY()<35) {
                stopSelf();
            }
            return true;
        }
    }
}
