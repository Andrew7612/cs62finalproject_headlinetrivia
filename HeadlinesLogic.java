import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * The rules and state of the Headline Trivia game
 * 
 * This class stores the headlines, sets up each round (one real headline plys fakes), 
 * checks the player's guesses, keeps score, saves a score history, and handles Daily
 * mode,
 * where everyone gets the same puzzle on the same day and can only play it once.
 * 
 * Main runs the game loop and calls reset to start a game, newRound to set up each round, and 
 * checkGuess with what the player typed.
 */
public class HeadlinesLogic {

    /** Number of rounds in one game */
    public static final int ROUNDS = 5;
    /** Number of headlines shown each round: 1 real + 3 fake */
    public static final int CHOICES = 4;
    public static final String PLAYED_FILE = "played.txt";
    public static final String SCORES_FILE = "scores.txt";
    public static final String[] CATEGORY_NAMES = {"U.S. Politics", "Science/Tech", "International", "Sports", "Entertainment", "Lifestyle"};

/**
 * What checkGuess sends back to Main after each guess
 * GuessResult
 */
 public static class GuessResult {
    public boolean guessIsInvalid = false;
    public boolean isCorrect = false;
    public boolean isGameOver = false;
    public String message = "";
}

private Category category;  //chosen category, null for random
private String modeName; // readable name of the mode
private boolean daily; // true for Daily puzzle
private Random rng;
private int round;
private boolean[] results; 
private Headline real; // this round's real headline
private ArrayList<Headline> options;

/**
 * Creates the game logic, strating in Random Practice mode.
 */
public HeadlinesLogic(){
    reset(null, false);
}

/**
 * Starts a new game: clears the round and results and sets up the random number gen.
 * In Daily mode, the generator is seeded with today's date and the mode name, so 
 * everyone playing the same mode on the same day will receive the same puzzle
 * @param cat the category to play, null for random
 * @param daily true for the Daily puzzle, false for practice
 */
public void reset(Category cat, boolean daily) {
    this.category = cat;
    this.daily = daily;
    round = 0;
    results = new boolean[ROUNDS];
    real = null;
    options = null;

    // if the player chose random, is null. otherwise use the category's readable name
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
 * Returns the readable name of a category, like "Sports" for SPORTS
 * @param cat the category
 * @return its display name, or "Unknown" if it isn't found
 */
public static String nameOf(Category cat) {
    Category[] cats = Category.values();
    // find the category's position in the enum and use the name at the same position
    for (int i = 0; i < cats.length; i++){
        if (cats[i] == cat)  {
            return CATEGORY_NAMES[i];
        }
    }
    return "Unknown";
}

/**
 * Returns the name of the current mode.
 * @return the mode name, like "Sports" or "Random"
 */
public String getModeName() {return modeName; }
public int getRound() {return round; }
public Headline getReal() {return real; }
public ArrayList<Headline> getOptions() {return options; }


/**
 * Stores one headline in both data maps in Main. The loader calls this once per
 * headline.
 * Headline stores its date as an int (yyyymm), but the maps use LocalDate keys, 
 * so the date is converted here
 * 
 * @param h the headline to store
 */
public static void addHeadline(Headline h) {
    Category cat = h.getCategory();
    LocalDate date = LocalDate.of(h.getYear(), h.getMonth(), h.getDay());

    //category -> date -> headlines: make the category's map if it doesn't exist yet
    if (!Main.byCategoryAndDate.containsKey(cat)) {
        Main.byCategoryAndDate.put(cat, new HashMap<LocalDate, ArrayList<Headline>>());
    }

    HashMap<LocalDate, ArrayList<Headline>> datesMap = Main.byCategoryAndDate.get(cat);
    //make the list for this date if it doesn't exist yet, then add the headline
    if (!datesMap.containsKey(date)) {
        datesMap.put(date, new ArrayList<Headline>());    
    }
    datesMap.get(date).add(h);

    //category --> list of dates: make the category's list if it doesn't exist yet
    if (!Main.datesByCategory.containsKey(cat)){
        Main.datesByCategory.put(cat, new ArrayList<LocalDate>());
    }
    // add the date only once, so each day is equally likely to be picked
    ArrayList<LocalDate> dates = Main.datesByCategory.get(cat);
    if (!dates.contains(date)) {
        dates.add(date);
    }
}

/**
 * Fills the maps with made-up test headline (2 per date, 3 dates, every category),
 * so the game still runs if the real headlines can't be loaded
 */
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
 * @param cat the category to check
 * @return true if the category has at least one date with headlines
 */
public static boolean hasHeadlines(Category cat){
    // && stops early if the category isn't in the map, so .get never returns null
    return Main.datesByCategory.containsKey(cat) && Main.datesByCategory.get(cat).size() > 0;
}

/**
 * Sets up the next round, picks the real headline, makes the fakes, and shuffles
 * them together
 * In random mode, a random category (with headlines) is picked for each round.
 */
public void newRound() {
    Category roundCat = category;
    if (category == null) {
        //Random mode: pick a category, and pick again if it has no headlines
        Category[] cats = Category.values();
        roundCat = cats[rng.nextInt(cats.length)];
        while (!hasHeadlines(roundCat)) {
            roundCat = cats[rng.nextInt(cats.length)];
        }
    }  

    real = pickRealHeadline(roundCat);
    options = generateFakes(real, CHOICES - 1, rng);
    options.add(real);
    shuffle(options); //real one isn't always in the same spot
}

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
 * Shuffles the list in place. Goes from the back and swaps each spot
 * with a random spot at or before it
 * @param list the headlines to shuffle
 */
private void shuffle(ArrayList<Headline> list) {
    for (int i = list.size() - 1; i > 0; i--) {
        int j = rng.nextInt(i + 1);
        // swap the headlines at i and j
        Headline temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}

/**
 * Checks the player's guess for the current round (like WorldeLogid.checkGuess).
 * Records whether it was right, builds the message to show, and moves to the next round
 * 
 * After the last round, saves the score and (in Daily mode) records that today was played
 * @param s what the player typed
 * @return the result: whether the guess was invalid or correct, whether the game is over, and the message
 */
public GuessResult checkGuess(String s) {
    GuessResult result = new GuessResult();

    // make sure the guess is a number
    int guess;
    try {
        guess = Integer.parseInt(s.trim());
    } catch (NumberFormatException e) {
        result.guessIsInvalid = true;
        result.message = "Type a number from 1 to " + CHOICES + ".";
        return result;
    }
    // make sure the number is one of the choices
    if (guess < 1 || guess > CHOICES) {
        result.guessIsInvalid = true;
        result.message = "Type a number from 1 to " + CHOICES + ".";
        return result;
    }

    // guess - 1 because the player types 1-4 but the list starts at 0
    result.isCorrect = options.get(guess - 1).isReal();
    results[round] = result.isCorrect;

    if (result.isCorrect) {
        result.message = "Correct!";
    } else {
        result.message = "Not quite.";
    }
    //show the real headline, its date, and the link to the article
    result.message += "\nReal headline (" + real.getMonth() + "/" + real.getDay() + "/" + real.getYear() 
        + "): " + real.getHeadline()
        + "\nRead it: " + real.getSource();

    // move to the next round, and end the game after the last one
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

/**
 * Counts how many rounds the player got right so far.
 * @return the number of correct rounds
 */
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
 * Builds the text the player can copy and share, like Wordle's shareable grid. 
 * 
 * @return the share text
 */
public String getShareText(){
    StringBuilder squares = new StringBuilder();
    for (int i = 0; i < results.length; i++) {
        if (results[i]) {
            squares.append("[0]"); //right
        } else {
            squares.append("[X]"); //wrong

        }
    }
    String when = "Practice";
    if (daily) {
        when = LocalDate.now().toString();
    }
    return "Headlines -" + modeName + " - " + when + " - " + getScore() + "/" + ROUNDS + "\n" + squares.toString();

}

/**
 * Reads the score history from SCORES_FILE
 * The file has one line per possible score: line 0 is how many games ended with 0 right,
 * line 1 with 1 right, and so on
 * 
 * @return an array where scores[i] is how many games ended with i correct (all 0 if
 * there's no file yet)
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
 * Adds one finished game to the score history and writes it back to SCORES_FILE
 * 
 * @param score how many rounds were right in the game that just ended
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
 * Checks whether today's Daily puzzle for this mode was already played, 
 * by looking for a line like "Sports, 2026-12-13" in PLAYED_FILE
 * 
 * @return true if it was already played today
 */
public boolean alreadyPlayedToday() {
    String target = modeName + "," + LocalDate.now();
    try {
        // read file line by line, looking for today's line for this mode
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

/**
 * Records that today's Daily puzzle for this mode was played,
 * by adding a line like "Sports, 2026-12-13" to PLAYED_FILE
 */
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
