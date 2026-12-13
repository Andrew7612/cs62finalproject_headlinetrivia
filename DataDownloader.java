import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.zip.*;

/**
 * Downloads the Kaggle "Three Decades of New York Times Headlines" dataset
 * (Jack Bandy, CC BY-NC-SA 4.0) the first time the game runs.
 *
 * The zip (~175 MB) unpacks to one CSV per year, 1990-2020 (~683 MB total),
 * into data/raw/. The data/ folder is gitignored, so none of it is committed.
 * Public Kaggle datasets download without an account, so no credentials are needed.
 */
public class DataDownloader {

    static final String DATASET_URL =
        "https://www.kaggle.com/api/v1/datasets/download/johnbandy/new-york-times-headlines";
    static final String RAW_DIR = "data/raw";
    static final String ZIP_FILE = "data/nyt-headlines.zip";
    // written only after everything is unzipped, so a half-finished download is retried
    static final String DONE_MARKER = RAW_DIR + "/.complete";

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
        java.util.ArrayList<File> csvs = new java.util.ArrayList<File>();
        for (int i = 0; i < all.length; i++) {
            if (all[i].getName().endsWith(".csv")) {
                csvs.add(all[i]);
            }
        }
        File[] files = csvs.toArray(new File[0]);
        java.util.Arrays.sort(files);
        return files;
    }

    /** Run this on its own to download the data: java DataDownloader */
    public static void main(String[] args) {
        ensureRawData();
        System.out.println(rawCsvFiles().length + " CSV files in " + RAW_DIR);
    }
}
