package com.buildmycar.app.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.databinding.ItemTextBinding;

import java.util.Objects;

/** Un único texto que se desplaza con la lista, o nada si es null. */
public final class TextAdapter extends RecyclerView.Adapter<TextAdapter.Holder> {

    @Nullable
    private String text;

    public void setText(@Nullable String newText) {
        if (Objects.equals(text, newText)) {
            return;
        }
        boolean wasVisible = text != null;
        text = newText;
        if (!wasVisible) {
            notifyItemInserted(0);
        } else if (newText == null) {
            notifyItemRemoved(0);
        } else {
            notifyItemChanged(0);
        }
    }

    @Override
    public int getItemCount() {
        return text == null ? 0 : 1;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemTextBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false).text);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.view.setText(text);
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final TextView view;

        Holder(TextView view) {
            super(view);
            this.view = view;
        }
    }
}
