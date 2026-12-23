package com.buildmycar.app.social;

import androidx.annotation.Nullable;

import com.buildmycar.app.budget.BudgetTotals;
import com.buildmycar.app.modification.ModificationCategory;
import com.buildmycar.app.modification.ModificationStatus;
import com.buildmycar.app.photo.Photo;

import java.math.BigDecimal;
import java.util.List;

/** Un build compartido. El presupuesto y los importes son null si el dueño no enseña los costes. */
public record Build(long id, String name, @Nullable String description, String username, boolean own, String brand,
        String model, int year, String engine, @Nullable Long coverPhotoId, @Nullable BudgetTotals budget,
        List<BuildModification> modifications, List<Photo> photos) {

    public record BuildModification(String name, ModificationCategory category, ModificationStatus status,
            int quantity, @Nullable BigDecimal plannedCost, @Nullable BigDecimal actualCost,
            @Nullable BigDecimal plannedTotal, @Nullable BigDecimal actualTotal) {
    }
}
