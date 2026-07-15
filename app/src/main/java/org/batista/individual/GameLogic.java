package org.batista.individual;

import org.batista.backbone.Mazzo;

import java.io.Serializable;

public class GameLogic implements Serializable {
    public boolean allCardsUncovered = false;
    public boolean allKingsRemoved = false;
    public boolean allExcludedCleared = false;

    public boolean doIendIt = false;
    public boolean now = false;
    public boolean startOfTheGame = false; // has to be remembered fhch
    public int roundNum = 1;
    private Mazzo m;

    public GameLogic() {
        m = new Mazzo();
    }

    public void endTheGame() {
        checkIfKingsRemoved();
        checkIfAllCardsUncovered();
        chechIfExcludedIsCleared();
        if (allCardsUncovered || allKingsRemoved || allExcludedCleared) {
            doIendIt = true;
        }
    }

    public void initTheGameLogic() {
        m.populate();
        m.shuffle();
        m.create_the_table();
        m.populateTheStateTable();
    }

    public void playWithOneExcluded(int input) {
        m.placeSomeExcludedToItsPosition(input);
    }


   public void incrementRound() {
        ++roundNum;
   }

    public Mazzo initialized() {
        return m;
    }

    public void printTheState() {
        System.out.println("\nThe state list:");
        m.printTheStateList();
    }

    public void updateUncoveredTable() {
        m.populateTableWithUncoveredElements();
        System.out.println("The size of the table is: " + m.sizeOfTheTable());
    }

    public void printUncoveredTable() {
        m.printTableWithUncoveredElements();
    }

    public void clearTheTable() {
        m.clearThePerfectShitTable();
    }

    public void checkIfKingsRemoved() {
        int i = 0;
        for (boolean k : m.kingsRemoved) if (k) ++i;
        if (i == 3) allKingsRemoved = true;
    }

    public void checkIfAllCardsUncovered() {
        if (m.cardsUncovered()) {
            allCardsUncovered = true;
        }
    }

    public void chechIfExcludedIsCleared() {
        if (m.checkIfExcluded()) {
            allExcludedCleared = true;
        }
    }
}
