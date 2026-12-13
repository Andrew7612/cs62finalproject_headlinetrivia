import java.util.ArrayList; 
import java.util.HashMap;
import java.util.Random;



/**
 * This mkes fake headlines by learning which word tends to come after
 * each pair of words in real headlines (the same idea as TextGenerator assignment
 */
public class FakeHeadlineMaker {
	// the fake "words" that mark the start and end of a headline
	//this is so the table understands how headlines start and end
	private static final String start = "<S>";
	private static final String end = "<E>";

	// declares the shortest and longest a fake headline is allowed to be (units in words)
	private static final int MINIMUMWORDS = 4;
	private static final int MAXIMUMWORDS = 15;

	// hashmap from a String to a list fo Strings, starting empty
	private HashMap<String, ArrayList<String>> nextWords = new HashMap<String, ArrayList<String>>();

	// headlines that can't be used as a fake: every real one seen in training
	// (so a fake is never an exact replica), plus fakes already made (so no repeats)
	// (only the keys matter; the value is always true)
	private HashMap<String, Boolean> usedTexts = new HashMap<String, Boolean>();

	private Random rand;

	/**
	 * Constructs an empty fake headline maker.
	 * @param rand the random number generator to use when picking words
	 */
	public FakeHeadlineMaker(Random rand) {
		this.rand = rand;
	}

	/**
	 * Learns the word patterns from a list of real headlines.
	 *
	 * @param headlines the real headlines to learn from, used to predict the fake ones
	 */
	public void train(ArrayList<Headline> headlines) {
		for( Headline h : headlines ){
			// remember the real text so a fake can't be an exact copy
			usedTexts.put(h.getHeadline(), true);

			// split on any amount of whitespace, like MapExamples.wordCount
			String[] words = h.getHeadline().split("\\s+");

			// every headline starts as if it came after <S> <S>
			String first = start;
			String second = start;

			
			
			// record each word as coming after the two before it, then slide forward
			for( String word : words ){
				add(first, second, word);
				first = second;
				second = word;
			}

			// mark where the headline ends
			add(first, second, end);
		}
	}

	/**
	 * Records that third came right after first and second.
	 *
	 * @param first the first word of the pair
	 * @param second the second word of the pair
	 * @param third the word that came next
	 */
	private void add(String first, String second, String third) {
		// gluing the two words into one key
		String key = first + " " + second;
		// first time seeing this pair, so give it an empty list
		if( !nextWords.containsKey(key) ){
			nextWords.put(key, new ArrayList<String>());
		}

		
		// add the word that came next to this pair's list
		nextWords.get(key).add(third);
	}

	/**
	 * Builds one fake headline by starting at <S> <S> (the start) and picking a random
	 * next word from the table until it reaches <E>, the end.
	 *
	 * @return the fake headline text
	 */
	private String makeOneFake() {
		String first = start;
		String second = start;
		String result = "";

		// picking a random word that followed the last two words
		ArrayList<String> options = nextWords.get(first + " " + second);
		String next = options.get(rand.nextInt(options.size()));

		while( !next.equals(end) ){
			result = result + next + " ";

			// slide forward and pick again
			first = second;
			second = next;
			options = nextWords.get(first + " " + second);
			next = options.get(rand.nextInt(options.size()));
		}

		return result.trim();
	}

	/**
	 * Makes fake headlines with the same date and category as the real one.
	 * 
	 * A fake is thrown out if it is too short, too long, an exact copy of a
	 * real headline, or the same as a fake already made (no duplicates)
	 *
	 * @param real the real headline (gives the date and category)
	 * @param count how many fakes to make
	 * @return the fake headlines (fewer than count if not enough good ones were found)
	 */
	public ArrayList<Headline> makeFakes(Headline real, int count) {
		ArrayList<Headline> fakes = new ArrayList<Headline>();

		// stop after 1000 tries so the game won't ever freeze
		int tries = 0;
		while( fakes.size() < count && tries < 1000 ){
			tries++;
			String text = makeOneFake();
			int length = text.split("\\s+").length;

			if( length >= MINIMUMWORDS && length <= MAXIMUMWORDS && !usedTexts.containsKey(text) ){
				fakes.add(Headline.fake(text, real.getDate(), real.getCategory()));
				usedTexts.put(text, true); // so this exact text can't be picked again
			}
		}

		return fakes;
	}
}



