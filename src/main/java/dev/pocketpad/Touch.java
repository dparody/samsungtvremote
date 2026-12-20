package dev.pocketpad;

import android.graphics.*;
import android.view.*;

final class Touch extends View {
    final Main ui;
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    final float density;
    final int slop;
    float x,y,startX,startY,wheel,remX,remY;
    boolean down,scroll,moved;
    Touch(Main ui) {
        super(ui);
        this.ui=ui;
        density=getResources().getDisplayMetrics().density;
        slop=ViewConfiguration.get(ui).getScaledTouchSlop();
        setContentDescription("Trackpad. Tap to left click.");
        setOnClickListener(v->ui.click(1));
    }
    @Override protected void onDraw(Canvas c) {
        float cx=getWidth()/2f,cy=getHeight()/2f;
        paint.setColor(0xff344557);
        for(float i=ui.dp(18);i<getWidth()-ui.dp(12);i+=ui.dp(18))
            for(float j=ui.dp(18);j<getHeight()-ui.dp(12);j+=ui.dp(18))
                if(down || Math.abs(i-cx)>ui.dp(92) || Math.abs(j-cy)>ui.dp(47))
                    c.drawCircle(i,j,density,paint);
        if(down) {
            paint.setColor(0x3374efd1);
            c.drawCircle(x,y,ui.dp(31),paint);
            paint.setColor(Main.MINT);
            c.drawCircle(x,y,ui.dp(6),paint);
        } else {
            c.save();
            c.translate(cx,cy-ui.dp(11));
            c.scale(density,density);
            Path cursor=new Path();
            cursor.moveTo(-11,-15);cursor.lineTo(14,0);cursor.lineTo(4,2);
            cursor.lineTo(11,13);cursor.lineTo(6,16);cursor.lineTo(-1,5);
            cursor.lineTo(-8,12);cursor.close();
            paint.setColor(Main.MINT);
            c.drawPath(cursor,paint);
            c.restore();
            paint.setColor(Main.MUTED);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(ui.dp(14));
            c.drawText("Slide to move  ·  Tap to click",cx,cy+ui.dp(30),paint);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float px=e.getX(),py=e.getY();
        switch(e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                down=true;
                moved=scroll=false;
                remX=remY=wheel=0;
                startX=x=px;startY=y=py;
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                scroll=moved=true;
                y=(py+e.getY(1))/2;
                break;
            case MotionEvent.ACTION_MOVE:
                if(scroll) {
                    if(e.getPointerCount()<2) break;
                    py=(py+e.getY(1))/2;
                    wheel+=(y-py)/ui.dp(18);
                    int ticks=(int)wheel;
                    if(ticks!=0) ui.link.mouse(0,0,0,ticks);
                    wheel-=ticks;
                } else {
                    if(!moved && Math.hypot(px-startX,py-startY)<slop) break;
                    moved=true;
                    remX+=(px-x)*3.5f/density;
                    remY+=(py-y)*3.5f/density;
                    int dx=(int)remX,dy=(int)remY;
                    if(dx!=0||dy!=0) ui.link.mouse(0,dx,dy,0);
                    remX-=dx;remY-=dy;
                }
                x=px;y=py;
                break;
            case MotionEvent.ACTION_UP:
                if(!moved && e.getEventTime()-e.getDownTime()<450) performClick();
                down=false;
                break;
            case MotionEvent.ACTION_CANCEL: down=false;break;
        }
        invalidate();
        return true;
    }
}
