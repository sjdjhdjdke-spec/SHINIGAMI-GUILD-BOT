package com.shinigami.carromassistant;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class AimOverlayService extends Service {
    private WindowManager wm;
    private View lineView;
    private LinearLayout controls;
    private boolean visible=true;
    private int lineColor=Color.CYAN;

    @Override public void onCreate() {
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        final int type=android.os.Build.VERSION.SDK_INT>=26 ?
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;

        lineView=new View(this) {
            Paint p=new Paint(3);
            @Override protected void onDraw(Canvas c) {
                super.onDraw(c);
                p.setColor(lineColor); p.setStrokeWidth(6f); p.setStyle(Paint.Style.STROKE);
                p.setShadowLayer(10,0,0,lineColor);
                float x1=getWidth()*0.18f, y1=getHeight()*0.72f;
                float x2=getWidth()*0.82f, y2=getHeight()*0.28f;
                c.drawLine(x1,y1,x2,y2,p);
                p.clearShadowLayer();
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x1,y1,9,p); c.drawCircle(x2,y2,9,p);
            }
        };
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.MATCH_PARENT,
            type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.START;
        wm.addView(lineView,lp);

        controls=new LinearLayout(this); controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(10,8,10,8); controls.setBackgroundColor(0xDD19191F);
        Button toggle=new Button(this); toggle.setText("AIM LINE ON / OFF");
        toggle.setOnClickListener(v->{ visible=!visible; lineView.setVisibility(visible?View.VISIBLE:View.GONE); });
        controls.addView(toggle);
        Button color=new Button(this); color.setText("CHANGE LINE COLOR");
        color.setOnClickListener(v->{ 
            if(lineColor==Color.CYAN) lineColor=Color.GREEN;
            else if(lineColor==Color.GREEN) lineColor=Color.YELLOW;
            else if(lineColor==Color.YELLOW) lineColor=Color.RED;
            else lineColor=Color.CYAN;
            lineView.invalidate();
        });
        controls.addView(color);
        Button close=new Button(this); close.setText("CLOSE ASSISTANT");
        close.setOnClickListener(v->stopSelf()); controls.addView(close);
        WindowManager.LayoutParams cp=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,
            type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        cp.gravity=Gravity.TOP|Gravity.END; cp.x=12; cp.y=120;
        wm.addView(controls,cp);
        Toast.makeText(this,"Aim overlay active. The guide line is fixed and does not track pieces automatically.",Toast.LENGTH_LONG).show();
    }
    @Override public void onDestroy() {
        if(wm!=null) {
            if(lineView!=null) wm.removeView(lineView);
            if(controls!=null) wm.removeView(controls);
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){ return null; }
}