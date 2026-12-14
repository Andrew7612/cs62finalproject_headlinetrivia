import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Headline Trivia: a terminal game where you pick the one real New York Times
 * headline out of {@value HeadlinesLogic#CHOICES} options, over {@value HeadlinesLogic#ROUNDS} rounds.
 *
 * <p>This class runs the game loop and holds the shared headline data. It also has
 * the CSV helpers used to read the raw Kaggle dataset (Jack Bandy, "Three Decades of
 * New York Times Headlines", CC BY-NC-SA 4.0). {@link HeadlineData} turns that
 * dataset into the smaller data/headlines.txt the game actually loads.
 *
 * <p>Run with: {@code javac *.java && java Main}
 */
public class Main {


    /** Column positions in the raw Kaggle CSVs (headline, date, section, URL). */
    static final int HEADLINE_COL = 0, DATE_COL = 8, SECTION_COL = 10, URL_COL = 3;



    // TODO: run printSections on the raw CSVs and add any useful sections we're missing
    /**
     * Maps an NYT section name (the CSV's "section" column) to one of the game's categories.
     * HeadlineData.convertToTxt skips headlines whose section isn't in this map, so
     * after changing it, rebuild data/headlines.txt with {@code java HeadlineData}.
     */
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
    
    
    /** Every loaded headline, grouped by category, then by the day it was published. */
    static final HashMap<Category, HashMap<LocalDate, ArrayList<Headline>>> byCategoryAndDate = new HashMap<>();
    /** Every day that has at least one headline, for each category (used to pick a random day). */
    static final HashMap<Category, ArrayList<LocalDate>> datesByCategory = new HashMap<>();
    
    
    /**
     * Plays Headline Trivia in the terminal.
     *
     * <p>First loads the headlines from data/headlines.txt (or uses sample data
     * if that file is missing). Then it repeats until the
     * player quits:
     * <ol>
     *   <li>ask for Daily or Practice mode, then Random or one category</li>
     *   <li>play {@value HeadlinesLogic#ROUNDS} rounds: show {@value HeadlinesLogic#CHOICES}
     *       headlines, read a guess, and say whether it was the real one</li>
     *   <li>print the final score, the share text, and the saved score history</li>
     * </ol>
     * A Daily game can only be played once per day per mode.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // load the headlines from data/headlines.txt
        int loaded = HeadlineData.loadTxt();
        if (loaded == 0) {
            System.out.println("No headlines found, using sample data instead.");
            HeadlinesLogic.loadSampleData();
        } else {
            System.out.println("Loaded " + loaded + " headlines.");
        }

        Scanner in = new Scanner(System.in);
        HeadlinesLogic game = new HeadlinesLogic();
        Category[] cats = Category.values();

        System.out.println("\n=== HEADLINE TRIVIA ===");
        System.out.println("Pick the real New York Times headline out of " + HeadlinesLogic.CHOICES + ".");

        boolean playing = true;
        while (playing = true) {
            // daily or practice
            System.out.println("\n1) Daily   2) Practice   q) Quit");
            String choice = readLine(in);
            if (choice == null || choice.equalsIgnoreCase("q")) {
                break;
            }
            if (!choice.equals("1") && !choice.equals("2")) {
                System.out.println("Type 1, 2, or q.");
                continue;
            }
            boolean daily = choice.equals("1");

            // category (only offer categories that actually have headlines)
            System.out.println("\nCategory:");
            System.out.println("0) Random");
            for (int i = 0; i < cats.length; i++) {
                if (HeadlinesLogic.hasHeadlines(cats[i])) {
                    System.out.println((i + 1) + ") " + HeadlinesLogic.nameOf(cats[i]));
                }
            }
            String catChoice = readLine(in);
            if (catChoice == null) {
                break;
            }
            Category cat = null; // null means Random
            try {
                int n = Integer.parseInt(catChoice);
                if (n < 0 || n > cats.length) {
                    System.out.println("Not a category.");
                    continue;
                }
                if (n > 0) {
                    cat = cats[n - 1];
                    if (!HeadlinesLogic.hasHeadlines(cat)) {
                        System.out.println("No headlines in that category.");
                        continue;
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Type a number.");
                continue;
            }

            game.reset(cat, daily);
            if (daily && game.alreadyPlayedToday()) {
                System.out.println("You already played today's " + game.getModeName() + " game. Try practice!");
                continue;
            }

            // the 5 rounds
            boolean gameOver = false;
            while (!gameOver) {
                game.newRound();
                System.out.println("\n--- Round " + (game.getRound() + 1) + "/" + HeadlinesLogic.ROUNDS + " ---");
                ArrayList<Headline> options = game.getOptions();
                for (int i = 0; i < options.size(); i++) {
                    System.out.println((i + 1) + ") " + options.get(i).getHeadline());
                }

                // keep asking until the guess is a valid number
                HeadlinesLogic.GuessResult result = null;
                while (result == null || result.guessIsInvalid) {
                    int d = game.getReal().getDate(); // yyyymmdd
                     // format string conecept that i learned for this project:
                     // inserts the three numbers that follow it into the % slots in order 
                    System.out.print("Which one is real? (Date: " + String.format("%d-%02d-%02d", d / 10000, (d / 100) % 100, d % 100) + ") "); 
                    String guess = readLine(in);
                    if (guess == null) {
                        return; // input ended
                    }
                    result = game.checkGuess(guess);
                    if (result.guessIsInvalid) {
                        System.out.println(result.message);
                    }
                }
                System.out.println(result.message);
                gameOver = result.isGameOver;
            }

            // results
            System.out.println("\nFinal score: " + game.getScore() + "/" + HeadlinesLogic.ROUNDS);
            System.out.println(game.getShareText());

            int[] history = game.getScores();
            System.out.println("\nYour history:");
            for (int s = 0; s < history.length; s++) {
                System.out.println(s + "/" + HeadlinesLogic.ROUNDS + ": " + history[s] + " game(s)");
            }
        }
        System.out.println("Thanks for playing!");
    }

    /**
     * Reads one line from the user.
     *
     * @param in the scanner reading the keyboard
     * @return the trimmed line, or null if there's no more input
     */
    static String readLine(Scanner in) {
        if (!in.hasNextLine()) {
            return null;
        }
        return in.nextLine().trim();
    }

    /**
     * Splitting one CSV line into its columns.
     *
     * @param line one full CSV record
     * @return the columns of the record, in correct coresponding order
     */
    static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();   //this is the column currently being built, StringBuilder keeps an internal array
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                boolean nextIsQuote = i + 1 < line.length() && line.charAt(i + 1) == '"';
                if (inQuotes && nextIsQuote) {
                    current.append('"');   
                    i++;             //skip the second quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) { //comma outside quotes mean column is done
                fields.add(current.toString());   
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString()); // the last column has no comma after it
        return fields;
    }

    /**
     * Reads one complete CSV record
     *
     * @param br the reader for the CSV file
     * @return the full record, or null at the end of the file
     * @throws IOException if the file cannot be read
     */
    static String readRecord(BufferedReader br) throws IOException {
        String line = br.readLine();
        if (line == null) 
            return null;
        while (countQuotes(line) % 2 == 1) { //means that a quote was opened but not closed
            String next = br.readLine();
            if (next == null) 
                break;         
            line = line + " " + next;         
        }
        return line;
    }

    /**
     * Counts how many double-quote characters are in a string.
     *
     * @param s the string that is being checked
     * @return the number of '"' characters in s
     */
    static int countQuotes(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '"') {
                n++;
            }
        }
        return n; //returning the number of '"' characters in s
    }

    /**
     * Converts a date like "2004-03-15" or "2004-03-15T05:00:00+0000" to 20040315.
     *
     * @param s the date column from the CSV
     * @return the date as an int yyyymmdd, or -1 if it isn't a real date
     */
    static int parseDate(String s) {
        try {
            LocalDate d = LocalDate.parse(s.trim().substring(0, 10));
            return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
        } catch (Exception e) { // too short, or not a real date
            return -1;
        }
    }

    /**
     * Prints every section name in one raw CSV with how many rows it has.
     * Use this to decide what goes in SECTION_TO_CATEGORY.
     *
     * @param path path to a raw CSV, e.g. {@code HeadlineData.rawFile(2020)}
     * @throws IOException if the file cannot be read
     */
    static void printSections(String path) throws IOException {
        // section name -> how many rows have that section
        HashMap<String, Integer> counts = new HashMap<String, Integer>();

        BufferedReader br = new BufferedReader(new FileReader(path));
        readRecord(br); // skip the header row

        String record = readRecord(br);
        while (record != null) {
            ArrayList<String> f = parseCsvLine(record);
            if (f.size() > SECTION_COL) {
                String section = f.get(SECTION_COL).trim();
                if (counts.containsKey(section)) {
                    counts.put(section, counts.get(section) + 1);
                } else {
                    counts.put(section, 1);
                }
            }
            record = readRecord(br);
        }
        br.close();

        for (String section : counts.keySet()) {
            System.out.println(section + ": " + counts.get(section));
        }
    }
}
