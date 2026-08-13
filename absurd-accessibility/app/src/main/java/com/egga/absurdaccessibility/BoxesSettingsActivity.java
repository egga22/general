package com.egga.absurdaccessibility;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class BoxesSettingsActivity extends Activity {
    private Button modeButton;
    private TextView serviceState;

    @Override protected void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); buildUi(); }
    @Override protected void onResume() { super.onResume(); updateState(); }

    private void buildUi() {
        SharedPreferences prefs = Prefs.get(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Ui.BG);
        LinearLayout top = Ui.row(this); top.setPadding(Ui.dp(this,12),Ui.dp(this,8),Ui.dp(this,20),Ui.dp(this,8)); top.setBackgroundColor(Ui.TOP);
        root.addView(top, new LinearLayout.LayoutParams(-1, Ui.dp(this,72)));
        TextView back = Ui.text(this,"‹",44,Ui.TEXT,false); back.setGravity(Gravity.CENTER); back.setOnClickListener(v -> finish());
        top.addView(back,new LinearLayout.LayoutParams(Ui.dp(this,56),-1));
        top.addView(Ui.text(this,"Boxes",27,Ui.TEXT,false), new LinearLayout.LayoutParams(0,-1,1));
        ScrollView scroll = new ScrollView(this); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(Ui.dp(this,24),Ui.dp(this,22),Ui.dp(this,24),Ui.dp(this,50));
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        content.addView(Ui.text(this,"Every tap becomes a tiny search problem. Choose a grid cell, zoom into it, and repeat until the target is precise enough to click.",17,Ui.TEXT,false),new LinearLayout.LayoutParams(-1,-2));
        serviceState = Ui.text(this,"",14,Ui.MUTED,true); LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1,Ui.dp(this,48)); slp.topMargin=Ui.dp(this,14); content.addView(serviceState,slp);
        addSection(content,"Grid columns",numberPicker(2,6,Prefs.cols(this),v -> prefs.edit().putInt(Prefs.BOXES_COLS,v).apply()));
        addSection(content,"Grid rows",numberPicker(2,6,Prefs.rows(this),v -> prefs.edit().putInt(Prefs.BOXES_ROWS,v).apply()));
        NumberPicker precision = new NumberPicker(this); String[] values={"1 px — maximum intensity","2 px","4 px","8 px","16 px"}; int[] actual={1,2,4,8,16};
        precision.setMinValue(0); precision.setMaxValue(values.length-1); precision.setDisplayedValues(values); precision.setWrapSelectorWheel(false);
        int initial=0,current=Prefs.precision(this); for(int i=0;i<actual.length;i++) if(actual[i]==current) initial=i; precision.setValue(initial);
        precision.setOnValueChangedListener((p,o,n)->prefs.edit().putInt(Prefs.BOXES_PRECISION,actual[n]).apply()); addSection(content,"Final precision",precision);
        addSwitch(content,"Zoom selected box","Enlarge the chosen region to fill the screen before drawing the next grid.",Prefs.zoom(this),(b,c)->prefs.edit().putBoolean(Prefs.BOXES_ZOOM,c).apply());
        addSwitch(content,"Show box numbers","Label each cell so it is easier to keep your place.",Prefs.labels(this),(b,c)->prefs.edit().putBoolean(Prefs.BOXES_LABELS,c).apply());
        addSwitch(content,"Show precision readout","Display the current region size and remaining target precision.",Prefs.info(this),(b,c)->prefs.edit().putBoolean(Prefs.BOXES_INFO,c).apply());
        TextView safety=Ui.text(this,"Safety escape: while Boxes is running, a small Pause Boxes pill stays in the upper-left corner. Swipes are replayed to the app underneath so scrolling still works.",14,Ui.MUTED,false);
        LinearLayout.LayoutParams safelp=new LinearLayout.LayoutParams(-1,-2); safelp.topMargin=Ui.dp(this,24); content.addView(safety,safelp);
        modeButton=new Button(this); modeButton.setTextSize(17); modeButton.setAllCaps(false); LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,Ui.dp(this,58)); blp.topMargin=Ui.dp(this,28); content.addView(modeButton,blp); modeButton.setOnClickListener(v->onModeButton());
        setContentView(root);
    }

    private interface IntChanged { void changed(int value); }
    private NumberPicker numberPicker(int min,int max,int value,IntChanged listener){ NumberPicker p=new NumberPicker(this); p.setMinValue(min); p.setMaxValue(max); p.setValue(value); p.setWrapSelectorWheel(false); p.setOnValueChangedListener((x,o,n)->listener.changed(n)); return p; }
    private void addSection(LinearLayout c,String title,android.view.View control){ TextView label=Ui.text(this,title,18,Ui.TEXT,true); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Ui.dp(this,44)); lp.topMargin=Ui.dp(this,18); c.addView(label,lp); c.addView(control,new LinearLayout.LayoutParams(-1,Ui.dp(this,112))); }
    private void addSwitch(LinearLayout c,String title,String desc,boolean checked,CompoundButton.OnCheckedChangeListener listener){ LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(Ui.dp(this,18),Ui.dp(this,14),Ui.dp(this,18),Ui.dp(this,14)); box.setBackground(Ui.rounded(0xFF202124,16,this)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Ui.dp(this,116)); lp.topMargin=Ui.dp(this,14); c.addView(box,lp); LinearLayout row=Ui.row(this); box.addView(row,new LinearLayout.LayoutParams(-1,Ui.dp(this,46))); TextView label=Ui.text(this,title,17,Ui.TEXT,true); row.addView(label,new LinearLayout.LayoutParams(0,-1,1)); Switch sw=new Switch(this); sw.setChecked(checked); sw.setOnCheckedChangeListener(listener); row.addView(sw,new LinearLayout.LayoutParams(Ui.dp(this,70),-1)); box.addView(Ui.text(this,desc,14,Ui.MUTED,false),new LinearLayout.LayoutParams(-1,0,1)); }
    private void onModeButton(){ if(!isServiceEnabled()){ Toast.makeText(this,"Enable Absurd Accessibility, then return here.",Toast.LENGTH_LONG).show(); startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); return; } boolean next=!Prefs.boxesEnabled(this); Prefs.get(this).edit().putBoolean(Prefs.BOXES_ENABLED,next).apply(); BoxesAccessibilityService.refreshIfRunning(); updateState(); }
    private void updateState(){ if(serviceState==null||modeButton==null)return; boolean service=isServiceEnabled(),mode=Prefs.boxesEnabled(this); serviceState.setText(service?"Accessibility service: enabled":"Accessibility service: setup required"); modeButton.setText(!service?"Enable accessibility service":mode?"Pause Boxes":"Turn on Boxes"); }
    private boolean isServiceEnabled(){ AccessibilityManager manager=(AccessibilityManager)getSystemService(Context.ACCESSIBILITY_SERVICE); if(manager==null)return false; List<AccessibilityServiceInfo> enabled=manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK); for(AccessibilityServiceInfo info:enabled){ if(info.getResolveInfo()!=null&&info.getResolveInfo().serviceInfo!=null&&getPackageName().equals(info.getResolveInfo().serviceInfo.packageName)&&BoxesAccessibilityService.class.getName().equals(info.getResolveInfo().serviceInfo.name)) return true; } return false; }
}
