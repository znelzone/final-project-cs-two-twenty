//============================== CITATIONS ======================================

/*

Jradio buttons utilized in View for the sorting of various kinds of information pertaining to our RobloxGames Collection.
[11] “JRadioButton (Java Platform SE 8 ),” docs.oracle.com. https://docs.oracle.com/javase/8/docs/api/javax/swing/JRadioButton.html (accessed Nov. 27, 2026).

Swingworker used extensively in View.
[12] “SwingWorker (Java Platform SE 8 ),” Oracle.com, Dec. 04, 2024. https://docs.oracle.com/javase/8/docs/api/javax/swing/SwingWorker.html (accessed Nov. 10, 2026).

JTable was used to display game rankings, search results, and statistics in View.
[13] “JTable (Java Platform SE 8 ),” docs.oracle.com. https://docs.oracle.com/javase/8/docs/api/javax/swing/JTable.html (accessed Nov. 23, 2026).

Comparator used to do comparisons between the games for various stats. sortedByStat() method utilized comparator in view.
[14] Oracle, “Comparator (Java Platform SE 8 ),” Oracle.com, Sept. 11, 2019. https://docs.oracle.com/javase/8/docs/api/java/util/Comparator.html (accessed Nov. 27, 2026).

SortbyStat() method uses a HashMap to cache each game's calculated stats.
[15] Oracle, “HashMap (Java Platform SE 8 ),” Oracle.com, Sept. 11, 2019. https://docs.oracle.com/javase/8/docs/api/java/util/HashMap.html (accessed Nov. 29, 2026).

*/


//============================== CODE ===========================================

package edu.radford;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.FlowLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.BorderFactory;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Swing GUI that shows up to 500 Roblox games in a table
 * Search Bar allowing user to search game up by name
 * Displays the rank and name of game based on current players, total likes, or
 * like %
 * Button dedicated to Displaying info from highest to lowest or vise versa
 * Clicking a game shows its details and a graph of its history on the right.
 * 
 * @author Ulises Royal, Bradly Patton, Peyton Slusser, Zackary Nelson
 * 
 * @version 11-29-2026
 * @since 10-24-2026
 */

public class View implements ActionListener, PropertyChangeListener {
    // Options for num of games displayed and ways to sort games
    private static final int[] gameCounts = { 20, 50, 100, 500 };
    private static final String[] sortingHeaders = { "Current Players", "Likes", "Like %", "Visited" };
    private static final String[] sortingNames = { "Player Count", "Likes", "Likes to Dislikes", "Visited" };

    private JFrame frame = new JFrame("Roblox Top Games");
    private DefaultTableModel model = new DefaultTableModel(new String[] { "Rank", "Name", "Current players" }, 0) {
        @Override
        public boolean isCellEditable(int row, int coloumn) {
            return false;
        }
    };
    private JTable table = new JTable(model);
    private JButton orderButton = new JButton("Order: Highest to Lowest");
    private JTextField searchField = new JTextField(20);
    private JButton searchButton = new JButton("Search");
    private JLabel status = new JLabel("  Getting game data...");
    private JRadioButton[] sortButtons = new JRadioButton[sortingNames.length];
    private JRadioButton[] countButtons = new JRadioButton[gameCounts.length];

    // background work: first the saved games load, then every game is updated
    private SwingWorker<ArrayList<RobloxGame>, Void> worker;
    private SwingWorker<Void, Void> updateWorker;
    private RobloxDataRetriever retriever;

    // every game, the games currently in the table, and the games in the same order
    // as the table rows
    private ArrayList<RobloxGame> allGames = new ArrayList<>();
    private ArrayList<RobloxGame> games = new ArrayList<>();
    private ArrayList<RobloxGame> rowGames = new ArrayList<>();
    private boolean descending = true;

    private ArrayList<RobloxGame> pendingGames = new ArrayList<>();

    // keeps track of if background update is still running
    private boolean updateInProgress = true;

    // right side of the window: the clicked game's details and its history graph
    private JTextArea detailsArea = new JTextArea();
    private HistoricalGraphPanel graphPanel = new HistoricalGraphPanel();

    // ===================================================== CONSTRUCTOR =====================================================

