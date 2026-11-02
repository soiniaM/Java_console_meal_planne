package recipeplanner.repository.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import recipeplanner.mealPlan.infrastructure.ai.AIMealPlanValidator;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanItem;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanResponse;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AIMealPlanValidatorTest {

    private AIMealPlanValidator validator;
    private Set<Recipe> recipes;

    private final LocalDate startDate =
            LocalDate.of(2026, 10, 26);

    private final LocalDate endDate =
            LocalDate.of(2026, 11, 1);

    @BeforeEach
    void setUp() {
        validator = new AIMealPlanValidator();

        Recipe recipe1 = mock(Recipe.class);
        when(recipe1.getRecipeId()).thenReturn(1);

        Recipe recipe2 = mock(Recipe.class);
        when(recipe2.getRecipeId()).thenReturn(2);

        Recipe recipe3 = mock(Recipe.class);
        when(recipe3.getRecipeId()).thenReturn(3);

        recipes = Set.of(recipe1, recipe2, recipe3);
    }

    // Creates a valid plan: 7 days x 3 meals = 21 entries
    private AIMealPlanResponse createValidPlan() {
        List<AIMealPlanItem> meals = new ArrayList<>();

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            meals.add(createMeal(date, 1, "BREAKFAST"));
            meals.add(createMeal(date, 2, "LUNCH"));
            meals.add(createMeal(date, 3, "DINNER"));
        }

        AIMealPlanResponse response = new AIMealPlanResponse();
        response.setMealPlans(meals);

        return response;
    }

    private AIMealPlanItem createMeal(
            LocalDate date,
            int recipeId,
            String mealType) {

        AIMealPlanItem item = new AIMealPlanItem();
        item.setDate(date);
        item.setRecipeId(recipeId);
        item.setMeal_type(mealType);

        return item;
    }

    @Test
    void shouldAcceptValidWeeklyPlan() {
        AIMealPlanResponse response = createValidPlan();

        assertDoesNotThrow(() ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }

    @Test
    void shouldRejectMissingMeal() {
        AIMealPlanResponse response = createValidPlan();

        response.getMealPlans().remove(
                response.getMealPlans().size() - 1
        );

        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }

    @Test
    void shouldRejectUnknownRecipeId() {
        AIMealPlanResponse response = createValidPlan();

        response.getMealPlans().get(0).setRecipeId(999);

        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }

    @Test
    void shouldRejectDuplicateMealType() {
        AIMealPlanResponse response = createValidPlan();

        // Change lunch to breakfast on the first day
        response.getMealPlans().get(1)
                .setMeal_type("BREAKFAST");

        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }

    @Test
    void shouldRejectDateOutsideRequestedRange() {
        AIMealPlanResponse response = createValidPlan();

        response.getMealPlans().get(0)
                .setDate(startDate.minusDays(1));

        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }

    @Test
    void shouldRejectInvalidMealType() {
        AIMealPlanResponse response = createValidPlan();

        response.getMealPlans().get(0)
                .setMeal_type("SNACK");

        assertThrows(IllegalArgumentException.class, () ->
                validator.validate(
                        response, startDate, endDate, recipes
                )
        );
    }
}
