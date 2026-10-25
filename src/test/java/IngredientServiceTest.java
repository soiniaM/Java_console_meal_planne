import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.repository.IingredientRepository;
import recipeplanner.mealPlan.service.IngredientService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IngredientServiceTest {
    @Mock
    private IingredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    @Test
    void shouldSaveIngredient() {
        // Arrange
        Ingredient ingredient = new Ingredient(1,"Tomato", 2, "pieces");

        when(ingredientRepository.save(ingredient))
                .thenReturn(ingredient);

        // Act
        Ingredient result = ingredientService.save(ingredient);

        // Assert
        assertSame(ingredient, result);

        // Verify
        verify(ingredientRepository).save(ingredient);
    }

    @Test
    void shouldRemoveIngredientsByRecipeId() {
        // Arrange
        int recipeId = 1;

        // Act
        ingredientService.removeIngredientsByRecipeId(recipeId);

        // Assert / Verify
        verify(ingredientRepository)
                .removeIngredientsByRecipeId(recipeId);
    }
}
