package com.crownline.oneui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.GridLayout;
import android.widget.Button;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MainActivity extends Activity {

    private TextView clock;
    private TextView date;
    private Handler handler = new Handler();

    private Runnable clockTask = new Runnable() {
        @Override
        public void run() {
            Date now = new Date();

            clock.setText(new SimpleDateFormat(
                "hh:mm a", Locale.getDefault()
            ).format(now));

            date.setText(new SimpleDateFormat(
                "EEEE, dd MMMM yyyy", Locale.getDefault()
            ).format(now));

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 25, 40, 20);
        root.setBackgroundResource(R.drawable.background);

        LinearLayout clockBox = new LinearLayout(this);
        clockBox.setOrientation(LinearLayout.VERTICAL);
        clockBox.setGravity(Gravity.END);

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(54);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        date = new TextView(this);
        date.setTextColor(Color.LTGRAY);
        date.setTextSize(18);

        clockBox.addView(clock);
        clockBox.addView(date);
        root.addView(clockBox);

        TextView heading = new TextView(this);
        heading.setText("Your Apps");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(28);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, 30, 0, 15);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);

        scroll.addView(grid);

        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        Button homeButton = new Button(this);
        homeButton.setText("Set as Default Launcher");
        homeButton.setFocusable(true);

        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent home = new Intent(Intent.ACTION_MAIN);
                home.addCategory(Intent.CATEGORY_HOME);
                startActivity(home);
            }
        });

        root.addView(homeButton);

        setContentView(root);

        loadApps(grid);
        handler.post(clockTask);
    }

    private void loadApps(GridLayout grid) {
        PackageManager pm = getPackageManager();

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);

        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);

        if (apps == null || apps.isEmpty()) {
            Intent fallback = new Intent(Intent.ACTION_MAIN);
            fallback.addCategory(Intent.CATEGORY_LAUNCHER);
            apps = pm.queryIntentActivities(fallback, 0);
        }

        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString().compareToIgnoreCase(
                    b.loadLabel(pm).toString()
                );
            }
        });

        ArrayList<String> added = new ArrayList<String>();

        for (ResolveInfo info : apps) {
            final String packageName =
                info.activityInfo.packageName;

            if (packageName.equals(getPackageName())
                    || added.contains(packageName)) {
                continue;
            }

            added.add(packageName);
            addTile(grid, info);
        }
    }

    private void addTile(GridLayout grid, ResolveInfo info) {
        final String packageName =
            info.activityInfo.packageName;

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(8, 8, 8, 8);
        tile.setFocusable(true);
        tile.setClickable(true);

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(
            info.loadIcon(getPackageManager())
        );

        tile.addView(icon, new LinearLayout.LayoutParams(
            65, 65
        ));

        TextView label = new TextView(this);
        label.setText(info.loadLabel(getPackageManager()));
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, 8, 0, 0);

        tile.addView(label);

        tile.setBackground(tileBackground(false));

        tile.setOnFocusChangeListener(
            new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean focused) {
                    v.setBackground(tileBackground(focused));
                }
            }
        );

        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    startActivity(launch);
                } else {
                    Toast.makeText(MainActivity.this,
                        "Cannot open app",
                        Toast.LENGTH_SHORT).show();
                }
            }
        });

        GridLayout.LayoutParams params =
            new GridLayout.LayoutParams();

        params.width = 175;
        params.height = 145;
        params.setMargins(7, 7, 7, 7);

        grid.addView(tile, params);
    }

    private GradientDrawable tileBackground(boolean focused) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(16);

        if (focused) {
            shape.setColor(Color.rgb(65, 105, 155));
            shape.setStroke(4, Color.WHITE);
        } else {
            shape.setColor(Color.argb(210, 25, 40, 60));
            shape.setStroke(2, Color.LTGRAY);
        }

        return shape;
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockTask);
        super.onDestroy();
    }
}
