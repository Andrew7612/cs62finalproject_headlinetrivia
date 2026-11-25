import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class Main {

    enum Category { US_POLITICS, SCIENCE_TECH, INTERNATIONAL, SPORTS, ENTERTAINMENT, LIFESTYLE }

    record Headline(String text, LocalDate date, Category category, boolean isReal, String source) {}

    // TODO: open the CSV, look at the first line, and set these to the right column numbers (start at 0)
    static final int HEADLINE_COL = 0, DATE_COL = 1, SECTION_COL = 2, URL_COL = 3;

    //those ones we need to do when we get the csv and stuff set and stuff so yeah 


    // TODO: print every section name in the CSV and fill this in by hand
    static final HashMap<String, Category> SECTION_TO_CATEGORY = new HashMap<>();
    static {
        SECTION_TO_CATEGORY.put("U.S.", Category.US_POLITICS);
        SECTION_TO_CATEGORY.put("Politics", Category.US_POLITICS);
        SECTION_TO_CATEGORY.put("Science", Category.SCIENCE_TECH);
        SECTION_TO_CATEGORY.put("Technology", Category.SCIENCE_TECH);
        SECTION_TO_CATEGORY.put("World", Category.INTERNATIONAL);
        SECTION_TO_CATEGORY.put("Sports", Category.SPORTS);
        SECTION_TO_CATEGORY.put("Arts", Category.ENTERTAINMENT);
        SECTION_TO_CATEGORY.put("Style", Category.LIFESTYLE);
        SECTION_TO_CATEGORY.put("Travel", Category.LIFESTYLE);
    }

    static final HashMap<Category, TreeMap<LocalDate, ArrayList<Headline>>> byCategoryAndDate = new HashMap<>();
    static final HashMap<Category, ArrayList<LocalDate>> datesByCategory = new HashMap<>();

   
}
