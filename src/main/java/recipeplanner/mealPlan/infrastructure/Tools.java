package recipeplanner.mealPlan.infrastructure;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Tools {

    public static List<String[]> readCsvFile(Path path) {
        List<String[]> fileContent = new ArrayList<>();

        if (Files.exists(path)) {
            try (Scanner scanner = new Scanner(path)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    fileContent.add(line.split(","));
                }
            } catch (IOException e) {
                throw new RuntimeException("Error reading CSV file", e);
            }
        }

        return fileContent;
    }

  //  public static String HOME = System.getProperty("user.home");


}
