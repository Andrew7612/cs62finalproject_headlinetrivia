import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class HeadlinesLogic {

    public static final int ROUNDS = 5;
    public static final int CHOICES = 4;
    public static final String PLAYED_FILE = "played.txt";
    public static final String SCORES_FILE = "scores.txt";

    public static final String[] CATEGORY_NAMES = {"U.S. Politics", "Science/Tech", "International", "Sports", "Entertainment", "Lifestyle"};

}

public static class GuessResult {
    public boolean guessIsInvalid = false;
    public boolean isCorrect = false;
    public boolean isGameOver = false;
    public String message = "";
}

private Main.Category category; 
private String modeName;
private boolean daily;
private Random rng;
private int round;
private boolean[] results;
private Headline real;
private ArrayList<Headline> options;

public HeadlinesLogic(){
    reset(null, false);
}

public void reset(Main.Category cat, boolean daily) {
    this.category = cat;
    this.daily = daily;
    round = 0;
    results = new boolean[ROUNDS];
    real = null;
    options = null;

    if (cat == null) { 
        modeName = "Random";
    } else {
        modeName = nameOf(cat);
    }

    if (daily) {
        String key = LocalDate.now().toString() + modeName;
        rng = new Random(key.hashCode());
    } else {
        rng = new Random();
    }
}

public static String nameOf(Main.Category cat) {
    Main.Category[] cats = Main.Category.values();
    for (int i = 0; i < cats.length; i++){
        if (cats[i] == cat)  {
            return CATEGORY_NAMES[i];
        }
    }
    return "Unknown";
}

public String getModeName() {return modeName; }
public int getRound() {return round; }
public Headline getReal() {return real; }
public ArrayList<Headline> getOptions() {return options; }

public static void addHeadline(Headline h) {
    Main.Category cat = h.getCategory();
    LocalDate date = h.getDate();

    if (!Main.byCategoryAndDate)
}