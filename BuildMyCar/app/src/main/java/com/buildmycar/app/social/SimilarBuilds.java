package com.buildmycar.app.social;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;
import com.buildmycar.app.budget.BudgetTotals;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Row;

import java.util.List;

/** Builds de otros usuarios con el mismo coche. Hay más que los enviados si hasMore es true. */
public record SimilarBuilds(List<SimilarBuild> builds, boolean hasMore) {

    private static final int SHOWN_PARTS = 3;

    /** El presupuesto es null si el dueño no enseña los costes. */
    public record SimilarBuild(long id, String name, String model, int year, String username,
            @Nullable Long coverPhotoId, List<String> modifications, @Nullable BudgetTotals budget) {

        Row toRow(Context context) {
            return new Row(id, name, context.getString(R.string.similar_subtitle, model, year, username),
                    parts(context) + "\n" + costs(context), new Row.Cover(coverPhotoId, false, id));
        }

        private String parts(Context context) {
            if (modifications.isEmpty()) {
                return context.getString(R.string.similar_without_parts);
            }
            int rest = modifications.size() - SHOWN_PARTS;
            String shown = String.join(", ", modifications.subList(0, Math.min(SHOWN_PARTS, modifications.size())));
            return rest > 0 ? context.getString(R.string.similar_more_parts, shown, rest) : shown;
        }

        private String costs(Context context) {
            return budget == null ? context.getString(R.string.similar_costs_hidden)
                    : context.getString(R.string.similar_costs, Numbers.formatCost(budget.spentTotal()),
                            Numbers.formatCost(budget.plannedTotal()));
        }
    }
}
