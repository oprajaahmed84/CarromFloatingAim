package com.carrom.floatingaim;

import android.content.*;
import android.graphics.*;
import android.view.*;

public class BoardView extends View {

    Paint p = new Paint(3);
    float angle = 90;
    float strikerX, strikerY;

    public BoardView(Context c) {
        super(c);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);

        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w,h)-35;
        float left = (w-size)/2;
        float top = (h-size)/2;
        float right = left+size;
        float bottom = top+size;

        p.setColor(Color.rgb(135,75,35));
        c.drawRect(left,top,right,bottom,p);

        p.setColor(Color.rgb(238,190,125));
        c.drawRect(left+22,top+22,right-22,bottom-22,p);

        p.setColor(Color.rgb(90,35,15));
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5);
        c.drawRect(left+22,top+22,right-22,bottom-22,p);
        p.setStyle(Paint.Style.FILL);

        float cx=w/2;
        float cy=h/2;

        p.setColor(Color.RED);
        c.drawCircle(cx,cy,35,p);

        p.setColor(Color.BLACK);
        c.drawCircle(cx,cy,12,p);

        p.setColor(Color.BLACK);
        c.drawCircle(left+35,top+35,24,p);
        c.drawCircle(right-35,top+35,24,p);
        c.drawCircle(left+35,bottom-35,24,p);
        c.drawCircle(right-35,bottom-35,24,p);

        float sx=cx;
        float sy=bottom-75;

        p.setColor(Color.BLUE);
        c.drawCircle(sx,sy,23,p);

        double rad=Math.toRadians(angle);
        float ex=sx+(float)Math.cos(rad)*size*0.65f;
        float ey=sy-(float)Math.sin(rad)*size*0.65f;

        p.setColor(Color.GREEN);
        p.setStrokeWidth(5);
        c.drawLine(sx,sy,ex,ey,p);

        p.setColor(Color.YELLOW);
        c.drawCircle(ex,ey,7,p);
    }

    public void setAngle(float a) {
        angle=a;
        invalidate();
    }
}
