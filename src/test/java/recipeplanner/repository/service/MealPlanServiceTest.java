package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import recipeplanner.mealPlan.exceptions.MealNotFoundException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.MealPlanRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.service.MealPanService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MealPlanServiceTest {

    @Test
    void shouldSaveMealPlanWhenRecipeExists() {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        LocalDate date = LocalDate.of(2026, 11, 2);
        int recipeId = 1;
        MealType mealType = MealType.LUNCH;

        Recipe recipe = mock(Recipe.class);

        MealPlan expectedMeal =
                new MealPlan(date, recipeId, mealType);

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(recipeRepository.findById(recipeId))
                    .thenReturn(Optional.of(recipe));

            when(mealRepository.save(any(MealPlan.class)))
                    .thenReturn(expectedMeal);

            // Act
            MealPanService service = new MealPanService();

            MealPlan result =
                    service.save(date, recipeId, mealType);

            // Assert
            assertSame(expectedMeal, result);

            verify(recipeRepository).findById(recipeId);
            verify(mealRepository).save(any(MealPlan.class));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "10",
            "20",
            "30"
    })
    void shouldThrowRecipeNotFoundExceptionWhenRecipeDoesNotExist(
            int recipeId) {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(recipeRepository.findById(recipeId))
                    .thenReturn(Optional.empty());

            MealPanService service = new MealPanService();

            // Act & Assert
            assertThrows(
                    RecipeNotFoundException.class,
                    () -> service.save(
                            LocalDate.of(2026, 11, 2),
                            recipeId,
                            MealType.LUNCH
                    )
            );

            verify(recipeRepository).findById(recipeId);
            verify(mealRepository, never()).save(any(MealPlan.class));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "2026-11-02",
            "2026-11-03",
            "2026-11-04"
    })
    void shouldFindMealsBySingleDate(String dateValue) {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        LocalDate date = LocalDate.parse(dateValue);

        List<MealPlan> expectedMeals = List.of(
                new MealPlan(date, 1, MealType.LUNCH)
        );

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(mealRepository.findBySingleDate(date))
                    .thenReturn(expectedMeals);

            MealPanService service = new MealPanService();

            // Act
            List<MealPlan> result =
                    service.findBySingleDate(date);

            // Assert
            assertEquals(expectedMeals, result);
            verify(mealRepository).findBySingleDate(date);
        }
    }

    @Test
    void shouldFindMealsByDateInterval() {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        LocalDate startDate = LocalDate.of(2026, 11, 2);
        LocalDate endDate = LocalDate.of(2026, 11, 8);

        List<MealPlan> expectedMeals = List.of(
                new MealPlan(startDate, 1, MealType.LUNCH),
                new MealPlan(endDate, 2, MealType.DINNER)
        );

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(mealRepository.findByDatesInterval(startDate, endDate))
                    .thenReturn(expectedMeals);

            MealPanService service = new MealPanService();

            // Act
            List<MealPlan> result =
                    service.findByDatesInterval(startDate, endDate);

            // Assert
            assertEquals(expectedMeals, result);
            verify(mealRepository)
                    .findByDatesInterval(startDate, endDate);
        }
    }

    @Test
    void shouldDeleteMealPlanWhenItExists() {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        int mealPlanId = 1;

        MealPlan meal = new MealPlan(
                LocalDate.of(2026, 11, 2),
                1,
                MealType.LUNCH
        );

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(mealRepository.findById(mealPlanId))
                    .thenReturn(Optional.of(meal));

            MealPanService service = new MealPanService();

            // Act
            service.delete(mealPlanId);

            // Assert
            verify(mealRepository).findById(mealPlanId);
            verify(mealRepository).delete(meal);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "10",
            "20",
            "30"
    })
    void shouldThrowMealNotFoundExceptionWhenMealDoesNotExist(
            int mealPlanId) {

        // Arrange
        MealPlanRepository mealRepository =
                mock(MealPlanRepository.class);

        RecipeRepository recipeRepository =
                mock(RecipeRepository.class);

        try (MockedStatic<MealPlanRepository> mealStatic =
                     mockStatic(MealPlanRepository.class);
             MockedStatic<RecipeRepository> recipeStatic =
                     mockStatic(RecipeRepository.class)) {

            mealStatic.when(MealPlanRepository::getInstance)
                    .thenReturn(mealRepository);

            recipeStatic.when(RecipeRepository::getInstance)
                    .thenReturn(recipeRepository);

            when(mealRepository.findById(mealPlanId))
                    .thenReturn(Optional.empty());

            MealPanService service = new MealPanService();

            // Act & Assert
            assertThrows(
                    MealNotFoundException.class,
                    () -> service.delete(mealPlanId)
            );

            verify(mealRepository).findById(mealPlanId);
            verify(mealRepository, never()).delete(any(MealPlan.class));
        }
    }
}