import java.util.Locale.Category;

public class Headline {
    
    private final String text;
    private final int date;          // an int yyyymmdd, e.g. 20040315
    private final Category category;
    private final boolean isReal;
    private final String source;     // URL for real ones, "generated" for fakes
 
    /** Full constructor. */
    public Headline(String text, int date, Category category, boolean isReal, String source) {
        // TODO: validate (non-null text, valid date, category != RANDOM)
        this.text = text;
        this.date = date;
        this.category = category;
        this.isReal = isReal;
        this.source = source;
    }
 
    /** Convenience factory for a real headline from the dataset. */
    public static Headline real(String text, int date, Category category, String url) {
        return new Headline(text, date, category, true, url);
    }
    
}
