import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Downloads the Kaggle "Three Decades of New York Times Headlines" dataset
 * (Jack Bandy, CC BY-NC-SA 4.0) the first time the game runs.
 *
 * The zip (~175 MB) unpacks to one CSV per year, 1990-2020 (~683 MB total),
 * into data/raw/. The data/ folder is gitignored, so none of it is committed.
 * Public Kaggle datasets download without an account, so no credentials are needed.
 *
 * The raw CSVs are then converted ONCE into data/headlines.txt: one headline per line,
 * fields separated by tabs, at most MAX_PER_DAY headlines per category per day:
 *
 *     19900101<TAB>SPORTS<TAB>He Has Tyson On His Mind<TAB>https://www.nytimes.com/...
 *
 * The game only reads that small file, so it starts fast and needs no CSV parsing.
 * If you change Main.SECTION_TO_CATEGORY, delete data/headlines.txt to rebuild it.
 */
public class DataDownloader {

    static final String DATASET_URL =
        "https://www.kaggle.com/api/v1/datasets/download/johnbandy/new-york-times-headlines";
    static final String RAW_DIR = "data/raw";
    static final String ZIP_FILE = "data/nyt-headlines.zip";
    // written only after everything is unzipped, so a half-finished download is retried
    static final String DONE_MARKER = RAW_DIR + "/.complete";

    static final String TXT_FILE = "data/headlines.txt";
    static final int MAX_PER_DAY = 1;   // headlines kept per category per day

    /**
     * Makes sure the raw CSVs are on disk, downloading them if needed.
     *
     * @return true if the data is ready, false if the download failed
     */
    public static boolean ensureRawData() {
        if (new File(DONE_MARKER).exists()) {
            return true; // already downloaded on an earlier run
        }
        try {
            new File(RAW_DIR).mkdirs();
            System.out.println("First run: downloading NYT headlines (~175 MB), this may take a minute...");
            download(DATASET_URL, ZIP_FILE);

            System.out.println("Unzipping...");
            unzip(ZIP_FILE, RAW_DIR);

            new File(ZIP_FILE).delete();          // don't need the zip anymore
            new File(DONE_MARKER).createNewFile();
            System.out.println("Done. Data saved in " + RAW_DIR);
            return true;
        } catch (Exception e) {
            System.out.println("Couldn't download the dataset: " + e.getMessage());
            return false;
        }
    }

    /** Copies everything at the URL into a file (follows Kaggle's redirect to its storage server). */
    private static void download(String url, String dest) throws Exception {
        InputStream in = new URI(url).toURL().openStream();
        Files.copy(in, Paths.get(dest), StandardCopyOption.REPLACE_EXISTING);
        in.close();
    }

    /** Extracts every .csv in the zip into destDir. */
    private static void unzip(String zipPath, String destDir) throws IOException {
        ZipInputStream zip = new ZipInputStream(new FileInputStream(zipPath));
        ZipEntry entry = zip.getNextEntry();
        while (entry != null) {
            // only take plain .csv names, so a weird path in the zip can't write outside destDir
            String name = new File(entry.getName()).getName();
            if (!entry.isDirectory() && name.endsWith(".csv")) {
                Files.copy(zip, Paths.get(destDir, name), StandardCopyOption.REPLACE_EXISTING);
            }
            entry = zip.getNextEntry();
        }
        zip.close();
    }

    /**
     * Lists the downloaded CSV files, sorted by name (so by year).
     *
     * @return the CSV files in data/raw, or an empty array if there are none
     */
    public static File[] rawCsvFiles() {
        File[] all = new File(RAW_DIR).listFiles();
        if (all == null) {
            return new File[0]; // folder doesn't exist yet
        }
        ArrayList<File> csvs = new ArrayList<File>();
        for (int i = 0; i < all.length; i++) {
            if (all[i].getName().endsWith(".csv")) {
                csvs.add(all[i]);
            }
        }
        File[] files = csvs.toArray(new File[0]);
        Arrays.sort(files);
        return files;
    }

