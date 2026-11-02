package recipeplanner.mealPlan.infrastructure.ai;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import recipeplanner.mealPlan.infrastructure.ai.dto.AIMealPlanResponse;

import java.io.IOException;

public class AIResponseParser {

    private final ObjectMapper objectMapper;

    public AIResponseParser() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        false
                );
    }

    public AIMealPlanResponse parse(String jsonResponse)
            throws IOException {

        AIMealPlanResponse response =
                objectMapper.readValue(
                        jsonResponse,
                        AIMealPlanResponse.class
                );

        if (response.getMealPlans() == null
                || response.getMealPlans().isEmpty()) {
            throw new IOException(
                    "AI returned an empty meal plan."
            );
        }

        return response;
    }
}