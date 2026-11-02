package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import recipeplanner.mealPlan.exceptions.RecipeAlreadyExistsException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.service.RecipeService;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeServiceTest {

    @Test
    void shouldCreateRecipeWhenRecipeDoesNotAlreadyExist() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        String name = "Pancakes";
        String description = "Simple breakfast pancakes";
        int servings = 4;

        Recipe savedRecipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findByName(name))
                    .thenReturn(Optional.empty());

            when(repository.save(any(Recipe.class)))
                    .thenReturn(savedRecipe);

            RecipeService service = new RecipeService();

            // Act
            Recipe result =
                    service.createRecipe(name, description, servings);

            // Assert
            assertSame(savedRecipe, result);

            verify(repository).findByName(name);
            verify(repository).save(any(Recipe.class));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Pancakes",
            "Omelette",
            "Chicken Salad"
    })
    void shouldThrowExceptionWhenRecipeAlreadyExists(String name) {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        Recipe existingRecipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findByName(name))
                    .thenReturn(Optional.of(existingRecipe));

            RecipeService service = new RecipeService();

            // Act & Assert
            assertThrows(
                    RecipeAlreadyExistsException.class,
                    () -> service.createRecipe(
                            name,
                            "Recipe description",
                            4
                    )
            );

            verify(repository).findByName(name);
            verify(repository, never()).save(any(Recipe.class));
        }
    }

    @Test
    void shouldDeleteRecipeWhenRecipeExists() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        int recipeId = 1;
        Recipe recipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findById(recipeId))
                    .thenReturn(Optional.of(recipe));

            RecipeService service = new RecipeService();

            // Act
            service.delete(recipeId);

            // Assert
            verify(repository).findById(recipeId);
            verify(repository).delete(recipe);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "10",
            "20",
            "30"
    })
    void shouldThrowExceptionWhenDeletingNonExistingRecipe(
            int recipeId) {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findById(recipeId))
                    .thenReturn(Optional.empty());

            RecipeService service = new RecipeService();

            // Act & Assert
            assertThrows(
                    RecipeNotFoundException.class,
                    () -> service.delete(recipeId)
            );

            verify(repository).findById(recipeId);
            verify(repository, never()).delete(any(Recipe.class));
        }
    }

    @Test
    void shouldReturnRecipeWhenFoundByName() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        String name = "Pancakes";
        Recipe expectedRecipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findByName(name))
                    .thenReturn(Optional.of(expectedRecipe));

            RecipeService service = new RecipeService();

            // Act
            Recipe result = service.getRecipeByName(name);

            // Assert
            assertSame(expectedRecipe, result);
            verify(repository).findByName(name);
        }
    }

    @Test
    void shouldThrowExceptionWhenRecipeNameDoesNotExist() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        String name = "Unknown Recipe";

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findByName(name))
                    .thenReturn(Optional.empty());

            RecipeService service = new RecipeService();

            // Act & Assert
            assertThrows(
                    RecipeNotFoundException.class,
                    () -> service.getRecipeByName(name)
            );

            verify(repository).findByName(name);
        }
    }

    @Test
    void shouldReturnAllRecipes() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        Recipe recipe1 = mock(Recipe.class);
        Recipe recipe2 = mock(Recipe.class);

        Set<Recipe> expectedRecipes = Set.of(recipe1, recipe2);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findAll()).thenReturn(expectedRecipes);

            RecipeService service = new RecipeService();

            // Act
            Set<Recipe> result = service.findAll();

            // Assert
            assertEquals(expectedRecipes, result);
            assertEquals(2, result.size());

            verify(repository).findAll();
        }
    }

    @Test
    void shouldUpdateRecipe() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        Recipe recipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            RecipeService service = new RecipeService();

            // Act
            service.update(recipe);

            // Assert
            verify(repository).update(recipe);
        }
    }

    @Test
    void shouldReturnRecipeWhenFoundById() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        int recipeId = 1;
        Recipe expectedRecipe = mock(Recipe.class);

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findById(recipeId))
                    .thenReturn(Optional.of(expectedRecipe));

            RecipeService service = new RecipeService();

            // Act
            Optional<Recipe> result = service.findById(recipeId);

            // Assert
            assertTrue(result.isPresent());
            assertSame(expectedRecipe, result.get());

            verify(repository).findById(recipeId);
        }
    }

    @Test
    void shouldReturnEmptyWhenRecipeIdDoesNotExist() {

        // Arrange
        RecipeRepository repository = mock(RecipeRepository.class);

        int recipeId = 100;

        try (MockedStatic<RecipeRepository> mockedStatic =
                     mockStatic(RecipeRepository.class)) {

            mockedStatic.when(RecipeRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findById(recipeId))
                    .thenReturn(Optional.empty());

            RecipeService service = new RecipeService();

            // Act
            Optional<Recipe> result = service.findById(recipeId);

            // Assert
            assertTrue(result.isEmpty());

            verify(repository).findById(recipeId);
        }
    }
}
