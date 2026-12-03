import java.util.Objects;

public class Headline {
    private final String text;
    private final int date;          // an int yyyymmdd, e.g. 20040315
    private final String category;
    private final boolean isReal;
    private final String source;     // URL for real ones, "generated" for fakes
 
    /** Full constructor. */
    public Headline(String text, int date, String category, boolean isReal, String source) {
        // TODO: validate (non-null text, valid date)
        this.text = text;
        this.date = date; 
        this.category = category;
        this.isReal = isReal;
        this.source = source;
    }
 
    public static Headline real(String text, int date, String category, String sourceURL) {
        return new Headline(text, date, category, true, sourceURL);
    }

    public static Headline fake(String text, int date, String category) {
        return new Headline(text, date, category, false, //TODO: source of fake headlines);
    }

    // getters 
    public String getHeadline()     { return text; }
    public int getDate()            { return date; }
    public String getCategory()     { return category; }
    public boolean isReal()         { return isReal; }
    public String getSource()       { return source; }
    public int getYear()            {return date / 10000;}
    public int getMonth()           {return (date / 100) % 100;}
    public int getDay()             {return date % 100;}
    
    @Override 
    public String toString(){
        return text + ", " + Integer.toString(date) + ", " + category + String.valueOf(isReal) + source;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Headline)) return false;
        Headline h = (Headline) o;
        return date == h.date && isReal == h.isReal
                && text.equals(h.text) && category == h.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, date, category, isReal);
    }
}
