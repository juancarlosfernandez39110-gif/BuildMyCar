package com.buildmycar.app.ui;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import com.buildmycar.app.R;

import java.util.List;

/** Opciones de un campo en el que también se puede escribir algo que no esté entre ellas. */
public final class SuggestionAdapter extends ArrayAdapter<String> {

    private final List<String> options;
    private final Filter filter = new SuggestionFilter();

    public SuggestionAdapter(Context context, List<String> options) {
        super(context, R.layout.item_suggestion);
        this.options = List.copyOf(options);
        addAll(this.options);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return filter;
    }

    private final class SuggestionFilter extends Filter {

        @Override
        protected FilterResults performFiltering(CharSequence text) {
            List<String> found = Suggestions.matching(options, text == null ? "" : text.toString());
            FilterResults results = new FilterResults();
            results.values = found;
            results.count = found.size();
            return results;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence text, FilterResults results) {
            setNotifyOnChange(false);
            clear();
            if (results.values != null) {
                addAll((List<String>) results.values);
            }
            notifyDataSetChanged();
        }
    }
}
