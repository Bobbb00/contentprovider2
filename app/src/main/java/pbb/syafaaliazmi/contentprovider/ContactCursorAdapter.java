package pbb.syafaaliazmi.contentprovider;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

public class ContactCursorAdapter extends RecyclerView.Adapter<ContactCursorAdapter.ContactViewHolder> {

    private Cursor mCursor;
    private final Context mContext;

    public interface OnItemActionListener {
        void onUpdateClicked(long id);
        void onDeleteSwiped(long id);
    }
    private final OnItemActionListener mListener;

    public ContactCursorAdapter(Context context, OnItemActionListener listener) {
        this.mContext = context;
        this.mListener = listener;
    }

    public void swapCursor(Cursor newCursor) {
        if (mCursor != newCursor) {
            mCursor = newCursor;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.contact_list_item, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        if (mCursor == null || !mCursor.moveToPosition(position)) {
            return;
        }

        long id = mCursor.getLong(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String name = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
        String phone = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE));
        String imageUriString = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_URI));

        holder.textName.setText(name);
        holder.textPhone.setText(phone);
        holder.itemView.setTag(id);

        // LOGIKA GAMBAR: Memuat dari URI menggunakan Glide
        if (imageUriString != null && !imageUriString.isEmpty()) {
            Uri imageUri = Uri.parse(imageUriString);
            Glide.with(mContext)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
        }

        holder.itemView.setOnClickListener(v -> {
            mListener.onUpdateClicked(id);
        });
    }

    @Override
    public int getItemCount() {
        return mCursor == null ? 0 : mCursor.getCount();
    }

    public long getItemIdAtPosition(int position) {
        if (mCursor != null && mCursor.moveToPosition(position)) {
            return mCursor.getLong(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        }
        return RecyclerView.NO_ID;
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textPhone;
        final ImageView imageView;

        ContactViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text1);
            textPhone = itemView.findViewById(R.id.text2);
            imageView = itemView.findViewById(R.id.contact_image);
        }
    }
}