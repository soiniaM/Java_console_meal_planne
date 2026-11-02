package recipeplanner.repository.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.ai.AIMealPlanValidator;
import recipeplanner.mealPlan.infrastructure.ai.AIResponseParser;
import recipeplanner.mealPlan.infrastructure.ai.MealPlanPromptBuilder;
import recipeplanner.mealPlan.infrastructure.ai.OllamaClient;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanItem;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanResponse;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.service.AIMealPlanService;
import recipeplanner.mealPlan.service.IMealPlanService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AIMealPlanServiceTest {

    @Mock
    private OllamaClient ollamaClient;

    @Mock
    private MealPlanPromptBuilder promptBuilder;

    @Mock
    private AIResponseParser responseParser;

    @Mock
    private AIMealPlanValidator validator;

    @Mock
    private IMealPlanService mealPlanService;

    @Mock
    private Recipe recipe;

    @Mock
    private AIMealPlanResponse aiResponse;

    @Mock
    private AIMealPlanItem aiMealPlanItem;

    private AIMealPlanService aiMealPlanService;

    private Set<Recipe> originalRecipes;

    private final LocalDate startDate = LocalDate.of(2026, 11, 2);
    private final LocalDate endDate = LocalDate.of(2026, 11, 3);

    @BeforeEach
    void setUp() {
        // Preserve the application's existing recipes.
        originalRecipes = Set.copyOf(AppData.recipes);

        // Add a recipe so the service can generate a meal plan.
        AppData.recipes.clear();
        AppData.recipes.add(recipe);

        // Create the service AFTER populating AppData.recipes.
        aiMealPlanService = new AIMealPlanService(
                ollamaClient,
                promptBuilder,
                responseParser,
                validator,
                mealPlanService
        );
    }

    @AfterEach
    void tearDown() {
        // Restore the original application data.
        AppData.recipes.clear();
        AppData.recipes.addAll(originalRecipes);
    }

    @Test
    void shouldThrowExceptionWhenStartDateIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> aiMealPlanService.generateMealPlan(null, endDate)
        );

        verifyNoInteractions(
                promptBuilder,
                ollamaClient,
                responseParser,
                validator,
                mealPlanService
        );
    }

    @Test
    void shouldThrowExceptionWhenEndDateIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> aiMealPlanService.generateMealPlan(startDate, null)
        );

        verifyNoInteractions(
                promptBuilder,
                ollamaClient,
                responseParser,
                validator,
                mealPlanService
        );
    }

    @Test
    void shouldThrowExceptionWhenStartDateIsAfterEndDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> aiMealPlanService.generateMealPlan(
                        endDate,
                        startDate
                )
        );

        verifyNoInteractions(
                promptBuilder,
                ollamaClient,
                responseParser,
                validator,
                mealPlanService
        );
    }

    @Test
    void shouldThrowExceptionWhenNoRecipesAreAvailable() {

        AppData.recipes.clear();

        // Create a new service after clearing the recipes.
        aiMealPlanService = new AIMealPlanService(
                ollamaClient,
                promptBuilder,
                responseParser,
                validator,
                mealPlanService
        );

        assertThrows(
                IllegalStateException.class,
                () -> aiMealPlanService.generateMealPlan(
                        startDate,
                        endDate
                )
        );

        verifyNoInteractions(
                promptBuilder,
                ollamaClient,
                responseParser,
                validator,
                mealPlanService
        );
    }

    @Test
    void shouldGenerateMealPlanSuccessfully()
            throws IOException, InterruptedException {

        String prompt = "Generate a meal plan";
        String aiAnswer = "{\"mealPlans\": []}";

        MealPlan expectedMealPlan = mock(MealPlan.class);

        when(promptBuilder.buildPrompt(
                startDate,
                endDate,
                AppData.recipes
        )).thenReturn(prompt);

        when(ollamaClient.generateResponse(prompt))
                .thenReturn(aiAnswer);

        when(responseParser.parse(aiAnswer))
                .thenReturn(aiResponse);

        when(aiResponse.getMealPlans())
                .thenReturn(List.of(aiMealPlanItem));

        when(aiMealPlanItem.getDate())
                .thenReturn(startDate);

        when(aiMealPlanItem.getRecipeId())
                .thenReturn(1);

        when(aiMealPlanItem.getMeal_type())
                .thenReturn("BREAKFAST");

        when(mealPlanService.save(
                startDate,
                1,
                MealType.BREAKFAST
        )).thenReturn(expectedMealPlan);

        List<MealPlan> result =
                aiMealPlanService.generateMealPlan(startDate, endDate);

        assertEquals(1, result.size());
        assertSame(expectedMealPlan, result.get(0));

        verify(promptBuilder).buildPrompt(
                startDate,
                endDate,
                AppData.recipes
        );

        verify(ollamaClient).generateResponse(prompt);
        verify(responseParser).parse(aiAnswer);

        verify(validator).validate(
                aiResponse,
                startDate,
                endDate,
                AppData.recipes
        );

        verify(mealPlanService).save(
                startDate,
                1,
                MealType.BREAKFAST
        );
    }

    @Test
    void shouldGenerateMultipleMealPlans()
            throws IOException, InterruptedException {

        AIMealPlanItem breakfast = mock(AIMealPlanItem.class);
        AIMealPlanItem lunch = mock(AIMealPlanItem.class);

        MealPlan breakfastPlan = mock(MealPlan.class);
        MealPlan lunchPlan = mock(MealPlan.class);

        LocalDate secondDate = startDate.plusDays(1);

        when(promptBuilder.buildPrompt(
                startDate,
                endDate,
                AppData.recipes
        )).thenReturn("prompt");

        when(ollamaClient.generateResponse("prompt"))
                .thenReturn("AI response");

        when(responseParser.parse("AI response"))
                .thenReturn(aiResponse);

        when(aiResponse.getMealPlans())
                .thenReturn(List.of(breakfast, lunch));

        when(breakfast.getDate()).thenReturn(startDate);
        when(breakfast.getRecipeId()).thenReturn(1);
        when(breakfast.getMeal_type()).thenReturn("BREAKFAST");

        when(lunch.getDate()).thenReturn(secondDate);
        when(lunch.getRecipeId()).thenReturn(2);
        when(lunch.getMeal_type()).thenReturn("LUNCH");

        when(mealPlanService.save(
                startDate, 1, MealType.BREAKFAST
        )).thenReturn(breakfastPlan);

        when(mealPlanService.save(
                secondDate, 2, MealType.LUNCH
        )).thenReturn(lunchPlan);

        List<MealPlan> result =
                aiMealPlanService.generateMealPlan(startDate, endDate);

        assertEquals(2, result.size());
        assertSame(breakfastPlan, result.get(0));
        assertSame(lunchPlan, result.get(1));

        verify(mealPlanService).save(
                startDate, 1, MealType.BREAKFAST
        );

        verify(mealPlanService).save(
                secondDate, 2, MealType.LUNCH
        );
    }

    @Test
    void shouldNotSaveMealPlansWhenValidationFails()
            throws IOException, InterruptedException {

        when(promptBuilder.buildPrompt(
                startDate,
                endDate,
                AppData.recipes
        )).thenReturn("prompt");

        when(ollamaClient.generateResponse("prompt"))
                .thenReturn("invalid AI response");

        when(responseParser.parse("invalid AI response"))
                .thenReturn(aiResponse);

        doThrow(new IllegalArgumentException("Invalid AI meal plan"))
                .when(validator)
                .validate(
                        aiResponse,
                        startDate,
                        endDate,
                        AppData.recipes
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> aiMealPlanService.generateMealPlan(
                        startDate,
                        endDate
                )
        );

        verify(validator).validate(
                aiResponse,
                startDate,
                endDate,
                AppData.recipes
        );

        verifyNoInteractions(mealPlanService);
    }

    @Test
    void shouldReturnEmptyListWhenAiResponseContainsNoMealPlans()
            throws IOException, InterruptedException {

        when(promptBuilder.buildPrompt(
                startDate,
                endDate,
                AppData.recipes
        )).thenReturn("prompt");

        when(ollamaClient.generateResponse("prompt"))
                .thenReturn("AI response");

        when(responseParser.parse("AI response"))
                .thenReturn(aiResponse);

        when(aiResponse.getMealPlans())
                .thenReturn(List.of());

        List<MealPlan> result =
                aiMealPlanService.generateMealPlan(startDate, endDate);

        assertTrue(result.isEmpty());

        verify(validator).validate(
                aiResponse,
                startDate,
                endDate,
                AppData.recipes
        );

        verifyNoInteractions(mealPlanService);
    }
}