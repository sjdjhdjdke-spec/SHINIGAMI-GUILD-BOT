package com.shinigami.guildbot;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(12,12,16), PANEL = Color.rgb(29,29,37), RED = Color.rgb(220,35,48);
    private EditText guildInput, playerInput;
    private TextView logView, countView;
    private LinearLayout logList;
    private SharedPreferences prefs;
    private int count = 0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("guild_helper", MODE_PRIVATE);
        count = prefs.getInt("count", 0);
        buildUi();
        addLog("Companion ready. No automatic game-server actions are performed.");
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private EditText field(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint);
        e.setHintTextColor(Color.GRAY); e.setTextColor(Color.WHITE); e.setPadding(18,8,18,8);
        e.setBackground(bg(Color.rgb(43,43,53), 18)); return e;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(bg(RED, 18)); return b;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20,28,20,28); scroll.addView(root);
        TextView brand = text("SHINIGAMI", 27, RED, true); brand.setGravity(Gravity.CENTER);
        root.addView(brand);
        TextView sub = text("FREE FIRE GUILD COMPANION", 13, Color.LTGRAY, true); sub.setGravity(Gravity.CENTER);
        root.addView(sub);
        TextView note = text("UID manager • Request tracker • Game launcher", 12, Color.GRAY, false);
        note.setGravity(Gravity.CENTER); note.setPadding(0,8,0,20); root.addView(note);

        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16,16,16,16); card.setBackground(bg(PANEL,22)); root.addView(card);
        card.addView(text("GUILD DETAILS",16,Color.WHITE,true));
        guildInput = field("Enter Guild UID / ID"); addGap(card,8); card.addView(guildInput);
        addGap(card,14); card.addView(text("PLAYER DETAILS",16,Color.WHITE,true));
        playerInput = field("Enter Player UID"); addGap(card,8); card.addView(playerInput);
        addGap(card,14);
        Button save = button("＋  Save Player UID"); card.addView(save);
        save.setOnClickListener(v -> savePlayer());
        addGap(card,8);
        Button open = button("OPEN FREE FIRE"); card.addView(open);
        open.setOnClickListener(v -> openGame());

        addGap(root,18);
        LinearLayout status = new LinearLayout(this); status.setPadding(16,14,16,14);
        status.setBackground(bg(PANEL,18)); status.setOrientation(LinearLayout.VERTICAL); root.addView(status);
        status.addView(text("SAVED PLAYER ENTRIES",13,Color.LTGRAY,true));
        countView = text(String.valueOf(count),26,Color.WHITE,true); status.addView(countView);
        addGap(root,18);
        root.addView(text("REQUEST TRACKER",18,Color.WHITE,true));
        TextView explanation = text("After opening Free Fire, send or manage the guild request in the game yourself. Then record its status below.",12,Color.GRAY,false);
        explanation.setPadding(0,6,0,10); root.addView(explanation);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL); root.addView(actions);
        Button sent = button("Request sent"); actions.addView(sent,new LinearLayout.LayoutParams(0,52,1));
        Button joined = button("Joined"); LinearLayout.LayoutParams jp = new LinearLayout.LayoutParams(0,52,1); jp.setMargins(8,0,0,0); actions.addView(joined,jp);
        sent.setOnClickListener(v -> addLog("Request marked as SENT for UID: " + playerInput.getText().toString().trim()));
        joined.setOnClickListener(v -> addLog("Player marked as JOINED: " + playerInput.getText().toString().trim()));
        addGap(root,18);
        root.addView(text("ACTIVITY LOG",18,Color.WHITE,true));
        logList = new LinearLayout(this); logList.setOrientation(LinearLayout.VERTICAL);
        logList.setPadding(14,12,14,12); logList.setBackground(bg(PANEL,18)); root.addView(logList);
        Button clear = button("Clear activity log"); addGap(root,10); root.addView(clear);
        clear.setOnClickListener(v -> logList.removeAllViews());
        setContentView(scroll);
    }
    private void addGap(LinearLayout l,int h) { View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,h)); }
    private void savePlayer() {
        String uid = playerInput.getText().toString().trim();
        if (uid.isEmpty()) { playerInput.setError("Enter a Player UID"); return; }
        String guild = guildInput.getText().toString().trim();
        prefs.edit().putString("guild",guild).putString("last_uid",uid).putInt("count",++count).apply();
        countView.setText(String.valueOf(count));
        addLog("Saved Player UID: "+uid+(guild.isEmpty()?"":" • Guild: "+guild));
    }
    private void openGame() {
        String[] packages = {"com.garena.game.ffi","com.dts.freefiremax","com.dts.freefireth"};
        PackageManager pm = getPackageManager();
        for (String p: packages) {
            Intent launch = pm.getLaunchIntentForPackage(p);
            if (launch != null) { startActivity(launch); addLog("Opened Free Fire."); return; }
        }
        addLog("Free Fire app not found. Install the official game first.");
        Toast.makeText(this,"Free Fire not found on this phone.",Toast.LENGTH_LONG).show();
    }
    private void addLog(String message) {
        if (logList == null) return;
        TextView item = text("• "+new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date())+"  "+message,12,Color.LTGRAY,false);
        item.setPadding(0,5,0,5); logList.addView(item,0);
    }
}
