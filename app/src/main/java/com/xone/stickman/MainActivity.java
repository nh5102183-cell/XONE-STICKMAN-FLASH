package com.xone.stickman;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.RectF;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            5894 | 1024 | 512 | 4096
        );
        setContentView(new GameView());
    }

    class GameView extends View {
        Paint p = new Paint(3);
        float playerX = 180, enemyX = 650;
        float ground, hp = 100, enemyHp = 100;
        boolean left, right, attack, menu;
        boolean god = false, autoKill = false;
        boolean unlockAll = true;
        long lastAttack = 0;
        int kills = 0;

        GameView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void color(int c) { p.setColor(c); }
        void text(Canvas c, String s, float x, float y, int size, int col) {
            p.setColor(col);
            p.setTextSize(size);
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            c.drawText(s, x, y, p);
        }

        void line(Canvas c, float x1, float y1, float x2, float y2,
                  int col, float width) {
            p.setColor(col);
            p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(x1, y1, x2, y2, p);
        }

        void stickman(Canvas c, float x, float y, int col) {
            p.setColor(col);
            c.drawCircle(x, y - 65, 17, p);
            line(c,x,y-47,x,y+5,col,9);
            line(c,x,y-30,x-24,y-5,col,8);
            line(c,x,y-30,x+25,y-8,col,8);
            line(c,x,y+5,x-20,y+38,col,9);
            line(c,x,y+5,x+20,y+38,col,9);
        }

        void button(Canvas c, String s, float x, float y, float w, float h) {
            p.setColor(Color.argb(210,25,35,55));
            c.drawRoundRect(new RectF(x,y,x+w,y+h),14,14,p);
            p.setColor(Color.WHITE);
            p.setTextSize(22);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(s,x+14,y+h/2+8,p);
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            ground=h-75;

            c.drawColor(Color.rgb(14,20,36));
            p.setColor(Color.rgb(25,38,61));
            c.drawCircle(w*.75f, h*.2f, 120, p);

            p.setColor(Color.rgb(35,49,66));
            c.drawRect(0,ground,w,h,p);
            line(c,0,ground,w,ground,Color.rgb(90,180,220),3);

            stickman(c,playerX,ground-45,Color.CYAN);
            if(enemyHp>0) stickman(c,enemyX,ground-45,Color.RED);

            text(c,"XONE STICKMAN FLASH",25,35,23,Color.WHITE);
            text(c,"KILLS: "+kills,25,67,17,Color.YELLOW);

            p.setColor(Color.DKGRAY);
            c.drawRoundRect(25,82,225,98,8,8,p);
            p.setColor(Color.GREEN);
            c.drawRoundRect(25,82,25+200*hp/100,98,8,8,p);
            text(c,"PLAYER HP",25,116,13,Color.WHITE);

            if(enemyHp>0) {
                p.setColor(Color.DKGRAY);
                c.drawRoundRect(w-225,82,w-25,98,8,8,p);
                p.setColor(Color.RED);
                c.drawRoundRect(w-225,82,w-225+200*enemyHp/100,98,8,8,p);
                text(c,"ENEMY HP",w-225,116,13,Color.WHITE);
            } else {
                text(c,"ENEMY DEFEATED!",w-250,110,18,Color.YELLOW);
            }

            button(c,"◀",25,h-65,75,48);
            button(c,"▶",110,h-65,75,48);
            button(c,"ATTACK",w-145,h-65,120,48);
            button(c,"MENU",w-115,20,90,42);

            if(menu) {
                p.setColor(Color.argb(235,5,10,22));
                c.drawRoundRect(w/2-170,55,w/2+170,h-35,18,18,p);
                text(c,"XONE MOD MENU",w/2-115,88,22,Color.CYAN);
                text(c,"GOD MODE: "+(god?"ON":"OFF"),w/2-125,135,19,Color.WHITE);
                text(c,"AUTO KILL: "+(autoKill?"ON":"OFF"),w/2-125,180,19,Color.WHITE);
                text(c,"UNLOCK ALL: ON",w/2-125,225,19,Color.GREEN);
                text(c,"Tap an option to toggle",w/2-125,270,14,Color.LTGRAY);
                text(c,"CLOSE",w/2-35,h-55,18,Color.YELLOW);
            }

            postInvalidateDelayed(30);
        }

        void hitEnemy() {
            if(enemyHp<=0) return;
            if(autoKill) enemyHp=0;
            else enemyHp-=25;
            if(enemyHp<=0) {
                enemyHp=0;
                kills++;
            }
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(), y=e.getY();
            int action=e.getAction();
            if(action==MotionEvent.ACTION_DOWN ||
               action==MotionEvent.ACTION_MOVE) {
                if(menu) {
                    float w=getWidth(), h=getHeight();
                    if(y>105 && y<155) god=!god;
                    else if(y>=155 && y<205) autoKill=!autoKill;
                    else if(y>h-80) menu=false;
                    invalidate();
                    return true;
                }
                if(y<75 && x>getWidth()-145) {
                    menu=true;
                    invalidate();
                    return true;
                }
                left=x<100 && y>getHeight()-100;
                right=x>=100 && x<220 && y>getHeight()-100;
                attack=x>getWidth()-170 && y>getHeight()-110;
                if(attack && System.currentTimeMillis()-lastAttack>350) {
                    hitEnemy();
                    lastAttack=System.currentTimeMillis();
                }
                if(left) playerX-=12;
                if(right) playerX+=12;
                playerX=Math.max(35,Math.min(getWidth()-35,playerX));
                invalidate();
                return true;
            }
            if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL) {
                left=right=attack=false;
                return true;
            }
            return true;
        }
    }
}
