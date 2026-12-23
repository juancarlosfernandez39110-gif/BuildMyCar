package com.buildmycar.app.part;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityPartFormBinding;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.network.ApiResult;
import com.buildmycar.app.ui.ApiViewModel;
import com.buildmycar.app.ui.FormActivity;
import com.buildmycar.app.ui.Numbers;
import com.buildmycar.app.ui.Screens;
import com.google.android.material.snackbar.Snackbar;

import java.util.Map;
import java.util.stream.Stream;

/** Alta y edición de una pieza personal. */
public class PartFormActivity extends FormActivity<Part> {

    private ActivityPartFormBinding binding;
    private PartFormViewModel model;

    @Override
    protected void createScreen() {
        binding = ActivityPartFormBinding.inflate(getLayoutInflater());
        model = ApiViewModel.of(this, PartFormViewModel.class);
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("brand", binding.brandLayout, "name", binding.nameLayout, "category", binding.categoryLayout,
                        "price", binding.priceLayout, "url", binding.urlLayout),
                model, R.string.add_part, R.string.edit_part);
        acceptCosts(binding.price);
        binding.category.setSimpleItems(Stream.of(ModificationCategory.values())
                .map(category -> getString(category.label)).toArray(String[]::new));
        binding.category.setOnItemClickListener((parent, view, position, itemId) ->
                model.category = ModificationCategory.values()[position]);
        showCategory();

        if (isEditing()) {
            SaveWishViewModel wishes = ApiViewModel.of(this, SaveWishViewModel.class);
            wishes.saving.observe(this, result -> showSavedWish(wishes, result));
            binding.toolbar.inflateMenu(R.menu.part);
            binding.toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.save_wish) {
                    wishes.save(id());
                } else {
                    Screens.confirmDelete(this, R.string.delete_part_title, R.string.delete_part_message,
                            () -> model.delete(id()));
                }
                return true;
            });
        }
    }

    @Override
    protected void fill(Part part) {
        model.category = part.category();
        binding.brand.setText(part.brand());
        binding.name.setText(part.name());
        binding.price.setText(Numbers.costToEdit(part.price()));
        binding.url.setText(part.url());
        showCategory();
    }

    @Override
    protected Part read() {
        if (!checkCost(binding.price, binding.priceLayout)) {
            return null;
        }
        return new Part(text(binding.brand), text(binding.name), model.category,
                Numbers.parseCost(text(binding.price)), text(binding.url));
    }

    private void showSavedWish(SaveWishViewModel wishes, ApiResult<Void> result) {
        if (result.isSuccess()) {
            wishes.confirm(this);
        } else if (result.error() != null && !closedByServer(result.error())) {
            Snackbar.make(binding.content, result.error().message(this), Snackbar.LENGTH_INDEFINITE)
                    .setAction(R.string.retry, view -> wishes.retry())
                    .show();
        }
    }

    private void showCategory() {
        binding.category.setText(model.category == null ? "" : getString(model.category.label), false);
    }
}
