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
import android.widget.Toast;
import android.widget.Button;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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
        root.setPadding(45, 25, 45, 25);
        root.setBackgroundResource(R.drawable.background);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setGravity(Gravity.END);

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(54);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        date = new TextView(this);
        date.setTextColor(Color.LTGRAY);
        date.setTextSize(18);

        top.addView(clock);
        top.addView(date);
        root.addView(top);

        TextView heading = new TextView(this);
        heading.setText("Your Apps");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(28);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(0, 35, 0, 15);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(true);

        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        setContentView(root);

        loadApps(grid);
        addDefaultLauncherButton(root);

        handler.post(updateClock);
    }

    private void loadApps(GridLayout grid) {
        PackageManager pm = getPackageManager();

        Intent leanback = new Intent(Intent.ACTION_MAIN);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);

        List<ResolveInfo> apps = pm.queryIntentActivities(
            leanback, 0
        );

        if (apps == null || apps.isEmpty()) {
            Intent normal = new Intent(Intent.ACTION_MAIN);
            normal.addCategory(Intent.CATEGORY_LAUNCHER);
            apps = pm.queryIntentActivities(normal, 0);
        }

        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString().compareToIgnoreCase(
                    b.loadLabel(pm).toString()
                );
            }
        });

        String ownPackage = getPackageName();
        List<String> added = new ArrayList<>();

        for (ResolveInfo info : apps) {
            String packageName = info.activityInfo.packageName;

            if (packageName.equals(ownPackage)
                    || added.contains(packageName)) {
                continue;
            }

            added.add(packageName);
            addAppTile(grid, info);
        }

        if (added.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No launchable apps found");
            empty.setTextColor(Color.WHITE);
            empty.setTextSize(20);
            grid.addView(empty);
        }
    }

    private void addAppTile(GridLayout grid, ResolveInfo info) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(12, 12, 12, 12);
        tile.setFocusable(true);
        tile.setClickable(true);

        final String packageName = info.activityInfo.packageName;

        ImageView icon = new ImageView(this);
        try {
            icon.setImageDrawable(info.loadIcon(getPackageManager()));
        } catch (Exception e) {
        }

        LinearLayout.LayoutParams iconParams =
            new LinearLayout.LayoutParams(65, 65);
        tile.addView(icon, iconParams);

        TextView label = new TextView(this);
        label.setText(info.loadLabel(getPackageManager()));
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, 8, 0, 0);
        tile.addView(label);

        tile.setBackground(makeTileBackground(false));

        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean focused) {
                v.setBackground(makeTileBackground(focused));
            }
        });

        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                } else {
                    Toast.makeText(MainActivity.this,
                        "Cannot open this app",
                        Toast.LENGTH_SHORT).show();
                }
            }
        });

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 180;
        params.height = 145;
        params.setMargins(8, 8, 8, 8);

        grid.addView(tile, params);
    }

    private GradientDrawable makeTileBackground(boolean focused) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(18);

        if (focused) {
            shape.setColor(Color.rgb(65, 105, 155));
            shape.setStroke(4, Color.WHITE);
        } else {
            shape.setColor(Color.argb(190, 25, 40, 60));
            shape.setStroke(2, Color.argb(100, 255, 255, 255));
        }

        return shape;
    }

    private void addDefaultLauncherButton(LinearLayout root) {
        Button button = new Button(this);
        button.setText("Set as Default Launcher");
        button.setTextSize(16);
        button.setFocusable(true);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent home = new Intent(Intent.ACTION_MAIN);
                    home.addCategory(Intent.CATEGORY_HOME);
                    startActivity(home);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                        "Choose Crownline One UI in Home settings",
                        Toast.LENGTH_LONG).show();
                }
            }
        });

        root.addView(button);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(updateClock);
        super.onDestroy();
    }
}
