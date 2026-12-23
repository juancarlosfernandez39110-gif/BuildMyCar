package com.buildmycar.app.power;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ItemPowerBinding;
import com.buildmycar.app.ui.Numbers;
import com.google.android.material.color.MaterialColors;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.LongConsumer;

/** Tarjetas con los CV ganados y lo que costó cada uno. */
final class PowerAdapter extends ListAdapter<PowerAdapter.Card, PowerAdapter.Holder> {

    /** El total no tiene id: no se puede abrir. */
    record Card(@Nullable Long id, String title, @Nullable String origin, boolean best, PowerPerEuro result,
            boolean hasParts) {
    }

    private static final DiffUtil.ItemCallback<Card> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Card before, @NonNull Card after) {
            return Objects.equals(before.id(), after.id());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Card before, @NonNull Card after) {
            return before.equals(after);
        }
    };

    private final LongConsumer onClick;

    PowerAdapter(LongConsumer onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemPowerBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ItemPowerBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();
        Card card = getItem(position);
        PowerPerEuro result = card.result();
        binding.best.setVisibility(visibleIf(card.best()));
        binding.title.setText(card.title());
        binding.origin.setText(card.origin());
        binding.origin.setVisibility(visibleIf(card.origin() != null));
        binding.change.setText(context.getString(R.string.power_change,
                PowerText.format(context, result.powerBefore()), result.powerAfter() == null
                        ? context.getString(R.string.power_unknown)
                        : PowerText.format(context, result.powerAfter())));
        showGain(binding, result.gain());

        boolean complete = result.costPerHp() != null;
        binding.ratios.setVisibility(visibleIf(complete));
        binding.missing.setVisibility(visibleIf(!complete));
        if (complete) {
            binding.per100Euros.setText(PowerText.format(context, result.hpPer100Euros()));
            binding.costPerHp.setText(Numbers.formatCost(result.costPerHp()));
            binding.cost.setText(Numbers.formatCost(result.cost()));
        } else {
            binding.missing.setText(result.missingReason(card.hasParts()));
        }

        binding.getRoot().setOnClickListener(card.id() == null ? null : view -> onClick.accept(card.id()));
        binding.getRoot().setClickable(card.id() != null);
    }

    private static void showGain(ItemPowerBinding binding, @Nullable BigDecimal gain) {
        binding.gain.setVisibility(visibleIf(gain != null));
        if (gain != null) {
            String text = PowerText.format(binding.getRoot().getContext(), gain);
            binding.gain.setText(gain.signum() > 0 ? "+" + text : text);
            binding.gain.setTextColor(MaterialColors.getColor(binding.gain, gain.signum() < 0
                    ? androidx.appcompat.R.attr.colorError : androidx.appcompat.R.attr.colorPrimary));
        }
    }

    private static int visibleIf(boolean visible) {
        return visible ? View.VISIBLE : View.GONE;
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ItemPowerBinding binding;

        Holder(ItemPowerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
