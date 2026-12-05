package com.nkjeff.parchment;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private NotesDb db;
    private LinearLayout list;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR ^ View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        db = new NotesDb(this);
        buildUi();
        refresh();
        requestBluetoothPermission();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 16);
        root.setBackgroundColor(Color.BLACK);
        setContentView(root);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button add = button("＋");
        add.setOnClickListener(v -> edit(null));
        Button sync = button("同步");
        sync.setOnClickListener(v -> startBluetoothSync());
        actions.addView(add, new LinearLayout.LayoutParams(0, 52, 1));
        actions.addView(sync, new LinearLayout.LayoutParams(0, 52, 1));
        root.addView(actions);

        status = new TextView(this);
        status.setTextColor(Color.GRAY);
        status.setTextSize(12);
        status.setPadding(2, 12, 2, 12);
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.BLACK));
        return b;
    }

    private void refresh() {
        list.removeAllViews();
        List<NotesDb.Note> notes = db.all();
        status.setText(notes.size() + " 条笔记");
        for (NotesDb.Note n : notes) {
            TextView item = new TextView(this);
            item.setText(n.title + (n.body.isEmpty() ? "" : "\n" + n.body));
            item.setTextColor(Color.WHITE);
            item.setTextSize(16);
            item.setPadding(4, 18, 4, 18);
            item.setOnClickListener(v -> edit(n));
            item.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setItems(new String[]{"编辑", "删除"}, (d, which) -> {
                    if (which == 0) edit(n);
                    else new AlertDialog.Builder(this).setMessage("删除这条笔记？")
                        .setNegativeButton("取消", null).setPositiveButton("删除", (x, y) -> { db.delete(n.id); refresh(); }).show();
                }).show();
                return true;
            });
            list.addView(item);
        }
    }

    private void edit(NotesDb.Note note) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(20, 8, 20, 0);
        EditText title = new EditText(this);
        title.setSingleLine(true);
        title.setHint("标题");
        title.setTextColor(Color.WHITE);
        title.setHintTextColor(Color.GRAY);
        EditText body = new EditText(this);
        body.setHint("写点什么");
        body.setTextColor(Color.WHITE);
        body.setHintTextColor(Color.GRAY);
        body.setGravity(Gravity.TOP);
        body.setMinLines(6);
        if (note != null) { title.setText(note.title); body.setText(note.body); }
        box.addView(title);
        box.addView(body);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(box)
            .setNegativeButton("取消", null).setPositiveButton("保存", null).create();
        dialog.setOnShowListener(v -> dialog.getButton(-1).setOnClickListener(w -> {
            String t = title.getText().toString().trim();
            if (t.isEmpty()) { title.setError("标题不能为空"); return; }
            if (note == null) db.insert(t, body.getText().toString());
            else db.update(note.id, t, body.getText().toString());
            dialog.dismiss();
            refresh();
        }));
        dialog.show();
    }

    private void requestBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN}, 100);
    }

    private void startBluetoothSync() {
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestBluetoothPermission();
            status.setText("请授予蓝牙权限后重试");
            return;
        }
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) { status.setText("设备不支持蓝牙"); return; }
        if (!adapter.isEnabled()) { status.setText("请先开启蓝牙"); return; }
        status.setText("蓝牙同步模块正在接入；当前版本尚未开放设备配对与传输");
    }
}
