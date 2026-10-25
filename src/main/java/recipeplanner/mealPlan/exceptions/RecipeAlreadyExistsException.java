package recipeplanner.mealPlan.exceptions;

public class RecipeAlreadyExistsException extends  RuntimeException{
    public RecipeAlreadyExistsException(String message){
        super(message);
    }
}