# Headlines: NYT Headline Trivia

Headlines is a daily news trivia game for the terminal, inspired by NYT Games like Wordle and Connections. Each game has 5 rounds. In each round you see four headlines from the same category: one is a real New York Times headline from 1990–2020, and the other three are fakes made by a word-pair text generator trained on real headlines from the same category and time period. Pick the real one. After each guess the game shows the real headline, its date, and a link to the original article. At the end you get a shareable result and your score history. You can play the Daily puzzle (the same puzzle for everyone, once per day) or Practice (a new random game every time), in one of six categories or Random.

**CS62 Final Project, Fall 2026:** Andrew Zheng, Sonia Voloshinov, Jay Li

**Documentation:** [JavaDoc](https://andrew7612.github.io/cs62finalproject_headlinetrivia/) (also in the [`docs/`](docs/) folder of this repo)

## How to run

You need Java 11 or newer. From the project folder:

```bash
javac *.java
java Main
```

The headlines are already in `data/headlines.txt`, so no download is needed.

## Example

Start a practice game in the Sports category, then type `1`–`4` each round:

```
$ java Main
Loaded 61731 headlines.

=== HEADLINE TRIVIA ===
Pick the real New York Times headline out of 4.

1) Daily   2) Practice   q) Quit
2

Category:
0) Random
1) U.S. Politics
2) Science/Tech
3) International
4) Sports
5) Entertainment
6) Lifestyle
4

--- Round 1/5 ---
1) Cardinals’ History Remains in the Trenches
2) For Players and Fans, a Return to the Future, Veterans Pack
3) Romo’s Many Critics Focus on What He Has Not Done
4) Not Playing Her Best, Williams Is Dominant
Which one is real? 3
Correct!
Real headline (10/27/2012): Romo’s Many Critics Focus on What He Has Not Done
Read it: https://www.nytimes.com/2012/10/27/sports/football/tony-romos-critics-focus-on-what-he-has-not-done.html

...

Final score: 3/5
Headlines -Sports - Practice - 3/5
[0][X][0][0][X]

Your history:
0/5: 0 game(s)
1/5: 0 game(s)
2/5: 0 game(s)
3/5: 1 game(s)
4/5: 0 game(s)
5/5: 0 game(s)
```

Type `q` at the mode menu to quit. A daily game can be played once per day for each category (and once for Random).

### Other commands

Rebuild `data/headlines.txt` from the raw dataset (only needed if you change `SECTION_TO_CATEGORY` in `Main.java`):

1. Download the dataset from https://www.kaggle.com/datasets/johnbandy/new-york-times-headlines
2. Unzip the CSVs (`new_york_times_stories_1990.csv` … `new_york_times_stories_2020.csv`) into `data/raw/`
3. Run:

```bash
javac *.java
java HeadlineData
```

Regenerate the JavaDoc after changing doc comments:

```bash
javadoc -d docs -package *.java
```

## How it works

| File | What it does |
|---|---|
| `Main.java` | Runs the game in the terminal, holds the headline data maps, and has the CSV helpers |
| `HeadlinesLogic.java` | Game rules: picks rounds, checks guesses, keeps score, saves daily/score history |
| `FakeHeadlineMaker.java` | Generates fake headlines from real ones |
| `HeadlineData.java` | Converts the raw CSVs into `data/headlines.txt` once, and loads that file at startup |
| `Headline.java` | One headline (text, date, category, real or fake, source URL) |
| `Category.java` | The six categories |

**Storing headlines.** Headlines are stored in two maps:

- `byCategoryAndDate`: category → date → list of headlines from that day
- `datesByCategory`: category → list of dates that have headlines (used to pick a random date)

**Loading the data.** The raw dataset is 31 CSVs (one per year, about 650 MB, almost 3 million rows), too big to read every time the game starts. So `HeadlineData.convertToTxt()` converts it once into `data/headlines.txt`: it joins records that span several lines, maps each NYT section to one of our categories, skips rows with a missing headline, a bad date, or a section we don't use, removes tabs and line breaks from the text, and keeps one headline per category per day. The result is 61,731 headlines, one per line:

```
19900101	SPORTS	He Has Tyson On His Mind	https://www.nytimes.com/1990/01/01/sports/...
```

At startup, `HeadlineData.loadTxt()` reads this file and stores each headline with `HeadlinesLogic.addHeadline`.

**Picking a round.** The game picks a category (or a random one), then a random date in that category, then a real headline from that date. Three fake headlines are added and the four options are shuffled.

**Making fake headlines.** `FakeHeadlineMaker` works like the Assignment 9 text generator. It reads the real headlines in the same category from within one year of the real headline and records, for every pair of words, which words came next (with `<S>` and `<E>` marking the start and end of a headline). To make a fake, it starts at `<S> <S>` and keeps picking a random next word until it reaches `<E>`. A fake is thrown out if it is shorter than 4 or longer than 15 words, an exact copy of a real headline, or a repeat of a fake already made. It gives up after 1,000 tries so the game can never freeze.

**Daily mode.** The random number generator is seeded with today's date plus the category name, so everyone playing the same category on the same day gets the same puzzle. Finished daily games are recorded in `played.txt` so each can only be played once per day.

**Score history.** Like Wordle, the number of games ending with each score (0–5 correct) is saved in `scores.txt`.

## Dataset

[Three Decades of New York Times Headlines](https://www.kaggle.com/datasets/johnbandy/new-york-times-headlines) by Jack Bandy on Kaggle, covering NYT articles from 1990 to 2020. We use the headline, publication date, section, and URL columns. Licensed under CC BY-NC-SA 4.0 (non-commercial use only); `data/headlines.txt` is a derived version shared under the same license.
