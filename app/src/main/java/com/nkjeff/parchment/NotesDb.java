package com.nkjeff.parchment;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class NotesDb extends SQLiteOpenHelper {
    public static class Note {
        public long id, updatedAt;
        public String title, body;
        Note(long i, String t, String b, long u) { id=i; title=t; body=b; updatedAt=u; }
    }
    public NotesDb(Context c) { super(c, "parchment.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE notes(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,body TEXT NOT NULL,updated_at INTEGER NOT NULL,deleted INTEGER NOT NULL DEFAULT 0)");
    }
    @Override public void onUpgrade(SQLiteDatabase d,int oldV,int newV) {}
    public synchronized List<Note> all() {
        ArrayList<Note> out=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,title,body,updated_at FROM notes WHERE deleted=0 ORDER BY updated_at DESC",null)) {
            while(c.moveToNext()) out.add(new Note(c.getLong(0),c.getString(1),c.getString(2),c.getLong(3)));
        }
        return out;
    }
    public synchronized void insert(String t,String b) {
        android.content.ContentValues v=new android.content.ContentValues();
        v.put("title",t); v.put("body",b); v.put("updated_at",System.currentTimeMillis()); v.put("deleted",0);
        getWritableDatabase().insert("notes",null,v);
    }
    public synchronized void update(long id,String t,String b) {
        android.content.ContentValues v=new android.content.ContentValues();
        v.put("title",t); v.put("body",b); v.put("updated_at",System.currentTimeMillis());
        getWritableDatabase().update("notes",v,"id=?",new String[]{String.valueOf(id)});
    }
    public synchronized void delete(long id) {
        android.content.ContentValues v=new android.content.ContentValues();
        v.put("deleted",1); v.put("updated_at",System.currentTimeMillis());
        getWritableDatabase().update("notes",v,"id=?",new String[]{String.valueOf(id)});
    }
}
