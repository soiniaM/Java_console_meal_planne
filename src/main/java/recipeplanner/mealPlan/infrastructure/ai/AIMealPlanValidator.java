
package recipeplanner.mealPlan.infrastructure.ai;

import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanItem;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanResponse;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class AIMealPlanValidator {

    public void validate(
            AIMealPlanResponse response,
            LocalDate startDate,
            LocalDate endDate,
            Set<Recipe> availableRecipes) {

        if (response == null || response.getMealPlans() == null) {
            throw new IllegalArgumentException(
                    "AI returned an invalid meal plan."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }

        Set<Integer> validRecipeIds = availableRecipes.stream()
                .map(Recipe::getRecipeId)
                .collect(Collectors.toSet());

        Set<String> seenMeals = new HashSet<>();

        for (AIMealPlanItem item : response.getMealPlans()) {

            if (item.getDate() == null) {
                throw new IllegalArgumentException(
                        "AI returned a meal without a date."
                );
            }

            if (item.getDate().isBefore(startDate)
                    || item.getDate().isAfter(endDate)) {
                throw new IllegalArgumentException(
                        "AI returned a date outside the requested range: "
                                + item.getDate()
                );
            }

            if (!validRecipeIds.contains(item.getRecipeId())) {
                throw new IllegalArgumentException(
                        "AI returned an unknown recipe ID: "
                                + item.getRecipeId()
                );
            }

            MealType mealType;

            try {
                mealType = MealType.valueOf(
                        item.getMeal_type().toUpperCase()
                );
            } catch (NullPointerException | IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "AI returned an invalid meal type: "
                                + item.getMeal_type()
                );
            }

            String key = item.getDate() + "|" + mealType;

            if (!seenMeals.add(key)) {
                throw new IllegalArgumentException(
                        "Duplicate meal for "
                                + item.getDate() + ": " + mealType
                );
            }
        }

        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {
            for (MealType mealType : MealType.values()) {
                String key = date + "|" + mealType;

                if (!seenMeals.contains(key)) {
                    throw new IllegalArgumentException(
                            "Missing " + mealType + " for " + date
                    );
                }
            }

            date = date.plusDays(1);
        }

        int expectedMeals =
                Math.toIntExact(
                        java.time.temporal.ChronoUnit.DAYS
                                .between(startDate, endDate) + 1
                ) * MealType.values().length;

        if (response.getMealPlans().size() != expectedMeals) {
            throw new IllegalArgumentException(
                    "Expected " + expectedMeals
                            + " meals but received "
                            + response.getMealPlans().size()
            );
        }
    }
}
