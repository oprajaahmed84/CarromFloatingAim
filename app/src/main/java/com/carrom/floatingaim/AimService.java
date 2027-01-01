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

        float strikerX = 150;
        float strikerY = 265;
        float targetX = 150;
        float targetY = 135;

        int moving = 0;

        final float R = 12;
        final float SR = 15;

        float[][] pockets = {
            {35,70}, {265,70},
            {35,288}, {265,288}
        };

        AimView(Context c) {
            super(c);
        }

        void circle(Canvas c, float x, float y,
                    float r, int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
            c.drawCircle(x,y,r,paint);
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

        int nearestPocket() {
            int best = 0;
            float distance = Float.MAX_VALUE;

            for (int i=0; i<pockets.length; i++) {
                float d = (float)Math.hypot(
                    pockets[i][0]-targetX,
                    pockets[i][1]-targetY
                );

                if (d < distance) {
                    distance = d;
                    best = i;
                }
            }
            return best;
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            // Panel
            paint.setColor(Color.rgb(20,25,40));
            c.drawRoundRect(0,0,300,340,22,22,paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(17);
            c.drawText("CARROM AIM PRO",15,29,paint);

            circle(c,278,20,13,Color.RED);
            paint.setColor(Color.WHITE);
            paint.setTextSize(15);
            c.drawText("X",273,25,paint);

            // Board
            paint.setColor(Color.rgb(115,70,35));
            c.drawRoundRect(15,48,285,310,14,14,paint);

            paint.setColor(Color.rgb(235,195,135));
            c.drawRoundRect(25,58,275,300,8,8,paint);

            // Board markings
            paint.setColor(Color.rgb(170,115,65));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            c.drawCircle(150,175,35,paint);
            c.drawCircle(150,175,8,paint);
            c.drawRect(55,90,245,270,paint);
            paint.setStyle(Paint.Style.FILL);

            // Four pockets
            for (float[] pocket : pockets) {
                circle(c,pocket[0],pocket[1],15,
                    Color.rgb(35,20,12));
                circle(c,pocket[0],pocket[1],10,
                    Color.BLACK);
            }

            // Selected pocket
            int pi = nearestPocket();
            float px = pockets[pi][0];
            float py = pockets[pi][1];

            // Coin to pocket guide
            line(c,targetX,targetY,px,py,
                 Color.CYAN,3);

            // Contact point calculation
            float vx = px-targetX;
            float vy = py-targetY;
            float len = (float)Math.hypot(vx,vy);

            if (len > 0) {
                float ux = vx/len;
                float uy = vy/len;

                float hitX = targetX-ux*(R+SR);
                float hitY = targetY-uy*(R+SR);

                // Striker to contact point
                line(c,strikerX,strikerY,
                     hitX,hitY,Color.GREEN,3);

                // Contact marker
                circle(c,hitX,hitY,4,Color.WHITE);
            }

            // Target coin
            circle(c,targetX,targetY,R,Color.YELLOW);
            circle(c,targetX,targetY,5,
                Color.rgb(170,100,0));

            // Striker
            circle(c,strikerX,strikerY,SR,Color.BLUE);
            circle(c,strikerX,strikerY,5,Color.WHITE);

            // Labels
            paint.setColor(Color.WHITE);
            paint.setTextSize(10);
            c.drawText("STRIKER",strikerX-22,strikerY+27,paint);
            c.drawText("COIN",targetX-13,targetY-18,paint);

            paint.setTextSize(11);
            paint.setColor(Color.GREEN);
            c.drawText("GREEN: STRIKER AIM",15,325,paint);

            paint.setColor(Color.CYAN);
            c.drawText("CYAN: COIN TO POCKET",155,325,paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX();
            float y=e.getY();

            if (e.getAction()==MotionEvent.ACTION_DOWN) {

                if (x>255 && y<45) {
                    stopSelf();
                    return true;
                }

                if (Math.hypot(x-strikerX,y-strikerY)<28) {
                    moving=1;
                } else if (Math.hypot(
                    x-targetX,y-targetY)<28) {
                    moving=2;
                } else {
                    moving=0;
                }

                return true;
            }

            if (e.getAction()==MotionEvent.ACTION_MOVE) {

                if (moving==1) {
                    strikerX=Math.max(45,Math.min(255,x));
                    strikerY=Math.max(85,Math.min(280,y));
                }

                if (moving==2) {
                    targetX=Math.max(50,Math.min(250,x));
                    targetY=Math.max(85,Math.min(275,y));
                }

                invalidate();
                return true;
            }

            if (e.getAction()==MotionEvent.ACTION_UP) {
                moving=0;
                return true;
            }

            return true;
        }
    }
}
