package edu.fvtc.teams;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;

public class TeamDBHelper extends SQLiteOpenHelper {
    public static final String TAG = "TeamDBHelper";
    public static final String DATABASE_NAME = "teams.db";
    public static final int DATABASE_VERSION = 1;

    public static final String CREATE_TEAM_SQL =
            "create table tblTeam (_id integer primary key autoincrement, "
                    + "name text not null, "
                    + "city text not null, "
                    + "imgId integer not null, "
                    + "isFavorite bit, "
                    + "rating float, "
                    + "phone text not null, "
                    + "latitude float, "
                    + "longitude float)";

    public TeamDBHelper(@Nullable Context context,
                        @Nullable String name,
                        @Nullable SQLiteDatabase.CursorFactory factory,
                        int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        Log.d(TAG, "onCreate: " + CREATE_TEAM_SQL);
        sqLiteDatabase.execSQL(CREATE_TEAM_SQL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldversion, int newversion) {
        Log.d(TAG, "onUpgrade: from version " + oldversion + " to " + newversion);
        //sqLiteDatabase.execSQL("DROP TABLE IF EXISTS tblTeam;");
        //onCreate(sqLiteDatabase);
    }
}
