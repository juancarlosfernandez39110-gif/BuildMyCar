package com.buildmycar.app.budget;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemBudgetBinding;
import com.buildmycar.app.ui.Numbers;
import com.google.android.material.color.MaterialColors;

/** Tarjetas con las cifras de un presupuesto. */
public final class BudgetAdapter extends ListAdapter<BudgetAdapter.Card, BudgetAdapter.Holder> {

    /** Sin dibujo, icon es 0. */
    public record Card(String title, BudgetTotals totals, @DrawableRes int icon) {

        public Card(String title, BudgetTotals totals) {
            this(title, totals, 0);
        }
    }

    private static final DiffUtil.ItemCallback<Card> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Card before, @NonNull Card after) {
            return before.title().equals(after.title());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Card before, @NonNull Card after) {
            return before.equals(after);
        }
    };

    @Nullable
    private final Runnable onClick;

    /** Con onClick, las tarjetas invitan a abrir el detalle por categorías. */
    public BudgetAdapter(@Nullable Runnable onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Holder holder = new Holder(ItemBudgetBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        if (onClick != null) {
            holder.binding.getRoot().setOnClickListener(view -> onClick.run());
        }
        holder.binding.showDetail.setVisibility(onClick == null ? View.GONE : View.VISIBLE);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ItemBudgetBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();
        Card card = getItem(position);
        BudgetTotals totals = card.totals();
        binding.title.setText(card.title());
        binding.title.setCompoundDrawablesRelativeWithIntrinsicBounds(card.icon(), 0, 0, 0);
        binding.planned.setText(Numbers.formatCost(totals.plannedTotal()));
        binding.spent.setText(Numbers.formatCost(totals.spentTotal()));
        binding.margin.setText(Numbers.formatCost(totals.margin()));
        binding.margin.setTextColor(MaterialColors.getColor(binding.margin, totals.margin().signum() < 0
                ? androidx.appcompat.R.attr.colorError : com.google.android.material.R.attr.colorOnSurface));
        binding.remaining.setText(Numbers.formatCost(totals.remainingToBuy()));
        if (totals.usedPercent() == null) {
            binding.usedBar.setVisibility(View.GONE);
            binding.used.setText(R.string.budget_nothing_planned);
        } else {
            binding.usedBar.setVisibility(View.VISIBLE);
            // La barra se queda llena al pasar del 100 %; el texto dice cuánto.
            binding.usedBar.setPercent(totals.usedPercent().floatValue());
            binding.used.setText(context.getString(R.string.budget_used,
                    Numbers.formatPercent(totals.usedPercent())));
        }
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ItemBudgetBinding binding;

        Holder(ItemBudgetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
