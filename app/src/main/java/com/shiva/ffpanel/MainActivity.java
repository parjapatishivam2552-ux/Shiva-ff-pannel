package com.shiva.ffpanel;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.Random;

public class MainActivity extends Activity {
    final int BG=Color.rgb(9,11,16), CARD=Color.rgb(23,27,36), RED=Color.rgb(255,52,52);
    TextView stats, feedback;
    PracticeView practice;
    int shots=0, heads=0, body=0, misses=0;
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}
    TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,1); return t;
    }
    GradientDrawable panel(int color){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(16)); return d;
    }
    void refresh(){
        int pct=shots==0?0:Math.round(heads*100f/shots);
        stats.setText("SHOTS  "+shots+"     HEADSHOTS  "+heads+"     BODY  "+body+"     MISSES  "+misses+
                "\nHEADSHOT RATE  "+pct+"%");
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        ScrollView sc=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(16),dp(20),dp(16),dp(22)); root.setBackgroundColor(BG);
        sc.addView(root); setContentView(sc);

        TextView title=label("SHIVA FF",30,RED,true); title.setGravity(17); root.addView(title);
        TextView sub=label("HEADSHOT TRAINER  •  AUTO TRACKER",12,Color.LTGRAY,true); sub.setGravity(17);
        sub.setPadding(0,dp(4),0,dp(16)); root.addView(sub);

        TextView notice=label("TRAINING SIMULATOR — tap the dummy target below",13,Color.WHITE,true);
        notice.setPadding(dp(12),dp(12),dp(12),dp(12)); notice.setBackground(panel(CARD)); root.addView(notice);

        practice=new PracticeView();
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(330)); pp.setMargins(0,dp(12),0,dp(12)); root.addView(practice,pp);

        stats=label("",14,Color.WHITE,true); stats.setPadding(dp(14),dp(14),dp(14),dp(14)); stats.setBackground(panel(CARD)); root.addView(stats);
        refresh();
        feedback=label("Tap the red head circle for a headshot.",13,Color.rgb(120,230,150),true);
        feedback.setPadding(dp(4),dp(12),dp(4),dp(10)); root.addView(feedback);

        Button reset=new Button(this); reset.setText("Reset Auto Tracker"); reset.setAllCaps(false); reset.setTextColor(Color.WHITE); reset.setBackground(panel(RED));
        root.addView(reset,new LinearLayout.LayoutParams(-1,dp(50)));
        reset.setOnClickListener(v->{shots=heads=body=misses=0; refresh(); feedback.setText("Tracker reset. Start practicing!");});

        addInfo(root,"⚡ Sensitivity Guide","Use your in-game training area to test small sensitivity changes. This app does not change Free Fire settings.");
        addInfo(root,"🎮 Drag Practice","Practice controlled swipes and crosshair placement on the on-screen dummy.");
        addInfo(root,"📍 Enemy Awareness","Use the in-game minimap, sound cues and teammate callouts. No hidden enemy-location feature.");
        TextView foot=label("Unofficial practice companion. Does not connect to, modify, or automate Free Fire.",10,Color.GRAY,false);
        foot.setGravity(17); foot.setPadding(0,dp(16),0,0); root.addView(foot);
    }
    void addInfo(LinearLayout root,String h,String desc){
        TextView t=label(h+"\n"+desc,14,Color.WHITE,true); t.setPadding(dp(14),dp(14),dp(14),dp(14));
        t.setBackground(panel(CARD)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(10),0,0); root.addView(t,p);
    }

    class PracticeView extends View {
        Paint p=new Paint(3); Random r=new Random();
        float cx=0, cy=0, radius=dp(40);
        PracticeView(){super(MainActivity.this); setBackground(panel(Color.rgb(15,19,28)));}
        void moveTarget(){
            float w=getWidth(), h=getHeight();
            cx=radius+dp(12)+r.nextFloat()*Math.max(1,w-2*(radius+dp(12)));
            cy=radius+dp(12)+r.nextFloat()*Math.max(1,h-2*(radius+dp(12)));
        }
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){moveTarget();}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            p.setColor(Color.rgb(35,43,58)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1));
            for(int x=0;x<getWidth();x+=dp(30)) c.drawLine(x,0,x,getHeight(),p);
            for(int y=0;y<getHeight();y+=dp(30)) c.drawLine(0,y,getWidth(),y,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(75,86,105));
            c.drawRoundRect(cx-radius/2,cy-radius/2,cx+radius/2,cy+radius*1.5f,dp(18),dp(18),p);
            p.setColor(Color.rgb(255,52,52)); c.drawCircle(cx,cy-radius/2,radius/2.5f,p);
            p.setColor(Color.WHITE); p.setTextSize(dp(11)); p.setTextAlign(Paint.Align.CENTER);
            c.drawText("HEAD",cx,cy-radius/2+dp(4),p);
            p.setColor(Color.rgb(110,130,160)); c.drawText("BODY",cx,cy+radius/2+dp(4),p);
            p.setColor(Color.LTGRAY); c.drawText("PRACTICE DUMMY",getWidth()/2,getHeight()-dp(12),p);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_UP){
                float dx=e.getX()-cx, dy=e.getY()-(cy-radius/2);
                float dist=(float)Math.sqrt(dx*dx+dy*dy);
                shots++;
                if(dist<radius/2.5f){heads++; feedback.setText("HEADSHOT! Great aim 🔥");}
                else if(Math.abs(e.getX()-cx)<radius/2 && e.getY()>cy-radius/2 && e.getY()<cy+radius*1.5f){
                    body++; feedback.setText("Body hit — aim a little higher.");
                } else {misses++; feedback.setText("Miss — try again.");}
                refresh(); moveTarget(); invalidate(); return true;
            }
            return true;
        }
    }
}
