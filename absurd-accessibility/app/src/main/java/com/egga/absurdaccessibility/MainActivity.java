package com.egga.absurdaccessibility;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView boxesStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (boxesStatus != null) boxesStatus.setText(Prefs.boxesEnabled(this) ? "ON" : "OFF");
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);

        LinearLayout top = Ui.row(this);
        top.setPadding(Ui.dp(this, 24), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 10));
        top.setBackgroundColor(Ui.TOP);
        root.addView(top, new LinearLayout.LayoutParams(-1, Ui.dp(this, 76)));

        TextView menu = Ui.text(this, "☰", 30, Ui.TEXT, false);
        top.addView(menu, new LinearLayout.LayoutParams(Ui.dp(this, 50), -1));

        TextView title = Ui.text(this, "Absurd Accessibility", 27, Ui.TEXT, false);
        top.addView(title, new LinearLayout.LayoutParams(0, -1, 1));

        TextView profile = Ui.text(this, "E", 18, Ui.TEXT, true);
        profile.setGravity(Gravity.CENTER);
        profile.setBackground(Ui.rounded(0xFFE91E63, 28, this));
        top.addView(profile, new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50)));

        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(this, 24), Ui.dp(this, 22), Ui.dp(this, 24), Ui.dp(this, 40));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        TextView heading = Ui.text(this, "Modes", 20, Ui.MUTED, true);
        content.addView(heading, new LinearLayout.LayoutParams(-1, Ui.dp(this, 44)));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.dp(this, 26), Ui.dp(this, 24), Ui.dp(this, 22), Ui.dp(this, 20));
        card.setBackground(Ui.gradient(0xFF365899, 0xFF1A73E8, 20, this));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> startActivity(new Intent(this, BoxesSettingsActivity.class)));
        content.addView(card, new LinearLayout.LayoutParams(-1, Ui.dp(this, 230)));

        LinearLayout titleRow = Ui.row(this);
        card.addView(titleRow, new LinearLayout.LayoutParams(-1, Ui.dp(this, 54)));
        TextView boxes = Ui.text(this, "Boxes", 32, 0xFFFFFFFF, false);
        titleRow.addView(boxes, new LinearLayout.LayoutParams(0, -1, 1));
        boxesStatus = Ui.text(this, Prefs.boxesEnabled(this) ? "ON" : "OFF", 13, 0xFFFFFFFF, true);
        boxesStatus.setGravity(Gravity.CENTER);
        boxesStatus.setBackground(Ui.rounded(0x55333333, 18, this));
        titleRow.addView(boxesStatus, new LinearLayout.LayoutParams(Ui.dp(this, 58), Ui.dp(this, 36)));

        TextView subtitle = Ui.text(this, "Recursive precision clicking", 18, 0xFFFFFFFF, true);
        card.addView(subtitle, new LinearLayout.LayoutParams(-1, Ui.dp(this, 42)));
        TextView desc = Ui.text(this, "Split the screen into a grid. Pick a box. Zoom in. Repeat until one pixel remains.", 16, 0xFFE8EAED, false);
        desc.setGravity(Gravity.TOP);
        card.addView(desc, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView footer = Ui.text(this, "2 × 2 default  •  1 px maximum intensity", 14, 0xFFE8EAED, false);
        card.addView(footer, new LinearLayout.LayoutParams(-1, Ui.dp(this, 32)));

        TextView coming = Ui.text(this, "More absurdity will live here later.", 16, Ui.MUTED, false);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 64));
        clp.topMargin = Ui.dp(this, 20);
        content.addView(coming, clp);
        setContentView(root);
    }
}
