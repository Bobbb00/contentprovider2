package pbb.syafaaliazmi.contentprovider;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

public class MainActivity extends AppCompatActivity
        implements LoaderManager.LoaderCallbacks<Cursor>,
        ContactCursorAdapter.OnItemActionListener {

    private static final int SQLITE_LOADER_ID = 1;
    private static final int PICK_IMAGE_REQUEST = 2;

    private ContactCursorAdapter mAdapter;
    private RecyclerView mRecyclerView;

    private String mSelectedImageUri = null;
    private long mContactIdToUpdate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Memastikan database terbuat
        new DatabaseHelper(this).getWritableDatabase().close();

        mRecyclerView = findViewById(R.id.recycler_view);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        mAdapter = new ContactCursorAdapter(this, this);
        mRecyclerView.setAdapter(mAdapter);

        Button btnCreate = findViewById(R.id.btn_create);
        btnCreate.setOnClickListener(v -> createContact());

        setupItemTouchHelper();

        LoaderManager.getInstance(this).initLoader(SQLITE_LOADER_ID, null, this);
    }

    // C - CREATE
    private void createContact() {
        mContactIdToUpdate = 0;
        mSelectedImageUri = null;
        showContactDialog(0, null, null, null);
    }

    // U - UPDATE
    @Override
    public void onUpdateClicked(long id) {
        Cursor cursor = getContactDataById(id);
        if (cursor != null && cursor.moveToFirst()) {
            String currentName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            String currentPhone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));
            String currentUri = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_URI));
            cursor.close();

            mContactIdToUpdate = id;
            mSelectedImageUri = currentUri;
            showContactDialog(id, currentName, currentPhone, currentUri);
        } else {
            Toast.makeText(this, "Gagal menemukan data kontak.", Toast.LENGTH_SHORT).show();
        }
    }

    // D - DELETE
    @Override
    public void onDeleteSwiped(long id) {
        Uri contactUri = MyContactProvider.CONTENT_URI.buildUpon().appendPath(String.valueOf(id)).build();
        getContentResolver().delete(contactUri, null, null);
        Toast.makeText(this, "Kontak Dihapus", Toast.LENGTH_SHORT).show();
    }

    private Cursor getContactDataById(long id) {
        Uri contactUri = MyContactProvider.CONTENT_URI.buildUpon().appendPath(String.valueOf(id)).build();
        String[] projection = {DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_PHONE, DatabaseHelper.COLUMN_IMAGE_URI};
        return getContentResolver().query(contactUri, projection, null, null, null);
    }

    // Membuka galeri untuk memilih gambar
    private void startImagePickIntent() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    // Dialog CREATE/UPDATE
    private void showContactDialog(long id, String currentName, String currentPhone, String currentUri) {
        final EditText inputName = new EditText(this);
        inputName.setHint("Nama Kontak");
        if (currentName != null) inputName.setText(currentName);

        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Nomor Telepon");
        if (currentPhone != null) inputPhone.setText(currentPhone);
        inputPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

        final TextView tvUriStatus = new TextView(this);
        // Menampilkan status gambar saat ini
        String uriStatus = mSelectedImageUri != null ? "Gambar: Dipilih (" + Uri.parse(mSelectedImageUri).getLastPathSegment() + ")" : "Gambar: Belum dipilih";
        tvUriStatus.setText(uriStatus);

        Button btnPick = new Button(this);
        btnPick.setText("Pilih/Ubah Gambar");
        btnPick.setOnClickListener(v -> startImagePickIntent());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.addView(inputName);
        layout.addView(inputPhone);
        layout.addView(tvUriStatus);
        layout.addView(btnPick);

        new AlertDialog.Builder(this)
                .setTitle(id == 0 ? "Tambah Kontak Baru" : "Ubah Kontak ID: " + id)
                .setView(layout)
                .setPositiveButton(id == 0 ? "Simpan" : "Simpan Perubahan", (dialog, which) -> {
                    String newName = inputName.getText().toString().trim();
                    String newPhone = inputPhone.getText().toString().trim();

                    if (!newName.isEmpty() && !newPhone.isEmpty()) {
                        ContentValues values = new ContentValues();
                        values.put(DatabaseHelper.COLUMN_NAME, newName);
                        values.put(DatabaseHelper.COLUMN_PHONE, newPhone);

                        // Logika penyimpanan URI
                        if (mSelectedImageUri != null) {
                            values.put(DatabaseHelper.COLUMN_IMAGE_URI, mSelectedImageUri);
                        } else if (currentUri != null && id != 0) {
                            // Pertahankan URI lama jika tidak ada URI baru dipilih saat update
                            values.put(DatabaseHelper.COLUMN_IMAGE_URI, currentUri);
                        } else {
                            values.put(DatabaseHelper.COLUMN_IMAGE_URI, (String) null);
                        }

                        if (id == 0) {
                            getContentResolver().insert(MyContactProvider.CONTENT_URI, values);
                        } else {
                            Uri contactUri = MyContactProvider.CONTENT_URI.buildUpon().appendPath(String.valueOf(id)).build();
                            getContentResolver().update(contactUri, values, null, null);
                        }

                        mSelectedImageUri = null;
                        mContactIdToUpdate = 0;
                        Toast.makeText(this, "Operasi berhasil!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Nama dan Nomor tidak boleh kosong.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", (dialog, which) -> {
                    mSelectedImageUri = null; // Reset state saat batal
                    mContactIdToUpdate = 0;
                })
                .show();
    }

    // Penanganan hasil dari pemilihan gambar
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();

            // ⭐ FIX: Ambil izin akses permanen (Persistable URI Permission)
            final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                // Memberikan izin baca agar gambar dapat dimuat kembali setelah aplikasi ditutup
                getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
            } catch (SecurityException e) {
                e.printStackTrace();
            }

            mSelectedImageUri = imageUri.toString();
            Toast.makeText(this, "Gambar dipilih! Klik Simpan untuk menyimpan URI ke kontak.", Toast.LENGTH_LONG).show();
        }

        // Memanggil kembali dialog setelah Intent selesai agar pengguna dapat menyimpan perubahan
        if (mContactIdToUpdate != 0) {
            onUpdateClicked(mContactIdToUpdate);
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            // Mode CREATE, panggil dialog baru
            showContactDialog(0, null, null, null);
        }
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        return new CursorLoader(this, MyContactProvider.CONTENT_URI, null, null, null, DatabaseHelper.COLUMN_NAME + " ASC");
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        mAdapter.swapCursor(data);
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {
        mAdapter.swapCursor(null);
    }

    private void setupItemTouchHelper() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                long id = mAdapter.getItemIdAtPosition(viewHolder.getAdapterPosition());
                onDeleteSwiped(id);
            }
        }).attachToRecyclerView(mRecyclerView);
    }
}