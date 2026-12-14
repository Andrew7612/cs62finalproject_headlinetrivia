import java.util.Objects;

/**
 * One headline shown in the game, either a real New York Times headline or a generated fake.
 * Headlines can't be changed after they're made.
 */
public class Headline {
    private final String text;
    private final int date;          // an int yyyymmdd, e.g. 20040315
    private final Category category;
    private final boolean isReal;
    private final String source;     // URL for real ones, "generated" for fakes
 
    /** Full constructor. */
    /**
     * Makes a headline.
     *
     * @param text the headline text
     * @param date the publication date as an int yyyymmdd, e.g. 20040315
     * @param category the category it belongs to
     * @param isReal true for a real NYT headline, false for a fake
     * @param source the article URL for a real headline, or "generated" for a fake
     */
    public Headline(String text, int date, Category category, boolean isReal, String source) {
        // TODO: validate (non-null text, valid date)
        this.text = text;
        this.date = date; 
        this.category = category;
        this.isReal = isReal;
        this.source = source;
    }
 
    /**
     * Makes a real headline.
     *
     * @param text the headline text
     * @param date the date as yyyymmdd
     * @param category its category
     * @param sourceURL the link to the NYT article
     * @return the new headline
     */
    public static Headline real(String text, int date, Category category, String sourceURL) {
        return new Headline(text, date, category, true, sourceURL);
    }

    /**
     * Makes a fake headline (its source is "generated").
     *
     * @param text the generated text
     * @param date the date as yyyymmdd (the same as the round's real headline)
     * @param category its category
     * @return the new headline
     */
    public static Headline fake(String text, int date, Category category) {
        return new Headline(text, date, category, false, "generated");
    }

    // getters for each 
    /** @return the headline text */
    public String getHeadline()     {return text;}
    /** @return the date as yyyymmdd */
    public int getDate()            {return date;}
    /** @return the category */
    public Category getCategory()   {return category;}
    /** @return true if this is a real NYT headline */
    public boolean isReal()         {return isReal;}
    /** @return the article URL, or "generated" for a fake */
    public String getSource()       {return source;}
    /** @return the year, e.g. 2004 */
    public int getYear()            {return date / 10000;}
    /** @return the month, 1 to 12 */
    public int getMonth()           {return (date / 100) % 100;}
    /** @return the day of the month */
    public int getDay()             {return date % 100;}
    
    // necessary method overriders for the class
    /** @return all the fields on one line, for debugging */
    @Override 
    public String toString(){
        return text + " | " + date + " | " + category + " | " + (isReal ? "REAL" : "FAKE") + " | " + source;
    }

    /**
     * Two headlines are equal if they have the same text, date, category, and real/fake status.
     *
     * @param o the object to compare with
     * @return true if they are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Headline)) return false;
        Headline h = (Headline) o;
        return date == h.date && isReal == h.isReal
                && text.equals(h.text) && category == h.category;
    }

    /** @return a hash code matching {@link #equals} */
    @Override
    public int hashCode() {
        return Objects.hash(text, date, category, isReal);
    }
}
