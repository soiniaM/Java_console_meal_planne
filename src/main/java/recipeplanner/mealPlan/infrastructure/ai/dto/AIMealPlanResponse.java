package recipeplanner.mealPlan.infrastructure.ai.dto;

import java.util.List;

public class AIMealPlanResponse {

    private List<AIMealPlanItem> mealPlans;

    public AIMealPlanResponse() {
    }

    public List<AIMealPlanItem> getMealPlans() {
        return mealPlans;
    }

    public void setMealPlans(List<AIMealPlanItem> mealPlans) {
        this.mealPlans = mealPlans;
    }
}