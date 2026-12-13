import java.io.*;
import java.util.*;

public class Main {


    // where the CSV is loaded from
    static final String DATA_DIR = "data";

    // header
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
    
    
    static final HashMap<Category, TreeMap<Integer, ArrayList<Headline>>> headlines = new HashMap<>();
    static final HashMap<Category, ArrayList<Integer>> datesByCategory = new HashMap<>();
    
    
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
}

   

   

