# cs62finalproject_headlinetrivia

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
