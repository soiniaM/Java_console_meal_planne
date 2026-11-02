
package recipeplanner.mealPlan.infrastructure.ai;

import recipeplanner.mealPlan.model.Recipe;

import java.time.LocalDate;
import java.util.Collection;

public class MealPlanPromptBuilder {

    public String buildPrompt(
            LocalDate startDate,
            LocalDate endDate,
            Collection<Recipe> recipes) {

        StringBuilder recipeList = new StringBuilder();

        for (Recipe recipe : recipes) {
            recipeList.append("""
                    {
                      "recipeId": %d,
                      "name": "%s",
                      "description": "%s",
                      "servings": %d
                    },
                    """.formatted(
                    recipe.getRecipeId(),
                    recipe.getName(),
                    recipe.getDescription(),
                    recipe.getService()
            ));
        }

        return """
                You are a meal planning assistant.

                Generate a meal plan using ONLY the recipes provided below.

                START DATE: %s
                END DATE: %s

                AVAILABLE RECIPES:
                [
                %s
                ]

                REQUIREMENTS:
                1. Generate breakfast, lunch and dinner for every date
                   from the start date through the end date, inclusive.
                2. Use only recipe IDs from the available recipes.
                3. Return exactly one meal for each date and meal type.
                4. Use ISO date format: yyyy-MM-dd.
                5. Meal types must be BREAKFAST, LUNCH or DINNER.
                6. Do not invent recipe IDs.
                7. Return JSON only, without Markdown or explanations.
                8. Do not generate mealPlanId; Java will assign it.

                REQUIRED JSON FORMAT:
                {
                  "mealPlans": [
                    {
                      "date": "2026-10-28",
                      "recipeId": 1,
                      "meal_type": "BREAKFAST"
                    }
                  ]
                }
                """.formatted(
                startDate,
                endDate,
                recipeList
        );
    }
}