    /**
     * Makes sure data/headlines.txt exists: downloads the raw CSVs and converts them if needed.
     * This is the one method the game needs to call before loadTxt().
     *
     * @return true if headlines.txt is ready
     */
    public static boolean ensureData() {
        if (new File(TXT_FILE).exists()) {
            return true; // converted on an earlier run
        }
        if (!ensureRawData()) {
            return false;
        }
        return convertToTxt();
    }

    /**
     * Reads every raw CSV and writes the usable headlines to headlines.txt,
     * keeping at most MAX_PER_DAY per category per day.
     *
     * @return true if the file was written
     */
    public static boolean convertToTxt() {
        System.out.println("Converting CSVs to " + TXT_FILE + " (one time only)...");
        // counts how many headlines we've kept for each "CATEGORY-yyyymmdd"
        HashMap<String, Integer> keptPerDay = new HashMap<String, Integer>();
        int kept = 0;
        String tempFile = TXT_FILE + ".part"; // renamed at the end, so a crash never leaves a half file
        int maxCol = Math.max(Math.max(Main.HEADLINE_COL, Main.DATE_COL), Math.max(Main.SECTION_COL, Main.URL_COL));

        try {
            FileWriter writer = new FileWriter(tempFile);
            File[] csvs = rawCsvFiles();
            for (int i = 0; i < csvs.length; i++) {
                BufferedReader reader = new BufferedReader(new FileReader(csvs[i]));
                Main.readRecord(reader); // skip the header row

                String record = Main.readRecord(reader);
                while (record != null) {
                    ArrayList<String> f = Main.parseCsvLine(record);
                    record = Main.readRecord(reader); // read the next one now so every "continue" is safe

                    if (f.size() <= maxCol) continue;                       // malformed row
                    Category cat = Main.SECTION_TO_CATEGORY.get(f.get(Main.SECTION_COL).trim());
                    if (cat == null) continue;                              // section we don't use
                    String text = clean(f.get(Main.HEADLINE_COL));
                    if (text.isEmpty()) continue;
                    int date = Main.parseDate(f.get(Main.DATE_COL));
                    if (date == -1) continue;                               // bad date

                    String key = cat + "-" + date;
                    int soFar = 0;
                    if (keptPerDay.containsKey(key)) {
                        soFar = keptPerDay.get(key);
                    }
                    if (soFar >= MAX_PER_DAY) continue;                     // this day is full

                    writer.write(date + "\t" + cat + "\t" + text + "\t" + clean(f.get(Main.URL_COL)) + "\n");
                    keptPerDay.put(key, soFar + 1);
                    kept++;
                }
                reader.close();
            }
            writer.close();
            Files.move(Paths.get(tempFile), Paths.get(TXT_FILE), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.out.println("Couldn't convert the CSVs: " + e.getMessage());
            return false;
        }
        System.out.println("Wrote " + kept + " headlines to " + TXT_FILE);
        return true;
    }

    /** Replaces tabs and line breaks with spaces so a value can't break the txt format. */
    private static String clean(String s) {
        return s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }

    /**
     * Loads headlines.txt into the game's data maps.
     *
     * @return number of headlines loaded
     */
    public static int loadTxt() {
        int loaded = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(TXT_FILE));
            String line = reader.readLine();
            while (line != null) {
                String[] parts = line.split("\t");
                if (parts.length == 4) {
                    try {
                        int date = Integer.parseInt(parts[0]);
                        Category cat = Category.valueOf(parts[1]);
                        HeadlinesLogic.addHeadline(Headline.real(parts[2], date, cat, parts[3]));
                        loaded++;
                    } catch (IllegalArgumentException e) {
                        // bad number or unknown category: skip this line
                        // (NumberFormatException is a kind of IllegalArgumentException)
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

    /** Run this on its own to download + convert the data: java DataDownloader */
    public static void main(String[] args) {
        if (ensureData()) {
            long start = System.currentTimeMillis();
            int n = loadTxt();
            System.out.println("Loaded " + n + " headlines in " + (System.currentTimeMillis() - start) + " ms");
        }
    }
}
