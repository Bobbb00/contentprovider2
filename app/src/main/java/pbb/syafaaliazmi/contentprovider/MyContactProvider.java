package pbb.syafaaliazmi.contentprovider;


import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.text.TextUtils;

public class MyContactProvider extends ContentProvider {

    private DatabaseHelper mDbHelper;

    private static final String AUTHORITY = "com.example.contactprovider";
    private static final String BASE_PATH = DatabaseHelper.TABLE_CONTACTS;
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + BASE_PATH);

    private static final int CONTACTS = 100;
    private static final int CONTACT_ID = 110;
    private static final UriMatcher sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        sUriMatcher.addURI(AUTHORITY, BASE_PATH, CONTACTS);
        sUriMatcher.addURI(AUTHORITY, BASE_PATH + "/#", CONTACT_ID);
    }

    @Override
    public boolean onCreate() {
        mDbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        int uriType = sUriMatcher.match(uri);
        SQLiteDatabase db = mDbHelper.getReadableDatabase();
        Cursor cursor;

        switch (uriType) {
            case CONTACTS:
                cursor = db.query(DatabaseHelper.TABLE_CONTACTS, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case CONTACT_ID:
                String id = uri.getLastPathSegment();
                String selectionId = DatabaseHelper.COLUMN_ID + "=" + id;
                if (!TextUtils.isEmpty(selection)) {
                    selectionId += " AND " + selection;
                }
                cursor = db.query(DatabaseHelper.TABLE_CONTACTS, projection, selectionId, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        int uriType = sUriMatcher.match(uri);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        long id = 0;

        if (uriType == CONTACTS) {
            id = db.insert(DatabaseHelper.TABLE_CONTACTS, null, values);
        } else {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        getContext().getContentResolver().notifyChange(uri, null);
        return Uri.parse(BASE_PATH + "/" + id);
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        int uriType = sUriMatcher.match(uri);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        int rowsUpdated = 0;

        // Logika update serupa dengan query dan delete
        if (uriType == CONTACTS) {
            rowsUpdated = db.update(DatabaseHelper.TABLE_CONTACTS, values, selection, selectionArgs);
        } else if (uriType == CONTACT_ID) {
            String id = uri.getLastPathSegment();
            String selectionId = DatabaseHelper.COLUMN_ID + "=" + id;
            if (!TextUtils.isEmpty(selection)) {
                selectionId += " AND " + selection;
            }
            rowsUpdated = db.update(DatabaseHelper.TABLE_CONTACTS, values, selectionId, selectionArgs);
        } else {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsUpdated > 0) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        int uriType = sUriMatcher.match(uri);
        SQLiteDatabase db = mDbHelper.getWritableDatabase();
        int rowsDeleted = 0;

        // Logika delete serupa dengan update
        if (uriType == CONTACTS) {
            rowsDeleted = db.delete(DatabaseHelper.TABLE_CONTACTS, selection, selectionArgs);
        } else if (uriType == CONTACT_ID) {
            String id = uri.getLastPathSegment();
            String selectionId = DatabaseHelper.COLUMN_ID + "=" + id;
            if (!TextUtils.isEmpty(selection)) {
                selectionId += " AND " + selection;
            }
            rowsDeleted = db.delete(DatabaseHelper.TABLE_CONTACTS, selectionId, selectionArgs);
        } else {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsDeleted > 0) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) { return null; }
}