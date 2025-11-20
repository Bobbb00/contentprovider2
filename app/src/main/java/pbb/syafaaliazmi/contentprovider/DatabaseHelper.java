package pbb.syafaaliazmi.contentprovider;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ContactDB.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CONTACTS = "contacts";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_IMAGE_URI = "image_uri"; // KOLOM URI

    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_CONTACTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_NAME + " TEXT NOT NULL," +
                    COLUMN_PHONE + " TEXT," +
                    COLUMN_IMAGE_URI + " TEXT);"; // TAMBAH KOLOM URI

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
        insertDummyData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }

    private void insertDummyData(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, "Agus Teknisi");
        values.put(COLUMN_PHONE, "0812-1111-2222");
        values.put(COLUMN_IMAGE_URI, (String) null);
        db.insert(TABLE_CONTACTS, null, values);

        values.clear();
        values.put(COLUMN_NAME, "Budi Manager");
        values.put(COLUMN_PHONE, "0813-3333-4444");
        values.put(COLUMN_IMAGE_URI, (String) null);
        db.insert(TABLE_CONTACTS, null, values);
    }
}