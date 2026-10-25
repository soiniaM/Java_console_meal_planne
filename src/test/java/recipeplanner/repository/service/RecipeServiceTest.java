package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import recipeplanner.mealPlan.exceptions.RecipeAlreadyExistsException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.service.RecipeService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecipeServiceTest {

    @Mock
    private IRecipeRepository recipeRepository;

    @InjectMocks
    private RecipeService recipeService;

    @Test
    void shouldCreateRecipeSuccessfully(){

        //Arrange
        String name = "Pasta";
        String description = "Italian pasta";
        int service = 2;

        Recipe expectedRecipe = new Recipe(name, service, description);
        when(recipeRepository.save(any(Recipe.class)))
                .thenReturn(expectedRecipe);

        //Act
        Recipe actualRecipe =
                recipeService.createRecipe(name, description, service);

        //Assert
        assertNotNull(actualRecipe);
        assertEquals(name, actualRecipe.getName());
        assertEquals(description, actualRecipe.getDescription());
        assertEquals(service, actualRecipe.getService());
        verify(recipeRepository).save(any(Recipe.class));

    }

    @Test
    void shouldThrowExceptionWhenRecipeAlreadyExists(){

        //Arrange
        String name = "Pasta";
        String description = "Italian pasta";
        int service = 2;
        Recipe recipe = new Recipe(name,service,description);
        //Act
        when(recipeRepository.findByName(name)).thenReturn(Optional.of(recipe));
        assertThrows(RecipeAlreadyExistsException.class,
                () -> recipeService.createRecipe(name, description, service));
        //Assert
        verify(recipeRepository, never())
                .save(any(Recipe.class));
    }

    @Test
    void shouldDeleteRecipeWhenItExists() {
        int recipeId = 1;
        Recipe recipe = new Recipe("Pasta", 2, "Italian pasta");

        when(recipeRepository.findById(recipeId))
                .thenReturn(Optional.of(recipe));

        recipeService.delete(recipeId);

        verify(recipeRepository).delete(recipe);
    }

    @Test
    void shouldThrowExceptionWhenRecipeDoesNotExist() {
        int recipeId = 99;

        when(recipeRepository.findById(recipeId))
                .thenReturn(Optional.empty());

        assertThrows(
                RecipeNotFoundException.class,
                () -> recipeService.delete(recipeId)
        );

        verify(recipeRepository, never()).delete(any(Recipe.class));
    }

    @Test
    void shouldReturnRecipeWhenFoundByName() {
        // Arrange
        String name = "Pasta";
        Recipe recipe = new Recipe(name, 2, "Italian pasta");

        when(recipeRepository.findByName(name))
                .thenReturn(Optional.of(recipe));

        // Act
        Recipe result = recipeService.getRecipeByName(name);

        // Assert
        assertSame(recipe, result);
        verify(recipeRepository).findByName(name);
    }

    @Test
    void shouldThrowExceptionWhenRecipeNotFoundByName() {
        // Arrange
        String name = "Pasta";

        when(recipeRepository.findByName(name))
                .thenReturn(Optional.empty());

        // Act & Assert
        RecipeNotFoundException exception = assertThrows(
                RecipeNotFoundException.class,
                () -> recipeService.getRecipeByName(name)
        );

        assertEquals(
                "Recipe not found with Name: " + name,
                exception.getMessage()
        );
    }
}