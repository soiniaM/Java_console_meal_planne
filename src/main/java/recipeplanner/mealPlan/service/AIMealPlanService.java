package recipeplanner.mealPlan.service;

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

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AIMealPlanService {
    private final OllamaClient ollamaClient;
    private final MealPlanPromptBuilder promptBuilder;
    private final AIResponseParser responseParser;
    private final AIMealPlanValidator validator;
    private final IMealPlanService mealPlanService;
    private final Set<Recipe> availableRecipes;

    public AIMealPlanService(OllamaClient ollamaClient, MealPlanPromptBuilder promptBuilder, AIResponseParser responseParser, AIMealPlanValidator validator, IMealPlanService mealPlanService) {
        this.ollamaClient = ollamaClient;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
        this.validator = validator;
        this.mealPlanService = mealPlanService;
        this.availableRecipes = AppData.recipes;
    }

    public List<MealPlan> generateMealPlan(
            LocalDate startDate,
            LocalDate endDate)
            throws IOException, InterruptedException {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Invalid meal plan date range."
            );
        }
        if (availableRecipes.isEmpty()) {
            throw new IllegalStateException(
                    "No recipes available for AI meal planning."
            );
        }

        // 1. Build the prompt
        String prompt = promptBuilder.buildPrompt(
                startDate,
                endDate,
                availableRecipes
        );
        // 2. Ask Ollama to generate the plan
        String answer = ollamaClient.generateResponse(prompt);

        // 3. Parse the JSON response
        AIMealPlanResponse response = responseParser.parse(answer);
        // 4. Validate the entire plan before saving anything
        validator.validate(
                response,
                startDate,
                endDate,
                availableRecipes
        );
        return convertAiItemsToMealPlanModel(response.getMealPlans());
    }

    private List<MealPlan> convertAiItemsToMealPlanModel(List<AIMealPlanItem> aiMealPlanItems) {

        // 5. Convert AI items to your existing MealPlan model
        List<MealPlan> generatedPlans = new ArrayList<>();

        for (AIMealPlanItem item : aiMealPlanItems) {
            MealType mealType = MealType.valueOf(
                    item.getMeal_type().toUpperCase()
            );

            MealPlan mealPlan = mealPlanService.save(
                    item.getDate(),
                    item.getRecipeId(),
                    mealType
            );

            generatedPlans.add(mealPlan);
        }
        return generatedPlans;
    }

}
