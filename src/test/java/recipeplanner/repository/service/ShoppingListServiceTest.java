package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.ShoppingListItem;
import recipeplanner.mealPlan.repository.IingredientRepository;
import recipeplanner.mealPlan.repository.IngredientRepository;
import recipeplanner.mealPlan.service.ShoppingListService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingListServiceTest {


    @Test
    void shouldCalculateShoppingListAndCombineMatchingIngredients() {

        // Arrange
        IingredientRepository repository =
                Mockito.mock(IingredientRepository.class);

        List<Ingredient> ingredients = List.of(
                ingredient(1, 1, "Milk", 2.0, "litres"),
                ingredient(2, 2, "Milk", 1.0, "litres"),
                ingredient(1, 3, "Eggs", 6.0, "pieces")
        );

        List<MealPlan> meals = List.of(
                meal(1),
                meal(2)
        );

        try (MockedStatic<IngredientRepository> mockedStatic =
                     Mockito.mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findAll()).thenReturn(ingredients);

            // Create service AFTER mocking getInstance()
            ShoppingListService shoppingListService =
                    new ShoppingListService();

            // Act
            List<ShoppingListItem> result =
                    shoppingListService.calculateShoppingList(meals);

            // Assert
            assertEquals(2, result.size());

            ShoppingListItem milk = result.stream()
                    .filter(item -> item.getName().equals("Milk"))
                    .findFirst()
                    .orElseThrow();

            assertEquals(3.0, milk.getRequiredQuantity(), 0.001);
            assertEquals("litres", milk.getUnit());

            verify(repository).findAll();
        }
    }

    @Test
    void shouldReturnEmptyShoppingListWhenNoMealsArePlanned() {
        IingredientRepository repository =
                Mockito.mock(IingredientRepository.class);

        // Arrange
        List<MealPlan> meals = List.of();

        try (MockedStatic<IngredientRepository> mockedStatic =
                     Mockito.mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

         //   when(repository.findAll()).thenReturn(ingredients);

            ShoppingListService shoppingListService =
                    new ShoppingListService();

            // Act
            List<ShoppingListItem> result =
                    shoppingListService.calculateShoppingList(meals);

            // Assert
            assertTrue(result.isEmpty());

            verify(repository).findAll();
        }
    }

    @Test
    void shouldNotDuplicateIngredientsWhenRecipeIsPlannedMoreThanOnce() {

        // Arrange
        IingredientRepository repository =
                Mockito.mock(IingredientRepository.class);

        List<Ingredient> ingredients = List.of(
               new Ingredient(1, "Milk", 2.0, "litres"),
                new Ingredient(2, "Eggs", 6.0, "pieces")
                );

        List<MealPlan> meals = List.of(
                meal(1),
                meal(1),
                meal(1)
        );

        try (MockedStatic<IngredientRepository> mockedStatic =
                     Mockito.mockStatic(IngredientRepository.class)) {

            mockedStatic.when(IngredientRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findAll()).thenReturn(ingredients);

            ShoppingListService service = new ShoppingListService();

            // Act
            List<ShoppingListItem> result =
                    service.calculateShoppingList(meals);

            // Assert
            assertEquals(1, result.size());

            assertEquals(2.0, result.get(0).getRequiredQuantity(), 0.001);
            assertEquals("Milk", result.get(0).getName());

            verify(repository).findAll();
        }
    }

    private Ingredient ingredient(
            int recipeId,
            int ingredientId,
            String name,
            double quantity,
            String unit) {

        Ingredient ingredient = mock(Ingredient.class);

        when(ingredient.getRecipeId()).thenReturn(recipeId);
//        when(ingredient.getIngredientId()).thenReturn(ingredientId);
        when(ingredient.getName()).thenReturn(name);
        when(ingredient.getQuantity()).thenReturn(quantity);
        when(ingredient.getUnit()).thenReturn(unit);

        return ingredient;
    }

    private MealPlan meal(int recipeId) {
        MealPlan meal = mock(MealPlan.class);
        when(meal.getRecipeId()).thenReturn(recipeId);
        return meal;
    }
}