    /**
     * Window shows while game data is loading
     * 
     * @since 11-25-2026
     */
    public View() {

        orderButton.setEnabled(false);
        orderButton.addActionListener(this);
        searchButton.addActionListener(e -> searchGame());
        searchField.addActionListener(e -> searchGame());
        // searching waits until the background update has finished
        searchButton.setEnabled(false);
        searchField.setEnabled(false);
        table.setFillsViewportHeight(true);

        // show the clicked game in the details window and the graph
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedGame();
            }
        });

        // Rank / Name / Value sizes (narrower now that the table shares the window)
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);

        // search bar: full width across the top, left-aligned to line up with the
        // option rows
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search for a Game by Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // sorting options
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.add(new JLabel("Sort By:"));
        ButtonGroup sortGroup = new ButtonGroup();

        for (int i = 0; i < sortingNames.length; i++) {
            sortButtons[i] = new JRadioButton(sortingNames[i], i == 0);
            sortButtons[i].setEnabled(false);
            sortButtons[i].addActionListener(this);
            sortGroup.add(sortButtons[i]);
            sortPanel.add(sortButtons[i]);
        }

        // Number of Games Displayed
        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        countPanel.add(new JLabel("Games Displayed"));
        ButtonGroup countGroup = new ButtonGroup();

        for (int i = 0; i < gameCounts.length; i++) {
            countButtons[i] = new JRadioButton(String.valueOf(gameCounts[i]), i == 0);
            countButtons[i].setEnabled(false);
            countButtons[i].addActionListener(this);
            countGroup.add(countButtons[i]);
            countPanel.add(countButtons[i]);
        }

        // order button (wrapped so it keeps its normal size instead of stretching)
        JPanel orderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        orderPanel.add(orderButton);

        JPanel choicesPanel = new JPanel(new GridLayout(3, 1));
        choicesPanel.add(sortPanel);
        choicesPanel.add(countPanel);
        choicesPanel.add(orderPanel);

        // LEFT SIDE: option buttons on top, table below
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(choicesPanel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // RIGHT SIDE, TOP: details of the clicked game
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setText("Select a game in the table to see its details and saved history.");
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Game Details"));

        // RIGHT SIDE, BOTTOM: history graph with buttons that switch what is graphed
        JButton playersButton = new JButton("Player Count");
        JButton likesButton = new JButton("Likes");
        playersButton.addActionListener(e -> graphPanel.setMetric(HistoricalGraphPanel.Metric.PLAYERS));
        likesButton.addActionListener(e -> graphPanel.setMetric(HistoricalGraphPanel.Metric.LIKES));

        JPanel metricPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        metricPanel.add(new JLabel("Graph:"));
        metricPanel.add(playersButton);
        metricPanel.add(likesButton);

        JPanel graphContainer = new JPanel(new BorderLayout());
        graphContainer.setBorder(BorderFactory.createTitledBorder("Game History"));
        graphContainer.add(metricPanel, BorderLayout.NORTH);
        graphContainer.add(graphPanel, BorderLayout.CENTER);

        // the details sit above the graph; the divider between them can be dragged
        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detailsScroll, graphContainer);
        rightSplit.setResizeWeight(0.45);
        rightSplit.setDividerLocation(300);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightSplit);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerLocation(600);

        frame.setLayout(new BorderLayout());
        frame.add(searchPanel, BorderLayout.NORTH);
        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        loadGames();
    }

    // ===================================================== METHODS =============================================================

    /**
     * Retrieves and sorts the saved game data
     * 
     * @since 11-27-2026
     */
    private void loadGames() {
        worker = new SwingWorker<ArrayList<RobloxGame>, Void>() {
            @Override
            protected ArrayList<RobloxGame> doInBackground() throws Exception {
                // loads the saved collection
                retriever = new RobloxDataRetriever();
                FileSort sorter = new FileSort();
                // sort by Player counter
                return sorter.sortByPlayers(retriever.getCollection());
            }
        };
        worker.addPropertyChangeListener(this);
        worker.execute();
    }

    /**
     * Updates every game in the background once the saved games are on screen.
     * Searching is turned back on when the update finishes.
     * 
     * @since 11-27-2026
     */
    private void startUpdate() {
        updateWorker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                retriever.updateAllGames();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();

                    status.setText("All game data updated!");

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Game update was interrupted.");

                } catch (ExecutionException ex) {
                    status.setText("Game update encountered an error.");
                    Debug.error(ex);

                } finally {
                    // The update worker has finished, even if it failed.
                    updateInProgress = false;

                    // Now it is safe to merge and save pending games.
                    mergePendingGames();

                    allGames = new ArrayList<>();

                    for (RobloxGame robloxGame : retriever.getCollection()) {
                        allGames.add(robloxGame);
                    }

                    refreshTable();
                }

            }
        };
        updateWorker.execute();
    }

    /**
     * Returns index of selected button in its group
     * 
     * @param buttons the button whos index is to be returned
     * @return the index of the button having been selected
     * @since 11-27-2026
     */
    private int selectedIndex(JRadioButton[] buttons) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].isSelected()) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Turns buttons on or off
     * 
     * @param enabled
     * @since 11-27-2026
     */
    private void setOptionsEnabled(boolean enabled) {
        for (JRadioButton b : sortButtons) {
            b.setEnabled(enabled);
        }
        for (JRadioButton b : countButtons) {
            b.setEnabled(enabled);
        }
    }

    /**
     * Shows the details and saved history of the game that was clicked
     * in the table, and graphs its history underneath.
     * 
     * @since 11-27-2026
     */
    private void showSelectedGame() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= rowGames.size()) {
            return;
        }

        RobloxGame game = rowGames.get(row);

        // copy the snapshots so a background update can't change the list while it is
        // being read
        ArrayList<RobloxDataHistory.Snapshot> snapshots = new ArrayList<>(game.getHistory().getSnapshots());

        StringBuilder text = new StringBuilder(game.getInfo());
        text.append("\n\nHistory (").append(snapshots.size()).append(" snapshots):\n");

        for (RobloxDataHistory.Snapshot snapshot : snapshots) {
            text.append(snapshot.formattedTime())
                    .append(" | Players: ").append(snapshot.playing())
                    .append(" | Up-Votes: ").append(snapshot.upVotes())
                    .append(" | Down-Votes: ").append(snapshot.downVotes())
                    .append(" | Rating % ").append(String.format("%.1f", snapshot.likeRatio()))
                    .append("\n");
        }

        detailsArea.setText(text.toString());
        detailsArea.setCaretPosition(0);

        graphPanel.setGame(game);
    }

    /**
     * Returns the number for currently selected sort choices
     * 
     * @param game
     * @param sortChoice
     * @return
     * @since 11-27-2026
     */
    private double statOf(RobloxGame game, int sortChoice) {
        if (sortChoice == 0) {
            return game.getPlaying();
        } else if (sortChoice == 1) {
            return game.getUpVotes();
        } else if (sortChoice == 3) {
            return game.getVisits();
        }
        return game.calcLikeToDislike(game.getUpVotes(), game.getDownVotes());
    }

    /**
     * Returns a copy of the given games sorted from lowest to highest by the
     * selected sort choice. Each game's value is read once before sorting so
     * a background update can't change values in the middle of the sort.
     * 
     * @param source     the games to sort
     * @param sortChoice the selected sort option
     * @return a sorted copy of the games
     * @since 11-27-2026
     */
    private ArrayList<RobloxGame> sortedByStat(ArrayList<RobloxGame> source, int sortChoice) {
        HashMap<RobloxGame, Double> stats = new HashMap<>();
        for (RobloxGame game : source) {
            stats.put(game, statOf(game, sortChoice));
        }
        ArrayList<RobloxGame> sorted = new ArrayList<>(source);
        sorted.sort(Comparator.comparingDouble(stats::get));
        return sorted;
    }

    /**
     * Fills in table using selected sort choice
     * Rank 1 is always highest game in that valute
     * Runs when a new buttons is clicked or order button is clicked
     * 
     * @since 11-27-2026
     */
    private void refreshTable() {
        int sortChoice = selectedIndex(sortButtons);
        int limit = gameCounts[selectedIndex(countButtons)];
        ArrayList<RobloxGame> sorted = sortedByStat(allGames, sortChoice);
        int from = Math.max(0, sorted.size() - limit);
        games = new ArrayList<>(sorted.subList(from, sorted.size()));
        fillTable(sortChoice);
        orderButton.setText(descending ? "Order: High to Low" : "Order: Low to High");
        status.setText("Displaying top " + games.size() + " games by " + sortingNames[sortChoice]);
    }

    /**
     * Puts the games in the games list into the table, highest or lowest first
     * depending on the order button.
     * 
     * @param sortChoice the selected sort option
     * @since 11-27-2026
     */
    private void fillTable(int sortChoice) {
        model.setRowCount(0);
        rowGames.clear();
        int size = games.size();
        if (descending) {
            for (int i = size - 1; i >= 0; i--) {
                addRow(i, size, sortChoice);
            }
        } else {
            for (int i = 0; i < size; i++) {
                addRow(i, size, sortChoice);
            }
        }
        table.getColumnModel().getColumn(2).setHeaderValue(sortingHeaders[sortChoice]);
        table.getTableHeader().repaint();
    }

    /**
     * adds an individual robloxgames info to the table.
     * 
     * @param index     the games index in the sorted games list
     * @param size      the total number of games being displayed
     * @param sortChoice teh selected statistice used for ranking
     * @since 11-27-2026
     */
    private void addRow(int index, int size, int sortChoice) {
        RobloxGame game = games.get(index);
        rowGames.add(game);
        int rank = size - index;
        String value;
        if (sortChoice == 2) {
            value = String.format("%.1f%%", statOf(game, sortChoice));
        } else {
            value = String.format("%,d", (long) statOf(game, sortChoice));
        }
        model.addRow(new Object[] { rank, game.getName(), value });
    }

    /**
     * Searchs the existing game and Roblox API for games matching
     * the users search request. New games are added to a pending
     * games list while the background search is progressing.
     * 
     * @since 11-27-2026
     */
    private void searchGame() {
        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a game name we can help you search for.");
            return;
        }

        searchButton.setEnabled(false);
        searchField.setEnabled(false);
        status.setText("Searching for \"" + query + "\"...");

        // Find existing matches before calling the api
        ArrayList<RobloxGame> results = new ArrayList<>();
        HashSet<Long> existingIDs = new HashSet<>();

        for (RobloxGame robloxGame : allGames) {
            existingIDs.add(robloxGame.getID());

            if (robloxGame.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(robloxGame);
            }
        }

        SwingWorker<ArrayList<RobloxGame>, Void> searchWorker = new SwingWorker<ArrayList<RobloxGame>, Void>() {
            @Override
            protected ArrayList<RobloxGame> doInBackground() throws Exception {
                return retriever.searchNewGames(query, existingIDs);
            }

            @Override
            protected void done() {
                try {
                    ArrayList<RobloxGame> newGames = get();

                    // keep newly discovered games pending
                    for (RobloxGame robloxGame : newGames) {
                        pendingGames.add(robloxGame);
                        results.add(robloxGame);
                    }

                    if (results.isEmpty()) {
                        status.setText("No games found for \"" + query + "\".");
                    } else {
                        showSearchResults(results, query);
                    }

                    if (!updateInProgress) {
                        mergePendingGames();
                    }

                } catch (Exception ex) {
                    status.setText("Search failed");
                    JOptionPane.showMessageDialog(frame, "Search failed: " + ex.getMessage());
                } finally {
                    searchButton.setEnabled(true);
                    searchField.setEnabled(true);
                }
            }
        };
        searchWorker.execute();
    }

    /**
     * Merges new games into the saved games collection.
     * 
     * @since 11-27-2026
     */
    private void mergePendingGames() {
        boolean addedGames = false;

        for (RobloxGame robloxGame : pendingGames) {

            // check to prevent duplicates form background updates
            if (retriever.getCollection().findByID(robloxGame.getID()) == null) {
                retriever.getCollection().addGame(robloxGame);
                addedGames = true;
            }
        }

        if (addedGames) {

            try {
                retriever.getCollection().save("robloxGames.dat");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Could not save the updtated game collection" + ex.getMessage());
            }

        }
        pendingGames.clear();
    }

    /**
     * Handles the case where a user has interacted with a button.
     * 
     * @param e the action caused by a button interaction
     * @since 11-27-2026
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == orderButton) {
            descending = !descending;
        }
        refreshTable();
    }

    /**
     * Listens for changes in the background events.
     * 
     * @param evt the property change event generated by swingworker
     * @since 11-27-2026
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!"state".equals(evt.getPropertyName())
                || evt.getNewValue() != SwingWorker.StateValue.DONE) {
            return;
        }

        // the saved collection has finished loading
        if (evt.getSource() == worker) {
            try {
                allGames = worker.get();

                // show the saved games immediately
                refreshTable();
                orderButton.setEnabled(true);
                setOptionsEnabled(true);

                searchButton.setEnabled(true);
                searchField.setEnabled(true);

                // then update every game in the background
                startUpdate();
            } catch (InterruptedException | ExecutionException ex) {
                status.setText("Could not load saved game data.");
                JOptionPane.showMessageDialog(frame, "Error loading games: " + ex.getMessage());
            }
        }
    }

    /**
     * Displays the results of a game search in a table.
     * 
     * @param results the games found by the search
     * @param query   text entered by user
     * @since 11-29-2026
     */
    private void showSearchResults(ArrayList<RobloxGame> results, String query) {
        int sortChoice = selectedIndex(sortButtons);

        // make newly found games part of the ranked list too
        for (RobloxGame game : results) {
            if (!allGames.contains(game)) {
                allGames.add(game);
            }
        }

        games = sortedByStat(results, sortChoice);
        fillTable(sortChoice);

        status.setText("Found " + games.size() + " game(s) for \"" + query
                + "\" - pick any sort option to return to the rankings");

        // a single result is shown in the details window right away
        if (games.size() == 1) {
            table.setRowSelectionInterval(0, 0);
        }
    }

}
