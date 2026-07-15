package org.batista.backbone;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Mazzo implements Serializable {
    // there was an error with inheritance
    private ArrayList<Carta> deck = new ArrayList<Carta>(40);
    // fuck this dynamic and static shit
    private int[][] tablePrint = new int[4][9];
    public Carta[][] table = new Carta[4][9]; // initial table
    private ArrayList<Carta> excludedForTheTurn = new ArrayList<Carta>(4);
    private final List<String> primitive = Arrays.asList("Spade", "Bastoni", "Coppe",
            "Denari");
    private final List<String> faces = Arrays.asList("Fante", "Donna", "Re");
    private ArrayList<Carta> kings = new ArrayList<Carta>();
    private ArrayList<Carta> indicesToRemember = new ArrayList<Carta>();
    private ArrayList<ArrayList<Carta>> perfectShitTable = new ArrayList<ArrayList<Carta>>();

    public ArrayList<Boolean> kingsRemoved = new ArrayList<Boolean>(4);

    private boolean kingsAdded = false; // no need tho
    private boolean otherType = false; // same

    public String Input = new String();

    public Mazzo() {}

    // stupid ass approach
    public boolean cardsUncovered() {
        int k = 0;
        for (ArrayList<Carta> a : perfectShitTable) {
            for (Carta c : a) {
                if (c != null) ++k;
            }
        }
        if (k == 39) return true;
        else return false;
    }

    public boolean checkIfExcluded() {
        if (excludedForTheTurn.isEmpty()) return true;
        else return false;
    }

    private void AllKnown() {
        String temp = "| ";
        for (int suca = 0; suca < indicesToRemember.size(); ++suca) {
            if (indicesToRemember.get(suca).getNameAndValue() != null) {
                temp += indicesToRemember.get(suca).getNameAndValue() + " | ";
            }
        }
        System.out.println("Known cards: " + temp);
    }

    public void create_the_table() {
        int i = 0;
        Random rng = new Random();
        int temp = 1;
        for (int f = 0; f < 4; ++f) {
            int t = rng.nextInt(deck.size() - temp); // on the start
            excludedForTheTurn.add(deck.get(t)); // 4 for this turn
            if (excludedForTheTurn.get(f).getName().contains("Re")) { kings.add(deck.get(t)); kingsAdded = true; }
            else { otherType = true; }
            deck.remove(t); // clearing that random position
            ++temp;
        }

        for (int r = 0; r < table.length; ++r) {
            for (int c = 0; c < table[0].length; ++c) {
                if (deck.get(i) == null) { ++i; continue; }
                table[r][c] = deck.get(i);
                ++i;
            }
        }
    }

    // i hate ts
    public void populateTheStateTable() {
        for (int i = 0; i < tablePrint.length; ++i) {
            for (int j = 0; j < tablePrint[0].length; ++j) {
                tablePrint[i][j] = 0;
            }
        }
    }

    // no need tbf
    public void clearTheExcluded() {
        excludedForTheTurn.clear();
    }

    public void clearThePerfectShitTable() {
        perfectShitTable.clear();
    }

    private void setTheCardToNull(int i) { excludedForTheTurn.set(i, null); }

    private Carta theInitialIndex() {
        return null;
    }

    private void excludeTheCard(int i) {
        excludedForTheTurn.remove(i);
    }

    private void printTheExcluded() {
        String temp = "| ";
        for (int suca = 0; suca < excludedForTheTurn.size(); ++suca) {
            if (excludedForTheTurn.get(suca).getNameAndValue() != null) {
                temp += excludedForTheTurn.get(suca).getNameAndValue() + " | ";
            }
        }
        System.out.println("Values of the excluded: " + temp);
    }

    public void excludeTheKingFromExcluded(int i) {
        setTheCardToNull(i);
    }

    // like if has kings then delete them, else keep the card
    private int[] indexKingsWereExcluded() {
        int[] times = {0};
        int i = 0;
        for (Carta k : kings) {
            if (excludedForTheTurn.contains(k)) times[i] = excludedForTheTurn.indexOf(k);
            ++i;
        }
        return times;
    }

    public void shuffle() {
        Random rng = new Random();
        int s = 0;

        while (s < deck.size()) {
            int from = rng.nextInt(deck.size());
            int to = rng.nextInt(deck.size());

            Carta temp = deck.get(from);
            deck.set(from, deck.get(to));
            deck.set(to, temp);

            ++s;
        }
    }

    public void populate() {
        int k = 0;
        for (String pr : primitive) { // 36
            for (int i = 0; i < 7; ++i) {
                deck.add(new Carta(pr, i + 1));
                ++k;
            }
        }

        for (String fa : faces) { //
            for (String pr : primitive) {
                deck.add(new Carta((fa + " di " + pr), 0));
                ++k;
            }

        }
    }

    // minus four left on the table
    public String openAll() {
        String g = "";
        for (int i = 0; i < table.length; ++i) {
            for (int j = 0; j < table[0].length; ++j) {
                g += table[i][j].getNameAndValue() + " ";
            }
            g += "\n";
        }
        return g;
    }


    public void getAllCards() {
        for (int i = 0; i < deck.size(); ++i) {
            deck.get(i).getNameAndValue();
            System.out.println();
        }
    }

    public void printTheStateList() {
        for (int i = 0; i < tablePrint.length; ++i) {
            for (int j = 0; j < tablePrint[0].length; ++j) {
                System.out.print(tablePrint[i][j]);
            }
            System.out.println();
        }
    }

    public boolean checkIfExists(Carta c) {
        String toFind = c.getName();
        for (Carta f : deck) {
            if (toFind.equals(f.getName())) {
                return true;
            }
        }
        return false;
    }

    public int indexOfTheCard(Carta c) {
        int i = 0;
        boolean found = false;
        while (i < deck.size() && !found) {
            if (deck.get(i) == c) {
                found = true;
                break;
            }
            ++i;
        }
        return i;
    }

    private int[] findTheRowOfTheSpecialCard(Carta k) {
        int[] rc = new int[2];
        if (k.getName().contains("Re di")) {
            rc[1] = 8;
            if (k.getName().contains("Spade")) rc[0] = 0;
            if (k.getName().contains("Coppe")) rc[0] = 2;
            if (k.getName().contains("Denari")) rc[0] = 3;
            if (k.getName().contains("Bastoni")) rc[0] = 1;
        }
        else if (k.getName().contains("Donna di")) {
            rc[1] = 7;
            if (k.getName().contains("Spade")) rc[0] = 0;
            if (k.getName().contains("Coppe")) rc[0] = 2;
            if (k.getName().contains("Denari")) rc[0] = 3;
            if (k.getName().contains("Bastoni")) rc[0] = 1;
        }
        else if (k.getName().contains("Fante di")) {
            rc[1] = 6;
            if (k.getName().contains("Spade")) rc[0] = 0;
            if (k.getName().contains("Coppe")) rc[0] = 2;
            if (k.getName().contains("Denari")) rc[0] = 3;
            if (k.getName().contains("Bastoni")) rc[0] = 1;
        }
        return rc;
    }

    private int[] findThePositionOfAnAverageCard(Carta toBeFound) {
        String name = toBeFound.getName();
        int value = toBeFound.getValue();

        int[] rc = new int[2];

        if (value == 0) rc[1] = value; // fuck
        else rc[1] = value - 1;
        // just because of the input +1
        // i fucking hate this approach
        // doesnt make sense. there are reS in all rows fuch
        if (name.equals("Spade")) rc[0] = 0; // row
        else if (name.equals("Coppe")) rc[0] = 2;
        else if (name.equals("Denari")) rc[0] = 3;
        else if (name.equals("Bastoni")) rc[0] = 1;
        else if (name.contains("di")) {
            rc = findTheRowOfTheSpecialCard(toBeFound);
        }

        return rc;
    }

    private int[] findCardPosition(Carta card) {
        String name = card.getName();
        int row = getSuitRow(name);
        int col = getColumn(name, card.getValue());

        return new int[]{row, col};
    }

    private int getSuitRow(String n) {
        if (n.contains("Spade")) return 0; // row
        if (n.contains("Bastoni")) return 1;
        if (n.contains("Coppe")) return 2;
        if (n.contains("Denari")) return 3;

        throw new IllegalArgumentException("Unknown suit: " + n);
    }


    private int getColumn(String n, int v) {
        if (n.contains("Fante")) return 6; // row
        if (n.contains("Donna")) return 7;
        if (n.contains("Re")) return 8;

        if (v == 0) return v;
        else return v - 1;
    }

    // fuuuuuuck
    // replace card on the array that corresponds to the values
    // of the inserted card. fucking replace card at the corresponding
    // position to mine. and remember its index to later have it open
    private void placeItBack(Carta oneToBePlaced, int i) {
        int[] rows_columns = findCardPosition(oneToBePlaced);
        System.out.println("At --> row: " + rows_columns[1] + " column: " + rows_columns[0]);
        excludedForTheTurn.set(i, table[rows_columns[0]][rows_columns[1]]); // replaces shit
        table[rows_columns[0]][rows_columns[1]] = oneToBePlaced; // sets the other to mine
        tablePrint[rows_columns[0]][rows_columns[1]] = 1; // somehow works
    }

    public void placeSomeExcludedToItsPosition(int input) {
        System.out.println("You chose the card: " + excludedForTheTurn.get((input) - 1).getNameAndValue());
        if (excludedForTheTurn.get((input) - 1).getName().contains("Re")) {
            excludeTheCard((input) - 1); // will be called if the opened card on the table
            kingsRemoved.add(true); // uuuuuupdate
            System.out.println("The card " + (input) + " was removed");
        }
        else {
            indicesToRemember.add(excludedForTheTurn.get((input) - 1));
            // finds the positiwon of the card, indexed through the excluded arraylist,
            // and creates the fucking table, one with the card, and one with the state. they r the same
            placeItBack(excludedForTheTurn.get((input) - 1), (input) - 1);
            // silly stuff
            // find its name and place to that correct spot
            // this card should be placed somewhere in the table array which would correspond
            // to its values. and keep it opened up
        }
    }

    public void populateTableWithUncoveredElements() {
        clearThePerfectShitTable();
        int iterate = 0;
        for (int r = 0; r < tablePrint.length; ++r) {
            ArrayList<Carta> column = new ArrayList<Carta>();
            for (int c = 0; c < tablePrint[0].length; ++c) {
                if (tablePrint[r][c] == 0) column.add(null);
                else if (tablePrint[r][c] == 1) {
                    Carta f = null;
                    for (Carta s : indicesToRemember) {
                        int[] rows_columns = findCardPosition(s);
                        if (iterate < indicesToRemember.size() && rows_columns[0] == r &&
                                rows_columns[1] == c) {
                            if (s.getName().contains("Re")) {
                                perfectShitTable.remove(s);
                                continue;
                            }
                            f = s;
                            // replace with the one from the table
                        }
                    }
                    column.add(f);
                }
            }
            perfectShitTable.add(column); // new row
        }
    }

    public void printTableWithUncoveredElements() {
        System.out.println();
        for (ArrayList<Carta> temp : perfectShitTable) {
            for (Carta j : temp) {
                if (j == null) System.out.print("[-]");
                else System.out.print("["+ j.getNameAndValue() + "]");
            }
            System.out.println();
        }
        System.out.println();
    }

    public int sizeOfTheTable() {
        return perfectShitTable.get(0).size() * perfectShitTable.size();
    }

    public int sizeOfTheExcluded() {
        return excludedForTheTurn.size();
    }

    public int amountOfKingsExcluded() {
        return kings.size();
    }

    public int amountOfExcludedCards() {
        return excludedForTheTurn.size();
    }

    public int amountOfTheCardsOnTheTable() {
        return table.length * table[0].length;
    }
}
