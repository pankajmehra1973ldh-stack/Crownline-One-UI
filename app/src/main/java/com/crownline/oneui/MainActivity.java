package com.crownline.oneui;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.os.Handler;
import android.widget.FrameLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

TextView clock, date;

Handler handler = new Handler();

Runnable updateClock = new Runnable() {
    @Override
    public void run() {
        clock.setText(new SimpleDateFormat(
            "hh:mm a", Locale.getDefault()
        ).format(new Date()));

        date.setText(new SimpleDateFormat(
            "EEEE, dd MMMM yyyy", Locale.getDefault()
        ).format(new Date()));

        handler.postDelayed(this, 1000);
    }
};

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    getWindow().getDecorView().setSystemUiVisibility(
        5894 | 1024 | 512
    );

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(55, 45, 55, 35);
    root.setGravity(Gravity.CENTER_VERTICAL);
    root.setBackgroundResource(R.drawable.background);

    clock = new TextView(this);
    clock.setTextColor(Color.WHITE);
    clock.setTextSize(58);
    clock.setGravity(Gravity.END);

    date = new TextView(this);
    date.setTextColor(Color.LTGRAY);
    date.setTextSize(19);
    date.setGravity(Gravity.END);

    LinearLayout clockBox = new LinearLayout(this);
    clockBox.setOrientation(LinearLayout.VERTICAL);
    clockBox.setGravity(Gravity.END);
    clockBox.addView(clock);
    clockBox.addView(date);

    root.addView(clockBox);

    TextView heading = new TextView(this);
    heading.setText("Good evening");
    heading.setTextColor(Color.WHITE);
    heading.setTextSize(32);
    heading.setPadding(0, 50, 0, 25);
    root.addView(heading);

    String[] apps = {
        "YouTube", "Settings", "Browser", "Apps"
    };

    LinearLayout row = new LinearLayout(this);

    for (String app : apps) {
        TextView tile = new TextView(this);
        tile.setText(app);
        tile.setTextColor(Color.WHITE);
        tile.setTextSize(19);
        tile.setGravity(Gravity.CENTER);
        tile.setFocusable(true);
        tile.setBackgroundColor(Color.rgb(38, 55, 78));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(190, 115);

        params.setMargins(8, 8, 8, 8);
        row.addView(tile, params);
    }

    root.addView(row);
    setContentView(root);

    handler.post(updateClock);
}

@Override
protected void onDestroy() {
    handler.removeCallbacks(updateClock);
    super.onDestroy();
}

}
