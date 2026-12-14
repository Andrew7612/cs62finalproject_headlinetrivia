import java.io.*;
import java.util.*;

/**
 * Builds and loads data/headlines.txt, the file the game reads its headlines from.
 *
 * The headlines come from the Kaggle dataset "Three Decades of New York Times
 * Headlines" by Jack Bandy (CC BY-NC-SA 4.0), one big CSV per year from 1990 to 2020.
 * Those CSVs are too big to load every time (~650 MB), so we convert them ONCE into a
 * small text file with one headline per line and the fields separated by tabs:

 * headlines.txt is committed to GitHub, so normally you never need to rebuild it.
 * To rebuild it (for example after changing Main.SECTION_TO_CATEGORY):
 * 
 * download the dataset zip from Kaggle and unzip the CSVs into data/raw/
 * run {@code java HeadlineData}
 * 
 */
public class HeadlineData {

    /** Folder holding the raw Kaggle CSVs (not committed to git). */
    static final String RAW_DIR = "data/raw";
    /** The small converted file the game loads. */
    static final String TXT_FILE = "data/headlines.txt";
    /** The dataset has one CSV per year, from FIRST_YEAR to LAST_YEAR. */
    static final int FIRST_YEAR = 1990, LAST_YEAR = 2020;
    /** Headlines kept per category per day. */
    static final int MAX_PER_DAY = 1;

    /**
     * Gives the path of one year's raw CSV in String form.
     *
     * @param year a year from FIRST_YEAR to LAST_YEAR
     * @return e.g. "data/raw/new_york_times_stories_1990.csv"
     */
    static String rawFile(int year) {
        return RAW_DIR + "/new_york_times_stories_" + year + ".csv";
    }

    /**
     * Reads every raw CSV and writes the good (not missing data) headlines to headlines.txt,
     * keeping at most MAX_PER_DAY per category per day. Loops with between 19990 and 2020
     * over the raw CSVs and writes a new file headlines.txt with FileWriter. Information per headline 
     * in headlines.txt are separated by tabs rather than commas, spaces, or vertical lines due to their
     * possible presence in actual headlines. Trashes any headlineswith missing data.
     * 
     * ONETIME CONVERSION to make TXT_FILE look something like this:
            19900101	SPORTS	He Has Tyson On His Mind	https://www.nytimes.com/1990/01/01/sports/...
            19900101	INTERNATIONAL	ISRAELI OR DRIVER? HOW SIGNALS CROSS	https://www.nytimes.com/1990/01/01/world/...
            19900101	ENTERTAINMENT	How Ancients Improved On Their Natural Good Looks	https://www.nytimes.com/1990/01/01/arts/...
            19900101	US_POLITICS	Washington Talk;   For Bush in 1989, the Focus Was Foreign Policy	https://www.nytimes.com/1990/01/01/us/...
            19900101	LIFESTYLE	Jill Armel Marries Ens. Evan Dash	https://www.nytimes.com/1990/01/01/style/...
     * @return true if the file was written
     */
    public static boolean convertToTxt() {
        
        // check every CSV is there first so we never wipe headlines.txt by mistake
        for (int year = FIRST_YEAR; year <= LAST_YEAR; year++) {
            if (!new File(rawFile(year)).exists()) {
                System.out.println("Missing " + rawFile(year));
                System.out.println("Download the Kaggle dataset and unzip the CSVs into " + RAW_DIR + "/");
                return false;
            }
        }

        System.out.println("Converting CSVs to " + TXT_FILE + "...");
        // counts how many headlines we've kept for each "CATEGORY-yyyymmdd"
        HashMap<String, Integer> keptPerDay = new HashMap<String, Integer>();
        int kept = 0;
        // highest column number used from a csv row 
        // (largest of 4 constants HEADLINE_COL, DATE_COL, SECTION_COL, URL_COL)
        int maxCol = Math.max(Math.max(Main.HEADLINE_COL, Main.DATE_COL), Math.max(Main.SECTION_COL, Main.URL_COL));

        try {

            FileWriter writer = new FileWriter(TXT_FILE); 

            for (int year = FIRST_YEAR; year <= LAST_YEAR; year++) {

                BufferedReader reader = new BufferedReader(new FileReader(rawFile(year)));
                Main.readRecord(reader); // skip the header row

                String record = Main.readRecord(reader);

                while (record != null) {
                    ArrayList<String> f = Main.parseCsvLine(record);
                    record = Main.readRecord(reader); // read the next one now so every "continue" is safe

                    if (f.size() <= maxCol) continue; // means a malformed row
                    Category cat = Main.SECTION_TO_CATEGORY.get(f.get(Main.SECTION_COL).trim());
                    if (cat == null) continue;  // one of the sections we don't use (we only include "Arts"=Entertainment "World"=International etc.)
                    String text = clean(f.get(Main.HEADLINE_COL));
                    if (text.isEmpty()) continue;
                    int date = Main.parseDate(f.get(Main.DATE_COL));
                    if (date == -1) continue; // bad date

                    String key = cat + "-" + date;
                    int soFar = 0;
                    if (keptPerDay.containsKey(key)) {
                        soFar = keptPerDay.get(key);
                    }
                    if (soFar >= MAX_PER_DAY) continue; // this day is full

                    writer.write(date + "\t" + cat + "\t" + text + "\t" + clean(f.get(Main.URL_COL)) + "\n");
                    keptPerDay.put(key, soFar + 1);
                    kept++;
                }
                reader.close();
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Couldn't convert the CSVs: " + e.getMessage());
            return false;
        }
        System.out.println("Wrote " + kept + " headlines to " + TXT_FILE);
        return true;
    }

    /** 
     * Replaces tabs and line breaks with spaces so a value can't break the txt format. 
     **/
    private static String clean(String s) {
        return s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }

    /**
     * Loads and reads data/headlines.txt line by line into the game's data maps.
     *  converts each line into a Headline.java class object and adds to game data

     * @return number of headlines loaded (0 if the file is missing)
     */
    public static int loadTxt() {
        int loaded = 0; //Num of successful headlines generated
        try {
            BufferedReader reader = new BufferedReader(new FileReader(TXT_FILE));
            String line = reader.readLine();
            while (line != null) {
                // split the line at the tabs separating the date, category, headline, and link 
                String[] parts = line.split("\t");  

                if (parts.length == 4) {
                    try {
                        int date = Integer.parseInt(parts[0]);
                        Category cat = Category.valueOf(parts[1]);
                        HeadlinesLogic.addHeadline(Headline.real(parts[2], date, cat, parts[3]));
                        loaded++;
                    } catch (NumberFormatException e) {
                        // date isn't a number: skip this line
                    } catch (IllegalArgumentException e) {
                        // not one of our categories: skip this line
                    }
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Couldn't read " + TXT_FILE + ": " + e.getMessage());
        }
        return loaded;
    }

    /** Rebuilds headlines.txt from the raw CSVs: java HeadlineData */
    public static void main(String[] args) {
        if (convertToTxt()) {
            System.out.println("Loaded back " + loadTxt() + " headlines OK.");
        }
    }
}
