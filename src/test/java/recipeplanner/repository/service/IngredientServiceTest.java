package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.repository.IngredientRepository;
import recipeplanner.mealPlan.service.IngredientService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IngredientServiceTest {

    @Test
    void shouldSaveIngredient() {

        // Arrange
        IngredientRepository repository =
                mock(IngredientRepository.class);

        Ingredient ingredient = mock(Ingredient.class);

        try (MockedStatic<IngredientRepository> mockedStatic =
                     mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

            when(repository.save(ingredient))
                    .thenReturn(ingredient);

            IngredientService service = new IngredientService();

            // Act
            Ingredient result = service.save(ingredient);

            // Assert
            assertSame(ingredient, result);

            verify(repository).save(ingredient);
        }
    }

    @Test
    void shouldRemoveIngredientsByRecipeId() {

        // Arrange
        IngredientRepository repository =
                mock(IngredientRepository.class);

        int recipeId = 1;

        try (MockedStatic<IngredientRepository> mockedStatic =
                     mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

            IngredientService service = new IngredientService();

            // Act
            service.removeIngredientsByRecipeId(recipeId);

            // Assert
            verify(repository).removeIngredientsByRecipeId(recipeId);
        }
    }

    @Test
    void shouldFindIngredientsByRecipeId() {

        // Arrange
        IngredientRepository repository =
                mock(IngredientRepository.class);

        int recipeId = 1;

        List<Ingredient> expectedIngredients = List.of(
                mock(Ingredient.class),
                mock(Ingredient.class)
        );

        try (MockedStatic<IngredientRepository> mockedStatic =
                     mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findIngredientByRecipeId(recipeId))
                    .thenReturn(expectedIngredients);

            IngredientService service = new IngredientService();

            // Act
            List<Ingredient> result =
                    service.findIngredientByRecipeId(recipeId);

            // Assert
            assertEquals(expectedIngredients, result);
            assertEquals(2, result.size());

            verify(repository).findIngredientByRecipeId(recipeId);
        }
    }
}