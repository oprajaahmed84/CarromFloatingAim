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
                300, 340,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = 130;

        wm.addView(view, p);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (view != null && view.getParent() != null) {
            wm.removeView(view);
        }
    }

    class AimView extends View {

        Paint paint = new Paint(3);

        float angle = -1.57f;
        float targetX = 150;
        float targetY = 120;

        boolean movingTarget = false;

        AimView(Context c) {
            super(c);
        }

        void line(Canvas c, float x1, float y1,
                  float x2, float y2, int color,
                  float width) {
            paint.setColor(color);
            paint.setStrokeWidth(width);
            paint.setStyle(Paint.Style.STROKE);
            c.drawLine(x1,y1,x2,y2,paint);
            paint.setStyle(Paint.Style.FILL);
        }

        protected void onDraw(Canvas c) {
            super.onDraw(c);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(20,25,40));
            c.drawRoundRect(0,0,300,340,22,22,paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(18);
            c.drawText("CARROM AIM PRO",15,28,paint);

            paint.setColor(Color.RED);
            c.drawCircle(278,20,13,paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(15);
            c.drawText("X",273,25,paint);

            // Practice board
            paint.setColor(Color.rgb(145,95,48));
            c.drawRoundRect(15,48,285,310,12,12,paint);

            paint.setColor(Color.rgb(235,195,135));
            c.drawRoundRect(25,58,275,300,8,8,paint);

            // Board center
            paint.setColor(Color.rgb(180,130,75));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1);
            c.drawCircle(150,175,35,paint);
            paint.setStyle(Paint.Style.FILL);

            // Striker
            float sx = 150;
            float sy = 265;

            paint.setColor(Color.BLUE);
            c.drawCircle(sx,sy,15,paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(10);
            c.drawText("STRIKER",125,291,paint);

            // Aim direction
            float dx = (float)Math.cos(angle);
            float dy = (float)Math.sin(angle);

            float endX = sx + dx * 175;
            float endY = sy + dy * 175;

            line(c,sx,sy,endX,endY,
                 Color.GREEN,3);

            // Target coin
            paint.setColor(Color.YELLOW);
            c.drawCircle(targetX,targetY,12,paint);

            paint.setColor(Color.BLACK);
            paint.setTextSize(9);
            c.drawText("T",targetX-3,targetY+3,paint);

            // Manual collision alignment estimate
            float vx = targetX-sx;
            float vy = targetY-sy;

            float projection = vx*dx + vy*dy;
            float cross = Math.abs(vx*dy-vy*dx);

            if (projection > 0 && cross < 22) {

                float hitX = sx + dx*projection;
                float hitY = sy + dy*projection;

                line(c,hitX,hitY,
                     hitX+dx*90,hitY+dy*90,
                     Color.CYAN,3);

                paint.setColor(Color.GREEN);
                paint.setTextSize(11);
                c.drawText("TARGET ALIGNED",80,325,paint);

            } else {
                paint.setColor(Color.WHITE);
                paint.setTextSize(11);
                c.drawText("DRAG TO AIM / MOVE TARGET",55,325,paint);
            }
        }

        public boolean onTouchEvent(MotionEvent e) {

            float x = e.getX();
            float y = e.getY();

            if (e.getAction() == MotionEvent.ACTION_DOWN) {

                if (x > 255 && y < 45) {
                    stopSelf();
                    return true;
                }

                movingTarget =
                    Math.hypot(x-targetX,y-targetY) < 30;

                return true;
            }

            if (e.getAction() == MotionEvent.ACTION_MOVE) {

                if (movingTarget) {
                    targetX = Math.max(35,Math.min(265,x));
                    targetY = Math.max(65,Math.min(295,y));
                } else {
                    angle = (float)Math.atan2(
                        y-265,x-150
                    );
                }

                invalidate();
                return true;
            }

            return true;
        }
    }
}
