package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import recipeplanner.mealPlan.exceptions.MealNotFoundException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.MealPlanRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.service.MealPanService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MealPanServiceTest {

    @Mock
    MealPlanRepository mealPlanRepository;

    @Mock
    RecipeRepository recipeRepository;

    @InjectMocks
    MealPanService mealPanService;

    @Test
    void shouldCreateAndSaveMealPlan() {

        // Arrange
        LocalDate date = LocalDate.of(2026, 10, 26);
        int recipeId = 1;
        MealType mealType = MealType.LUNCH;
        Recipe recipe = new Recipe("Pasta", 2, "Italian pasta");
        MealPlan savedMealPlan = new MealPlan(date, recipeId, mealType);

        when(recipeRepository.findById(recipeId))
                .thenReturn(Optional.of(recipe));
        when(mealPlanRepository.save(any(MealPlan.class)))
                .thenReturn(savedMealPlan);

        // Act
        MealPlan result = mealPanService.save(date, recipeId, mealType);

        // Assert
        assertNotNull(result);
        assertEquals(date, result.getDate());
        assertEquals(recipeId, result.getRecipeId());
        assertEquals(mealType, result.getMealType());

        verify(mealPlanRepository).save(any(MealPlan.class));
    }

    @Test
    void shouldThrowExceptionWhenRecipeDoesNotExist() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 10, 26);
        int recipeId = 99;
        MealType mealType = MealType.LUNCH;

        when(recipeRepository.findById(recipeId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecipeNotFoundException.class,
                () -> mealPanService.save(date, recipeId, mealType)
        );
        // Verify the repository never saved a meal plan
        verify(mealPlanRepository, never()).save(any(MealPlan.class));
    }

    @Test
    void shouldReturnMealPlansWhenFindByForSingleDate() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 10, 26);

        List<MealPlan> mealPlans = List.of(
                new MealPlan(date, 1, MealType.BREAKFAST),
                new MealPlan(date, 2, MealType.LUNCH)
        );

        when(mealPlanRepository.findBySingleDate(date))
                .thenReturn(mealPlans);

        // Act
        List<MealPlan> result = mealPanService.findBySingleDate(date);

        // Assert
        assertEquals(mealPlans, result);

        // Verify
        verify(mealPlanRepository).findBySingleDate(date);
    }

    @Test
    void shouldReturnEmptyListWhenNoMealPlansExistForDate() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 10, 26);

        when(mealPlanRepository.findBySingleDate(date))
                .thenReturn(Collections.emptyList());

        // Act
        List<MealPlan> result = mealPanService.findBySingleDate(date);

        // Assert
        assertTrue(result.isEmpty());

        verify(mealPlanRepository).findBySingleDate(date);
    }

    @Test
    void shouldDeleteMealPlanWhenItExists() {
        // Arrange
        int mealPlanId = 1;
        MealPlan mealPlan = new MealPlan(
                LocalDate.of(2026, 10, 26),
                1,
                MealType.LUNCH
        );

        when(mealPlanRepository.findById(mealPlanId))
                .thenReturn(Optional.of(mealPlan));

        // Act
        mealPanService.delete(mealPlanId);

        // Assert
        verify(mealPlanRepository).findById(mealPlanId);
        verify(mealPlanRepository).delete(mealPlan);
    }

    @Test
    void shouldThrowExceptionWhenMealPlanDoesNotExist() {
        // Arrange
        int mealPlanId = 99;

        when(mealPlanRepository.findById(mealPlanId))
                .thenReturn(Optional.empty());

        // Act & Assert
        MealNotFoundException exception = assertThrows(
                MealNotFoundException.class,
                () -> mealPanService.delete(mealPlanId)
        );

        assertEquals(
                "Meal Plan not found with ID: " + mealPlanId,
                exception.getMessage()
        );

        // Verify deletion is never attempted
        verify(mealPlanRepository, never()).delete(any(MealPlan.class));
    }
}
