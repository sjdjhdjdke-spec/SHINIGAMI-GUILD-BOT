package com.shinigami.carromassistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(12,12,16), PANEL=Color.rgb(29,29,37), RED=Color.rgb(220,35,48);
    private TextView status, angleValue, powerValue;
    private Switch aimSwitch, coachSwitch;
    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private Button button(String s) {
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD); b.setBackground(shape(RED,18)); return b;
    }
    private void gap(LinearLayout l,int h){ View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,h)); }
    private LinearLayout panel() {
        LinearLayout p=new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL); p.setPadding(16,16,16,16);
        p.setBackground(shape(PANEL,20)); return p;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,28,20,28);
        scroll.addView(root);
        TextView title=label("SHINIGAMI",28,RED,true); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub=label("CARROM AUTO PLAY ASSISTANT",13,Color.LTGRAY,true); sub.setGravity(Gravity.CENTER); root.addView(sub);
        TextView note=label("No login • No password • Companion mode",12,Color.GRAY,false);
        note.setGravity(Gravity.CENTER); note.setPadding(0,8,0,20); root.addView(note);
        LinearLayout launch=panel(); root.addView(launch);
        launch.addView(label("CARROM DISC POOL",18,Color.WHITE,true)); gap(launch,8);
        launch.addView(label("Launch the official game installed on this phone.",13,Color.LTGRAY,false)); gap(launch,12);
        Button open=button("OPEN CARROM DISC POOL"); launch.addView(open); open.setOnClickListener(v->openCarrom());
        gap(root,16);
        LinearLayout controls=panel(); root.addView(controls);
        controls.addView(label("ASSISTANT CONTROLS",18,Color.WHITE,true)); gap(controls,6);
        aimSwitch=new Switch(this); aimSwitch.setText("Aim Guide"); aimSwitch.setTextColor(Color.WHITE); controls.addView(aimSwitch);
        coachSwitch=new Switch(this); coachSwitch.setText("Shot Coach"); coachSwitch.setTextColor(Color.WHITE); controls.addView(coachSwitch);
        TextView disclaimer=label("These switches enable coaching settings only. They do not move the striker or tap the game automatically.",11,Color.GRAY,false);
        disclaimer.setPadding(0,8,0,4); controls.addView(disclaimer);
        gap(root,16);
        LinearLayout shot=panel(); root.addView(shot);
        shot.addView(label("MANUAL SHOT PLANNER",18,Color.WHITE,true)); gap(shot,8);
        angleValue=label("Aim angle: 0°",14,Color.WHITE,true); shot.addView(angleValue);
        SeekBar angleBar=new SeekBar(this); angleBar.setMax(180); angleBar.setProgress(90); shot.addView(angleBar);
        angleBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){angleValue.setText("Aim angle: "+(p-90)+"°");}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });
        gap(shot,10);
        powerValue=label("Suggested power: 50%",14,Color.WHITE,true); shot.addView(powerValue);
        SeekBar powerBar=new SeekBar(this); powerBar.setMax(100); powerBar.setProgress(50); shot.addView(powerBar);
        powerBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){powerValue.setText("Suggested power: "+p+"%");}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });
        gap(root,16);
        LinearLayout info=panel(); root.addView(info); info.addView(label("STATUS",16,Color.WHITE,true));
        status=label("Assistant stopped",13,Color.LTGRAY,false); gap(info,6); info.addView(status);
        Button start=button("START ASSISTANT"); gap(info,10); info.addView(start);
        Button stop=button("STOP ASSISTANT"); gap(info,8); info.addView(stop);
        start.setOnClickListener(v->{ if(!aimSwitch.isChecked()&&!coachSwitch.isChecked()) status.setText("Turn on Aim Guide or Shot Coach first."); else status.setText("Coaching enabled. Make all game moves manually."); });
        stop.setOnClickListener(v->{aimSwitch.setChecked(false);coachSwitch.setChecked(false);status.setText("Assistant stopped");});
        setContentView(scroll);
    }
    private void openCarrom() {
        Intent i=getPackageManager().getLaunchIntentForPackage("com.miniclip.carrom");
        if(i!=null) startActivity(i);
        else Toast.makeText(this,"Carrom Disc Pool not found. Install the official Play Store game first.",Toast.LENGTH_LONG).show();
    }
}
