package com.ampr8.cmdrogue.game.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class HistoryLog {

    // Index of the current (latest) entry
    private int currentEntryIndex = 0;
    private HashMap<Integer, List<String>> history = new HashMap<>();

    private boolean consoleMode = true;

    public List<String> getLastEntry() {
        return history.get(currentEntryIndex);
    }

    public List<String> getEntriesAtIndex(int index) {
        return history.get(index);
    }

    public void setConsoleMode(boolean mode) {
        consoleMode = mode;
    }

    public HashMap<Integer, List<String>> getHistoryMap() {
        return history;
    }

    // --- NEW ENTRY ---

    public void newEntry(String entryString) {
        if (consoleMode) {
            com.ampr8.cmdrogue.game.core.CMDRogue.clearConsole();
            System.out.println(entryString);
        }

        List<String> newList = new ArrayList<>();
        newList.add(entryString);

        // increment index and store
        currentEntryIndex++;
        history.put(currentEntryIndex, newList);
    }

    // --- APPEND TO CURRENT ENTRY ---

    public void updateEntry(String update, Boolean writeUpdate) {
        List<String> currentEntry = history.get(currentEntryIndex);

        if (update != null && !update.isEmpty()) {
            if (writeUpdate && consoleMode) {
                System.out.println(update);
            }

            if (currentEntry == null) {
                currentEntry = new ArrayList<>();
            }

            currentEntry.add(update);
            history.put(currentEntryIndex, currentEntry);
        }
    }

    // --- WRITE FULL HISTORY (MOST RECENT FIRST) ---

    public String writeHistory() {
        com.ampr8.cmdrogue.game.core.CMDRogue.clearConsole();

        int label = currentEntryIndex;
        String message = "";

        for (int i = currentEntryIndex; i >= 1; i--) {
            List<String> entry = history.get(i);
            if (entry != null) {
                message += "\n\n       --------History Entry " + label + "--------\n";

                for (String line : entry) {
                    message += "\n" + line;
                }

                label--;
            }
        }

        return message;
    }

    public void clearHistory() {
        history.clear();
        currentEntryIndex = 0;
    }

    public String writeLastNEntries(int n) {
        com.ampr8.cmdrogue.game.core.CMDRogue.clearConsole();

        int label = currentEntryIndex;
        String message = "";

        for (int i = currentEntryIndex; i > currentEntryIndex - n && i >= 1; i--) {
            List<String> entry = history.get(i);
            if (entry != null) {
                message += "\n\n       --------History Entry " + label + "--------\n";

                for (String line : entry) {
                    message += "\n" + line;
                }

                label--;
            }
        }

        return message;
    }
}
