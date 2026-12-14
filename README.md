# cs62finalproject_headlinetrivia

<<<<<<< HEAD
Headlines is a daily news trivia game inspired by the NYT Games (Wordle, Connections). Each round shows four headlines from the same category and year. One is a real New York Times headline; the other three are computer-generated fakes. Pick the real one.

## How to play

Pick a category: U.S. Politics, Science/Tech, International, Sports, Entertainment, Lifestyle, or Random (a different category each round).

Pick a mode:
Daily puzzle: everyone gets the same puzzle that day, and you can play each category once per day.

Practice: a new random game every time, as often as you want.

* Each game has 5 rounds. Type 1–4 to choose the headline you think is real.
* After each guess, the game shows the real headline, its date, and a link to the original article.
* At the end you get a shareable result and your score history:

Headlines - Sports - 2026-12-12 - 3/5
X0X00X

## How to run

From the project folder:

javac *.java
java Headlines

## Dataset license

The dataset is by Jack Bandy, licensed CC BY-NC-SA 4.0. It is downloaded at runtime and not included in this repository.

## How it works

Storing headlines. Headlines are stored in two maps:

byCategoryAndDate: category → date → list of headlines from that day
datesByCategory: category → list of dates that have headlines (used to pick a random date)

Loading the data. On the first run, DataDownloader fetches the dataset and unzips one CSV per year into data/raw/ (gitignored). Main.loadCsv reads each file, skips rows with a missing headline, a bad date, or a section we don't use, and stores each headline with HeadlinesLogic.addHeadline.

Picking a round. The game picks a category (or a random one), then a random date in that category, then a random real headline from that date. Three fake headlines are added and the four options are shuffled.

Making fake headlines. FakeHeadlineMaker works like the Assignment 9 text generator. It reads real headlines and records, for every pair of words, which words came next (with <S> and <E> marking the start and end of a headline). To make a fake, it starts at <S> <S> and keeps picking a random next word until it reaches <E>. A fake is thrown out if it is shorter than 4 or longer than 15 words, an exact copy of a real headline, or a repeat of a fake already made. It gives up after 1,000 tries so the game can never freeze.

Daily mode. The random number generator is seeded with today's date plus the category name, so everyone playing the same category on the same day gets the same puzzle. Finished daily games are recorded in played.txt so each can only be played once per day.

Score history. Like Wordle, the number of games ending with each score (0–5 correct) is saved in scores.txt.

## Dataset

Three Decades of New York Times Headlines by Jack Bandy on Kaggle, covering NYT articles from 1990 to 2020. We use the headline, publication date, section, and URL columns. Rows with a missing headline or section are skipped.
=======
Headline Trivia: a terminal game where you pick the one real New York Times headline out of 4 options, over 5 rounds.

## Running it

```bash
javac *.java
java Main
```

The headlines are already in `data/headlines.txt`, so no download is needed.

## Rebuilding the headline data (optional)

Only needed if you change `SECTION_TO_CATEGORY` in `Main.java`.

1. Download the dataset from https://www.kaggle.com/datasets/johnbandy/new-york-times-headlines
2. Unzip the CSVs (`new_york_times_stories_1990.csv` ... `new_york_times_stories_2020.csv`) into `data/raw/`
3. Run `java HeadlineData`

## Data credit

Headlines from "Three Decades of New York Times Headlines" by Jack Bandy on Kaggle, licensed under CC BY-NC-SA 4.0 (non-commercial use only).
>>>>>>> 15dfe0e9c0cee54aab7504ccc4e3b093c5370452
