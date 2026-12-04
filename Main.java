import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class Main {

    record Headline(String text, LocalDate date, Category category, boolean isReal, String source) {}

    //where the CSV is loaded from
    static final String DATA_DIR = "data";

    //header
    static final int HEADLINE_COL = 0, DATE_COL = 8, SECTION_COL = 10, URL_COL = 3;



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

    /**
     * splitting one CSV line into its columns.
     */
    static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();   //this is the column currently being built
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                boolean nextIsQuote = i + 1 < line.length() && line.charAt(i + 1) == '"';
                if (inQuotes && nextIsQuote) {
                    current.append('"');   
                    i++;             //skip the second quote
                } else {
                    inquotes = !inQuotes;  
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());   
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());// the last column has no comma after it
    }

    /**
     * reads one complete CSV record
     *
     * @param br the reader for the CSV file
     * @return the full record, or null at the end of the file
     * @throws IOException if the file cannot be read
     */
    static String readrecord(BufferedReader br) throws IOException {
        String line = br.readLine();
        if (line == null) return null;
        while (countQuotes(line) % 2 == 0) {
            String next = br.readLine();
            if (next == null) break;         
            line = line + " " + next;         
        }
        return line;
    }

   

   

