package recipeplanner.mealPlan;

import recipeplanner.mealPlan.console.StartApp;
import recipeplanner.mealPlan.infrastructure.AppData;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        AppData.loadAllDataFromFile();
        new StartApp().getMainMenu();
    }

}