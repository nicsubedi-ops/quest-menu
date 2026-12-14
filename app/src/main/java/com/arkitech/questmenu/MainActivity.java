package com.arkitech.questmenu;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// grid settings menu styled like the quest v44 settings panel
public class MainActivity extends Activity {

    static final int BG_PANEL = 0xF2202124;
    static final int TILE = 0xFF3A3B3F;
    static final int TILE_HOVER = 0xFF4A4C51;
    static final int TILE_SELECTED = 0xFF1A73E8;
    static final int TEXT_SUB = 0xFFB0B3B8;

    static class Item {
        String title, sub; int icon; String[] actions;
        Item(String t, String s, int i, String... a) { title = t; sub = s; icon = i; actions = a; }
    }

    final List<Item> items = new ArrayList<>();
    final List<View> tiles = new ArrayList<>();
    GridLayout grid;
    View selected;

    int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(r));
        return g;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildItems();

        // root: transparent-ish backdrop + centered panel
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF101113);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(round(BG_PANEL, 18));
        panel.setPadding(dp(18), dp(14), dp(18), dp(10));
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        plp.setMargins(dp(16), dp(16), dp(16), dp(16));
        root.addView(panel, plp);

        // search bar
        LinearLayout search = new LinearLayout(this);
        search.setOrientation(LinearLayout.HORIZONTAL);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setBackground(round(0xFF3A3B3F, 22));
        search.setPadding(dp(14), 0, dp(14), 0);
        ImageView sIcon = new ImageView(this);
        sIcon.setImageResource(R.drawable.ic_search);
        sIcon.setColorFilter(TEXT_SUB);
        search.addView(sIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));
        EditText query = new EditText(this);
        query.setHint("Search settings");
        query.setHintTextColor(TEXT_SUB);
        query.setTextColor(Color.WHITE);
        query.setTextSize(14);
        query.setSingleLine(true);
        query.setBackground(null);
        query.setPadding(dp(10), 0, 0, 0);
        search.addView(query, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(420), dp(40));
        slp.gravity = Gravity.CENTER_HORIZONTAL;
        slp.bottomMargin = dp(14);
        panel.addView(search, slp);

        // tile grid
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(true);
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        scroll.addView(grid, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        for (Item it : items) tiles.add(makeTile(it));
        layoutTiles("");

        query.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable e) { layoutTiles(e.toString()); }
        });

        // bottom bar: close / minimize + title
        FrameLayout bar = new FrameLayout(this);
        LinearLayout ctrls = new LinearLayout(this);
        ctrls.setOrientation(LinearLayout.HORIZONTAL);
        ctrls.addView(barButton(R.drawable.ic_close, v -> finish()));
        ctrls.addView(barButton(R.drawable.ic_minimize, v -> moveTaskToBack(true)));
        bar.addView(ctrls, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL));
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextColor(Color.WHITE);
        title.setTextSize(13);
        bar.addView(title, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        blp.topMargin = dp(6);
        panel.addView(bar, blp);

        setContentView(root);
    }

    View barButton(int icon, View.OnClickListener l) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setPadding(dp(8), dp(8), dp(8), dp(8));
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_hovered}, round(TILE_HOVER, 18));
        sl.addState(new int[]{android.R.attr.state_pressed}, round(TILE_HOVER, 18));
        sl.addState(new int[]{}, round(Color.TRANSPARENT, 18));
        iv.setBackground(sl);
        iv.setOnClickListener(l);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        return iv;
    }

    View makeTile(Item it) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(tileBg(false));
        t.setFocusable(true);
        t.setClickable(true);

        ImageView icon = new ImageView(this);
        icon.setImageResource(it.icon);
        t.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        View spacer = new View(this);
        t.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1));

        TextView title = new TextView(this);
        title.setText(it.title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        t.addView(title);

        TextView sub = new TextView(this);
        sub.setText(it.sub);
        sub.setTextColor(TEXT_SUB);
        sub.setTextSize(11);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        t.addView(sub);

        t.setOnClickListener(v -> {
            if (selected != null) selected.setBackground(tileBg(false));
            selected = v;
            v.setBackground(tileBg(true));
            open(it);
        });
        return t;
    }

    StateListDrawable tileBg(boolean sel) {
        StateListDrawable sl = new StateListDrawable();
        int base = sel ? TILE_SELECTED : TILE;
        int hover = sel ? 0xFF2B85F5 : TILE_HOVER;
        sl.addState(new int[]{android.R.attr.state_pressed}, round(hover, 12));
        sl.addState(new int[]{android.R.attr.state_hovered}, round(hover, 12));
        sl.addState(new int[]{android.R.attr.state_focused}, round(hover, 12));
        sl.addState(new int[]{}, round(base, 12));
        return sl;
    }

    void layoutTiles(String q) {
        grid.removeAllViews();
        String s = q.trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            if (!s.isEmpty() && !(it.title + " " + it.sub).toLowerCase(Locale.ROOT).contains(s)) continue;
            View t = tiles.get(i);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = dp(96);
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            grid.addView(t, lp);
        }
    }

    // tries each settings action in order, falls back to toast
    void open(Item it) {
        for (String a : it.actions) {
            try {
                startActivity(new Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) { }
        }
        Toast.makeText(this, it.title + " isn't available on this headset", Toast.LENGTH_SHORT).show();
    }

    String storageSub() {
        try {
            StatFs st = new StatFs(Environment.getDataDirectory().getPath());
            double free = st.getAvailableBytes() / 1e9, total = st.getTotalBytes() / 1e9;
            return String.format(Locale.US, "%.2f GB free of %.2f GB", free, total);
        } catch (Exception e) {
            return "Manage storage";
        }
    }

    void buildItems() {
        String S = Settings.ACTION_SETTINGS;
        items.add(new Item("System", "Voice commands, power", R.drawable.ic_system, Settings.ACTION_DEVICE_INFO_SETTINGS, S));
        items.add(new Item("Wi-Fi", "Networks and connections", R.drawable.ic_wifi, Settings.ACTION_WIFI_SETTINGS, S));
        items.add(new Item("Guardian", "Boundary, passthrough", R.drawable.ic_guardian, "com.oculus.guardian.SETTINGS"));
        items.add(new Item("Personalisation", "Virtual environment", R.drawable.ic_edit, Settings.ACTION_DISPLAY_SETTINGS, S));
        items.add(new Item("Storage", storageSub(), R.drawable.ic_storage, Settings.ACTION_INTERNAL_STORAGE_SETTINGS, S));
        items.add(new Item("Apps", "App permissions", R.drawable.ic_apps, Settings.ACTION_APPLICATION_SETTINGS, S));
        items.add(new Item("Notifications", "Phone notifications, do not disturb", R.drawable.ic_bell, "android.settings.NOTIFICATION_SETTINGS", Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS, S));
        items.add(new Item("Accounts", "Add account, app sharing", R.drawable.ic_person, Settings.ACTION_SYNC_SETTINGS, S));
        items.add(new Item("Virtual workspace", "Virtual environment, desk in VR", R.drawable.ic_desktop, Settings.ACTION_DISPLAY_SETTINGS, S));
        items.add(new Item("Devices", "Bluetooth, keyboard, mouse", R.drawable.ic_keyboard, Settings.ACTION_BLUETOOTH_SETTINGS, S));
        items.add(new Item("Hands and controllers", "Hand tracking, controller options", R.drawable.ic_hand, Settings.ACTION_INPUT_METHOD_SETTINGS, S));
        items.add(new Item("Accessibility", "Colour correction, text size", R.drawable.ic_access, Settings.ACTION_ACCESSIBILITY_SETTINGS, S));
        items.add(new Item("Privacy", "Audience and visibility settings", R.drawable.ic_shield, Settings.ACTION_PRIVACY_SETTINGS, S));
        items.add(new Item("Security", "Unlock pattern for headset", R.drawable.ic_lock, Settings.ACTION_SECURITY_SETTINGS, S));
        items.add(new Item("Experimental", "Features in development", R.drawable.ic_flask, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, S));
        items.add(new Item("Account Center", "Connected experiences across apps", R.drawable.ic_people, Settings.ACTION_SYNC_SETTINGS, S));
    }
}
