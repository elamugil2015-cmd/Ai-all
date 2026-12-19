package com.roboforge.ai;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);

        TextView title = new TextView(this);
        title.setText("ROBOFORGE AI");
        title.setTextSize(30);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your AI Assistant");
        subtitle.setTextSize(18);

        layout.addView(title);
        layout.addView(subtitle);

        setContentView(layout);
    }
}