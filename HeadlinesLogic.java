import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class HeadlinesLogic {

    public static final int ROUNDS = 5;
    public static final int CHOICES = 4;
    public static final String PLAYED_FILE = "played.txt";
    public static final String SCORES_FILE = "scores.txt";

    public static final String[] CATEGORY_NAMES = {"U.S. Politics", "Science/Tech", "International", "Sports", "Entertainment", "Lifestyle"};



public static class GuessResult {
    public boolean guessIsInvalid = false;
    public boolean isCorrect = false;
    public boolean isGameOver = false;
    public String message = "";
}

private Category category; 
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

public void reset(Category cat, boolean daily) {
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

public static String nameOf(Category cat) {
    Category[] cats = Category.values();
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
    Category cat = h.getCategory();
    LocalDate date = LocalDate.of(h.getYear(), h.getMonth(), h.getDay());

    if (!Main.byCategoryAndDate.containsKey(cat)) {
        Main.byCategoryAndDate.put(cat, new HashMap<LocalDate, ArrayList<Headline>>());
    }
    HashMap<LocalDate, ArrayList<Headline>> datesMap = Main.byCategoryAndDate.get(cat);
    if (!datesMap.containsKey(date)) {
        datesMap.put(date, new ArrayList<Headline>());    
    }
    datesMap.get(date).add(h);

    if (!Main.datesByCategory.containsKey(cat)){
        Main.datesByCategory.put(cat, new ArrayList<LocalDate>());
    }
    ArrayList<LocalDate> dates = Main.datesByCategory.get(cat);
    if (!dates.contains(date)) {
        dates.add(date);
    }
}

public static void loadSampleData() {
    Category[] cats = Category.values();
    int[] days = { 19950314, 20081107, 20160720};

    for (int i = 0; i < cats.length; i++) {
        for (int d = 0; d < days.length; d++) {
            for (int n = 1; n <= 2; n++) {
                String text = "[sample " + CATEGORY_NAMES[i] + " headline " + days[d] + " #" + n + "]";
                addHeadline(new Headline(text, days[d], cats[i], true, "https://www.nytimes.com/"));

            }
        }
    }
}

public static boolean hasHeadlines(Category cat){
    return Main.datesByCategory.containsKey(cat) && Main.datesByCategory.get(cat).size() > 0;
}

public void newRound() {
    Category roundCat = category;
    if (category == null) {
        Category[] cats = Category.values();
        roundCat = cats[rng.nextInt(cats.length)];
        while (!hasHeadlines(roundCat)) {
            roundCat = cats[rng.nextInt(cats.length)];
        }
    }  

    real = pickRealHeadline(roundCat);
    options = generateFakes(real, CHOICES - 1, rng);
    options.add(real);
    shuffle(options);
}

private Headline pickRealHeadline(Category cat) {
    ArrayList<LocalDate> dates = Main.datesByCategory.get(cat);
    LocalDate date = dates.get(rng.nextInt(dates.size()));

    ArrayList<Headline> onThatDay = Main.byCategoryAndDate.get(cat).get(date);
    return onThatDay.get(rng.nextInt(onThatDay.size()));
}

// PLACEHOLDER until Andrew's generator is ready
private ArrayList<Headline> generateFakes(Headline real, int count, Random rng) {
    ArrayList<Headline> fakes = new ArrayList<Headline>();
    for (int i = 1; i <= count; i++) {
        fakes.add(new Headline("[placeholder fake " + i + "]", real.getDate(), real.getCategory(), false, "generated"));

    }
    return fakes;
}

private void shuffle(ArrayList<Headline> list) {
    for (int i = list.size() - 1; i > 0; i--) {
        int j = rng.nextInt(i + 1);
        Headline temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
public GuessResult checkGuess(String s) {
    GuessResult result = new GuessResult();

    int guess;
    try {
        guess = Integer.parseInt(s.trim());
    } catch (NumberFormatException e) {
        result.guessIsInvalid = true;
        result.message = "Type a number from 1 to " + CHOICES + ".";
        return result;
    }
    if (guess < 1 || guess > CHOICES) {
        result.guessIsInvalid = true;
        result.message = "Type a number from 1 to " + CHOICES + ".";
        return result;
    }

    result.isCorrect = options.get(guess - 1).isReal();
    results[round] = result.isCorrect;

    if (result.isCorrect) {
        result.message = "Correct!";
    } else {
        result.message = "Not quite.";
    }
    result.message += "\nReal headline (" + real.getMonth() + "/" + real.getDay() + "/" + real.getYear() 
        + "): " + real.getHeadline()
        + "\nRead it: " + real.getSource();

    round++;
    if (round == ROUNDS) {
        result.isGameOver = true;
        saveScore(getScore());
        if (daily) {
            markPlayed();
        }
    }
    return result;
}


public int getScore() {
    int score = 0;
    for (int i = 0; i < results.length; i++) {
        if (results[i]) {
            score++;
        }
    }
    return score;
}
}