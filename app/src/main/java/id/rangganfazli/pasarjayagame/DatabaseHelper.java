package id.rangganfazli.pasarjayagame;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "PasarJaya.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE leaderboard (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, score INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS leaderboard");
        onCreate(db);
    }

    public void addScore(String name, int score) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("score", score);
        db.insert("leaderboard", null, values);
    }

    public List<String> getTopScores() {
        List<String> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM leaderboard ORDER BY score DESC LIMIT 5", null);
        if (cursor.moveToFirst()) {
            do {
                scores.add(cursor.getString(1) + " : Rp " + cursor.getInt(2));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return scores;
    }

    public void clearLeaderboard() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM leaderboard");
        // Optional: Reset the auto-increment ID counter back to 1
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='leaderboard'");
        db.close();
    }

}