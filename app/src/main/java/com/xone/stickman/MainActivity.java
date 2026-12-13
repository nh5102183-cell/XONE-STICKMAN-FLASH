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
import java.util.ArrayList;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            5894 | 1024 | 512 | 4096
        );
        setContentView(new Arena());
    }

    class Enemy {
        float x, hp = 100;
        boolean alive = true;
        Enemy(float x) { this.x = x; }
    }

    class Arena extends View {
        Paint p = new Paint(3);
        ArrayList<Enemy> enemies = new ArrayList<>();

        float px = 250, py = 0, vy = 0;
        float ground, frame = 0;
        float hp = 100;
        int kills = 0, combo = 0, weapon = 0, armor = 0;

        boolean left, right, god = false;
        boolean autoKill = false, menu = false;
        boolean attacking = false, dashing = false;
        boolean jumping = false;

        long attackTime = 0, dashTime = 0;
        long lastHit = 0;

        final int CYAN = Color.rgb(0,245,255);
        final int RED = Color.rgb(255,65,75);
        final int GOLD = Color.rgb(255,205,55);

        Arena() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            enemies.add(new Enemy(700));
            enemies.add(new Enemy(950));
        }

        void fill(Canvas c, int color, float l, float t, float r, float b) {
            p.setColor(color);
            c.drawRect(l,t,r,b,p);
        }

        void txt(Canvas c, String s, float x, float y, int size, int color) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
            c.drawText(s,x,y,p);
        }

        void line(Canvas c,float x,float y,float x2,float y2,int color,float sw) {
            p.setColor(color);
            p.setStrokeWidth(sw);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(x,y,x2,y2,p);
        }

        void panel(Canvas c,float x,float y,float w,float h) {
            p.setColor(Color.argb(220,15,25,43));
            c.drawRoundRect(new RectF(x,y,x+w,y+h),14,14,p);
        }

        void button(Canvas c,String s,float x,float y,float w,float h,int color) {
            p.setColor(Color.argb(220,30,48,70));
            c.drawRoundRect(new RectF(x,y,x+w,y+h),13,13,p);
            p.setColor(color);
            p.setTextSize(18);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(s,x+12,y+h/2+6,p);
        }

        void stickman(Canvas c,float x,float y,int color,boolean enemy) {
            float swing = (float)Math.sin(frame * 0.18f) * 12;
            p.setColor(color);
            c.drawCircle(x,y-64,16,p);
            line(c,x,y-47,x,y-4,color,8);

            if(attacking && !enemy) {
                line(c,x,y-34,x+42,y-27,color,8);
                line(c,x,y-34,x-20,y-10,color,8);
            } else {
                line(c,x,y-34,x-22-swing,y-8,color,7);
                line(c,x,y-34,x+22+swing,y-8,color,7);
            }

            line(c,x,y-4,x-19+swing,y+32,color,8);
            line(c,x,y-4,x+19-swing,y+32,color,8);

            if(!enemy && armor>0) {
                p.setColor(GOLD);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(4);
                c.drawCircle(x,y-64,21,p);
                p.setStyle(Paint.Style.FILL);
            }

            if(!enemy && weapon>0) {
                int wc = weapon==1 ? Color.WHITE : GOLD;
                line(c,x+24,y-28,x+62,y-48,wc,5);
                line(c,x+58,y-51,x+67,y-45,wc,3);
            }
        }

        void drawBackground(Canvas c,float w,float h) {
            c.drawColor(Color.rgb(12,18,35));

            p.setColor(Color.rgb(22,35,60));
            c.drawCircle(w*.78f,h*.22f,85,p);

            for(int i=0;i<8;i++) {
                float bx=i*w/7;
                float bh=100+(i%3)*48;
                fill(c,Color.rgb(20,31,52),bx,ground-bh,bx+65,ground);
                for(int j=0;j<3;j++) {
                    fill(c,Color.rgb(45,75,100),
                        bx+12+j*17,ground-bh+20,
                        bx+19+j*17,ground-bh+29);
                }
            }

            fill(c,Color.rgb(29,43,62),0,ground,w,h);
            line(c,0,ground,w,ground,Color.rgb(0,190,235),3);

            for(int i=0;i<20;i++) {
                float sx=(i*97)%((int)w);
                fill(c,Color.rgb(48,70,88),sx,ground+20,sx+30,ground+22);
            }
        }

        void attack() {
            long now=System.currentTimeMillis();
            if(now-attackTime<360) return;
            attackTime=now;
            attacking=true;
            combo++;

            for(Enemy e:enemies) {
                if(e.alive && Math.abs(e.x-px)<145) {
                    e.hp -= autoKill ? 200 : (weapon==0?30:weapon==1?45:60);
                    if(e.hp<=0) {
                        e.alive=false;
                        kills++;
                    }
                }
            }
        }

        void spawn() {
            int alive=0;
            for(Enemy e:enemies) if(e.alive) alive++;
            if(alive<3) enemies.add(new Enemy(getWidth()+100));
        }

        void update() {
            frame++;
            float w=getWidth();
            if(w==0) return;

            if(left) px-=5;
            if(right) px+=5;

            if(dashing) {
                px+=18;
                if(System.currentTimeMillis()-dashTime>230) dashing=false;
            }

            if(jumping) {
                py+=vy;
                vy+=0.9f;
                if(py>=0) {
                    py=0;
                    vy=0;
                    jumping=false;
                }
            }

            px=Math.max(35,Math.min(w-35,px));

            long now=System.currentTimeMillis();
            if(now-attackTime>180) attacking=false;

            for(Enemy e:enemies) {
                if(!e.alive) continue;
                if(e.x>px+48) e.x-=1.25f;
                else if(e.x<px-48) e.x+=1.25f;

                if(Math.abs(e.x-px)<55 && now-lastHit>850) {
                    if(!god) hp=Math.max(0,hp-8);
                    lastHit=now;
                }
            }

            if(hp<=0 && !god) {
                hp=100;
                px=180;
                for(Enemy e:enemies) e.alive=false;
            }

            spawn();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            ground=h-90;

            update();
            drawBackground(c,w,h);

            for(Enemy e:enemies) {
                if(!e.alive) continue;
                stickman(c,e.x,ground-38,RED,true);
                p.setColor(Color.DKGRAY);
                c.drawRect(e.x-25,ground-125,e.x+25,ground-117,p);
                p.setColor(Color.RED);
                c.drawRect(e.x-25,ground-125,
                    e.x-25+50*Math.max(0,e.hp)/100,ground-117,p);
            }

            int playerColor=armor>0?GOLD:CYAN;
            stickman(c,px,ground-38,playerColor,false);

            if(dashing) {
                for(int i=1;i<5;i++) {
                    line(c,px-i*17,ground-80,px-i*17,ground-15,
                        Color.argb(100,0,220,255),5);
                }
            }

            txt(c,"XONE STICKMAN FLASH",24,34,23,Color.WHITE);
            txt(c,"KILLS: "+kills+"   COMBO: "+combo,24,62,16,GOLD);

            panel(c,24,75,205,35);
            fill(c,Color.DKGRAY,32,84,220,99);
            fill(c,Color.GREEN,32,84,32+188*hp/100,99);
            txt(c,"HP "+(int)hp,35,124,13,Color.WHITE);

            txt(c,"WEAPON: "+(weapon==0?"FIST":weapon==1?"SWORD":"ENERGY BLADE"),
                24,151,14,CYAN);
            txt(c,"ARMOR: "+(armor==0?"NONE":"FLASH ARMOR"),
                24,174,14,GOLD);

            button(c,"<",20,h-70,65,48,Color.WHITE);
            button(c,">",95,h-70,65,48,Color.WHITE);
            button(c,"JUMP",170,h-70,85,48,CYAN);
            button(c,"DASH",w-300,h-70,85,48,CYAN);
            button(c,"HIT",w-205,h-70,85,48,GOLD);
            button(c,"WEAPON",w-110,h-70,100,48,Color.WHITE);
            button(c,"MENU",w-110,18,90,42,Color.WHITE);

            if(menu) {
                panel(c,w/2-175,65,350,h-105);
                txt(c,"XONE MOD MENU",w/2-100,100,22,CYAN);
                txt(c,"GOD MODE: "+(god?"ON":"OFF"),w/2-130,150,19,Color.WHITE);
                txt(c,"AUTO KILL: "+(autoKill?"ON":"OFF"),w/2-130,195,19,Color.WHITE);
                txt(c,"UNLOCK ALL: ON",w/2-130,240,19,GOLD);
                txt(c,"ARMOR: "+(armor==0?"OFF":"ON"),w/2-130,285,19,Color.WHITE);
                txt(c,"TAP OPTION TO TOGGLE",w/2-130,330,13,CYAN);
                txt(c,"CLOSE",w/2-35,h-65,19,GOLD);
            }

            postInvalidateDelayed(30);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
            int a=e.getAction();

            if(a==MotionEvent.ACTION_UP || a==MotionEvent.ACTION_CANCEL) {
                left=false;
                right=false;
                return true;
            }

            if(a!=MotionEvent.ACTION_DOWN && a!=MotionEvent.ACTION_MOVE)
                return true;

            if(menu) {
                if(y>115 && y<165) god=!god;
                else if(y>=165 && y<210) autoKill=!autoKill;
                else if(y>=210 && y<260) {
                    weapon=2;
                    armor=1;
                }
                else if(y>=h-90) menu=false;
                invalidate();
                return true;
            }

            if(y<70 && x>w-145) {
                menu=true;
                invalidate();
                return true;
            }

            if(y>h-100) {
                if(x<85) left=true;
                else if(x<165) right=true;
                else if(x<260) {
                    if(!jumping) {
                        jumping=true;
                        vy=-17;
                    }
                }
                else if(x>w-320 && x<w-210) {
                    dashing=true;
                    dashTime=System.currentTimeMillis();
                }
                else if(x>w-215 && x<w-115) attack();
                else if(x>w-115) weapon=(weapon+1)%3;
            } else if(a==MotionEvent.ACTION_DOWN) {
                if(x>w-145 && y<75) menu=true;
            }

            invalidate();
            return true;
        }
    }
}
