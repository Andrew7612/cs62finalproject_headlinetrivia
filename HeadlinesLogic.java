import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * The rules of Headline Trivia: picks each round's real headline, adds fake ones,
 * checks guesses, keeps score, and saves daily-game and score history to text files.
 *
 * <p>One HeadlinesLogic object plays one game at a time; call {@link #reset} to start a new one.
 */
public class HeadlinesLogic {
    /** Rounds in one game. */
    public static final int ROUNDS = 5;
    /** Headlines shown each round (one real, the rest fake). */
    public static final int CHOICES = 4;
    /** File recording which daily games were already played ("mode,date" per line). */
    public static final String PLAYED_FILE = "played.txt";
    /** File holding how many games ended with each score, one count per line. */
    public static final String SCORES_FILE = "scores.txt";
    /** Display names of the categories, in the same order as {@link Category#values()}. */
    public static final String[] CATEGORY_NAMES = {"U.S. Politics", "Science/Tech", "International", "Sports", "Entertainment", "Lifestyle"};
/** What happened after one guess: whether it was valid, correct, and ended the game, plus a message to print. */
public static class GuessResult {
    /** True if the guess wasn't a number from 1 to the number of options. */
    public boolean guessIsInvalid = false;
    /** True if the player picked the real headline. */
    public boolean isCorrect = false;
    /** True if that was the last round. */
    public boolean isGameOver = false;
    /** Feedback to show the player. */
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

/** Creates a game set to Practice mode with random categories. */
public HeadlinesLogic(){
    reset(null, false);
}

/**
 * Starts a new game. Daily games seed the random number generator with today's date and
 * the mode name, so everyone gets the same puzzle that day; practice games are random.
 *
 * @param cat the category to play, or null for a random category each round
 * @param daily true for the daily game, false for practice
 */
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

/**
 * Gives a category's display name, e.g. "U.S. Politics" for US_POLITICS.
 *
 * @param cat the category
 * @return its display name, or "Unknown"
 */
public static String nameOf(Category cat) {
    Category[] cats = Category.values();
    for (int i = 0; i < cats.length; i++){
        if (cats[i] == cat)  {
            return CATEGORY_NAMES[i];
        }
    }
    return "Unknown";
}

/** @return the category name being played, or "Random" */
public String getModeName() {return modeName; }
/** @return how many rounds have been finished so far (0 to ROUNDS) */
public int getRound() {return round; }
/** @return the real headline in the current round */
public Headline getReal() {return real; }
/** @return the current round's headlines, in the order they are shown */
public ArrayList<Headline> getOptions() {return options; }

/**
 * Stores a real headline in Main.byCategoryAndDate and records its date in
 * Main.datesByCategory.
 *
 * @param h the headline to add
 */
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

/** Fills the data maps with placeholder headlines, used when data/headlines.txt is missing. */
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

/**
 * Checks whether a category has any headlines loaded.
 *
 * @param cat the category
 * @return true if at least one day in that category has a headline
 */
public static boolean hasHeadlines(Category cat){
    return Main.datesByCategory.containsKey(cat) && Main.datesByCategory.get(cat).size() > 0;
}

/**
 * Sets up the next round: picks the category (a random one in Random mode), a random day,
 * and a real headline from that day, then adds fake headlines and shuffles the options.
 */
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

/**
 * Picks a random real headline from a random day in a category.
 *
 * @param cat the category
 * @return the chosen headline
 */
private Headline pickRealHeadline(Category cat) {
    ArrayList<LocalDate> dates = Main.datesByCategory.get(cat);
    LocalDate date = dates.get(rng.nextInt(dates.size()));

    ArrayList<Headline> onThatDay = Main.byCategoryAndDate.get(cat).get(date);
    return onThatDay.get(rng.nextInt(onThatDay.size()));
}

/**
 * Makes fake headlines for this round using FakeHeadlineMaker, which istrained on
 * real headlines from the same category within one year of the real one.
 *
 * @param real the real headline for this round
 * @param count how many fakes to make
 * @param rng the random number generator to use
 * @return the fake headlines
 */
private ArrayList<Headline> generateFakes(Headline real, int count, Random rng) {
    Category cat = real.getCategory();


    // the real headline's date, and one year before and after it
    LocalDate realDate = LocalDate.of(real.getYear(), real.getMonth(), real.getDay());
    LocalDate from = realDate.minusYears(1); //date one year earlier
    LocalDate to = realDate.plusYears(1); //date one year later (this and the line before establishes the range)

    // collect every headline in this category from within that range
    ArrayList<Headline> training = new ArrayList<Headline>();
    for (LocalDate date : Main.datesByCategory.get(cat)) {
        if (!date.isBefore(from) && !date.isAfter(to)) {
            training.addAll(Main.byCategoryAndDate.get(cat).get(date));
        }
    }

    // learning from them and make the fake headlines
    FakeHeadlineMaker maker = new FakeHeadlineMaker(rng);
    maker.train(training);
    return maker.makeFakes(real, count);
}

/**
 * Shuffles a list in place (Fisher-Yates), using this game's random number generator
 * so daily games shuffle the same way for everyone.
 *
 * @param list the list to shuffle
 */
private void shuffle(ArrayList<Headline> list) {
    for (int i = list.size() - 1; i > 0; i--) {
        int j = rng.nextInt(i + 1);
        Headline temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
/**
 * Checks the player's guess for the current round. A valid guess is recorded and the game
 * moves to the next round; after the last round the score is saved (and a daily game is
 * marked as played).
 *
 * @param s what the player typed, e.g. "2"
 * @return the result, with a message showing the real headline, its date, and its link
 */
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


/** @return how many rounds the player has gotten right */
public int getScore() {
    int score = 0;
    for (int i = 0; i < results.length; i++) {
        if (results[i]) {
            score++;
        }
    }
    return score;
}
/**
 * Builds the text a player can share, e.g. "Headlines -Sports - 2026-12-13 - 3/5"
 * followed by one square per round: [0] for right and [X] for wrong.
 *
 * @return the share text
 */
public String getShareText(){
    StringBuilder squares = new StringBuilder();
    for (int i = 0; i < results.length; i++) {
        if (results[i]) {
            squares.append("[0]"); //right
        } else {
            squares.append("[X]");

        }
    }
    String when = "Practice";
    if (daily) {
        when = LocalDate.now().toString();
    }
    return "Headlines -" + modeName + " - " + when + " - " + getScore() + "/" + ROUNDS + "\n" + squares.toString();

}
/**
 * Reads the score history from scores.txt.
 *
 * @return an array where index s holds how many games ended with score s (all 0 if there's no file)
 */
public int[] getScores() {
    int[] scores = new int[ROUNDS + 1];
    try {
        BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE));
        for (int i = 0; i < scores.length; i++) {
            String line = reader.readLine();
            if (line != null) {
                scores[i] = Integer.parseInt(line.trim());
        
            }
        }
        reader.close();
    } catch (IOException e) {
        //no file yet, so all scores stay 0
    } catch (NumberFormatException e){
        //file is messed up, start over from 0
    } 
    return scores;
}

/**
 * Adds one game to the score history in scores.txt.
 *
 * @param score the final score of the game
 */
private void saveScore(int score) {
    int[] scores = getScores();
    scores[score]++;
    try {
        FileWriter writer = new FileWriter(SCORES_FILE);
        for (int i = 0; i < scores.length; i++) {
            writer.write(scores[i] + "\n");
        }
        writer.close();
    } catch (IOException e) {
        System.out.println("Couldn't save score: " + e.getMessage());
    }
}

/**
 * Checks played.txt to see whether today's daily game in this mode was already played.
 *
 * @return true if it was
 */
public boolean alreadyPlayedToday() {
    String target = modeName + "," + LocalDate.now();
    try {
        BufferedReader reader = new BufferedReader(new FileReader(PLAYED_FILE));
        String line = reader.readLine();
        while (line != null) {
            if (line.equals(target)) {
                reader.close();
                return true;
            }
            line = reader.readLine();
        }
        reader.close();
    } catch (IOException e) {
        // file doesn't exist yet, so nothing has been played
    }
    return false;
}

/** Records in played.txt that today's daily game in this mode was played. */
private void markPlayed() {
    try {
        FileWriter writer = new FileWriter(PLAYED_FILE, true);
        writer.write(modeName + "," + LocalDate.now() + "\n");
        writer.close();
    } catch (IOException e) {
        System.out.println("Couldn't save today's game: " + e.getMessage());
    }
}
}