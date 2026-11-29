package edu.radford;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

//new imports
import java.awt.FlowLayout;
import java.awt.Font;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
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

//other new imports
import javax.swing.BorderFactory;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;

/**
 * Swing GUI that shows up to 500 Roblox games in a table
 * Search Bar allowing user to search game up by name
 * Displays the rank and name of game based on current players, total likes, or
 * like %
 * Button dedicated to Displaying info from highest to lowest or vise versa
 * 
 * @author Ulises Royal, Bradly Patton, Zackary Nelson
 * 
 * @version 11-29-2026
 * @since 10-24-2026
 */

public class View implements ActionListener, PropertyChangeListener {
    // Options for num of games displayed and ways to sort games
    private static final int[] gameCounts = { 20, 50, 100, 500 };
    private static final String[] sortingHeaders = { "Current Players", "Likes", "Like %", "Visited" };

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
    private JLabel status = new JLabel("Getting game data...");
    private static final String[] sortingNames = { "Player Count", "Likes", "Likes to Dislikes", "Visited" };
    private JRadioButton[] sortButtons = new JRadioButton[sortingNames.length];
    private JRadioButton[] countButtons = new JRadioButton[gameCounts.length];
    private SwingWorker<ArrayList<edu.radford.RobloxGame>, Void> worker;
    private ArrayList<edu.radford.RobloxGame> allGames = new ArrayList<>();
    private ArrayList<edu.radford.RobloxGame> games = new ArrayList<>();
    private boolean descending = true;

    //new fields
    private JTextArea detailsArea = new JTextArea();
    //the games in the same order as the table rows, so a clicked row maps to its game
    private ArrayList<RobloxGame> rowGames = new ArrayList<RobloxGame>();
    private RobloxDataRetriever retriever;

    // ===================================================== CONSTRUCTOR =====================================================

    /**
     * Window shows while game data is loading
     */
    public View() {
        
        orderButton.setEnabled(false);
        orderButton.addActionListener(this);
        searchButton.addActionListener(e -> searchGame());
        searchField.addActionListener(e -> searchGame());
        searchButton.setEnabled(false);
        searchField.setEnabled(false);
        table.setFillsViewportHeight(true);
        
        //show the clicked game in the details window
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) {
                showSelectedGame();
            }
        });

        // Rank / Name / Value sizes (narrower now tha the table shares the window)
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);

        //search bar: full width accross the top, left-aligned to line up with the option rows
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search for a Game by Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        //sorting options
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.add(new JLabel("Sort By:"));
        ButtonGroup sortGroup = new ButtonGroup();

        for (int i = 0; i < sortingNames.length; i++){
            sortButtons[i] = new JRadioButton(sortingNames[i], i == 0);
            sortButtons[i].setEnabled(false);
            sortButtons[i].addActionListener(this);
            sortGroup.add(sortButtons[i]);
            sortPanel.add(sortButtons[i]);
        }

        //Number of Games Displayed
        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        countPanel.add(new JLabel("Games Displayed"));
        ButtonGroup countGroup = new ButtonGroup();

        for (int i = 0; i < gameCounts.length; i++){
            countButtons[i] = new JRadioButton(String.valueOf(gameCounts[i]), i == 0);
            countButtons[i].setEnabled(false);
            countButtons[i].addActionListener(this);
            countGroup.add(countButtons[i]);
            countPanel.add(countButtons[i]);
        }

        //order buttons (wrapped so it keeps its normal size instead of stretching)
        JPanel orderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        orderPanel.add(orderButton);

        JPanel choicesPanel = new JPanel(new GridLayout(3,1));
        choicesPanel.add(sortPanel);
        choicesPanel.add(countPanel);
        choicesPanel.add(orderPanel);

        //LEFT SIDE: Option buttons on top, table bellow
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(choicesPanel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // RIGHT SIDE: details window for individual game

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setText("Select a game in the table to see its details and saved history:");
        JScrollPane rightScroll = new JScrollPane(detailsArea);
        rightScroll.setBorder(BorderFactory.createTitledBorder("Game Details"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightScroll);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerLocation(600);

        frame.setLayout(new BorderLayout());
        frame.add(searchPanel, BorderLayout.NORTH);
        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1150,600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        loadGames();
    }

    // ===================================================== METHODS =============================================================

    /**
     * Retrieves and sorts game data
     */
    private void loadGames() {
        worker = new SwingWorker<ArrayList<RobloxGame>,Void>() {
            @Override 
            protected ArrayList<RobloxGame> doInBackground() throws Exception{
                retriever = new RobloxDataRetriever();
                FileSort sorter = new FileSort();
                //sort by Player counter
                return sorter.sortByPlayers(retriever.getCollection());
            }
        };
        worker.addPropertyChangeListener(this);
        worker.execute();
    }

    /**
     * Returns index of selected button in its group
     * 
     * @param buttons
     * @return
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
     */
    private void setOptionsEnabled(boolean enabled) {
        for (JRadioButton b : sortButtons) {
            b.setEnabled(enabled);
        }
        for (JRadioButton b : countButtons) {
            b.setEnabled(enabled);
        }
    }

    private void showSelectedGame(){
        int row = table.getSelectedRow();
        if(row < 0 || row >= rowGames.size()){
            return;
        }

        RobloxGame game = rowGames.get(row);
        RobloxDataHistory history = game.getHistory();

        StringBuilder text = new StringBuilder(game.getInfo());
        text.append("\n\nHistory (").append(history.size()).append(" snapshots):\n");

        for(RobloxDataHistory.Snapshot snapshot : history.getSnapshots()){
            text.append(snapshot.formattedTime())
            .append(" | Players: ").append(snapshot.playing())
            .append(" | Up-Votes: ").append(snapshot.upVotes())
            .append(" | Down-Votes: ").append(snapshot.downVotes())
            .append(" | Rating % ").append(String.format("%.1f", snapshot.likeRatio()))
            .append("\n");
        }

        detailsArea.setText(text.toString());
        detailsArea.setCaretPosition(0);
    }



    /**
     * Returns the number for currently selected sort choices
     * 
     * @param game
     * @param sortChoice
     * @return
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
     * Fills in table using selected sort choice
     * Rank 1 is always highest game in that valute
     * Runs when a new buttons is clicked or order button is clicked
     */

    private void refreshTable() {
        int sortChoice = selectedIndex(sortButtons);
        int limit = gameCounts[selectedIndex(countButtons)];
        ArrayList<RobloxGame> sorted = new ArrayList<>(allGames);
        sorted.sort(Comparator.comparingDouble(g -> statOf(g, sortChoice)));
        int from = Math.max(0, sorted.size() - limit);
        games = new ArrayList<>(sorted.subList(from, sorted.size()));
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
        orderButton.setText(descending ? "Order: High to Low" : "Order: Low to High");
        status.setText("Displaying top " + size + " games by " + sortingNames[sortChoice]);
    }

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
     * Search bar function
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

    SwingWorker<ArrayList<RobloxGame>, Void> searchWorker = new SwingWorker<ArrayList<RobloxGame>, Void>() {
        @Override
        protected ArrayList<RobloxGame> doInBackground() throws Exception {
            return retriever.searchAndAddGames(query);
        }

        @Override
        protected void done() {
            try {
                ArrayList<RobloxGame> results = get();
                if (results.isEmpty()) {
                    status.setText("No games found for \"" + query + "\".");
                } else {
                    showSearchResults(results, query);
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
     * Order Button functions
     */

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == orderButton) {
            descending = !descending;
        }
        refreshTable();
    }

    /**
     * Fills table after loading
     * Enables buttons
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
       if ("state".equals(evt.getPropertyName())
        && evt.getNewValue() == SwingWorker.StateValue.DONE){
            try{
                allGames = worker.get();
                Debug.println("Successful requests: " + retriever.getNumOfSuccessfulRequests());
                Debug.println("429 Too Many Requests: " + retriever.getNumOfTooManyRequests());
                refreshTable();
                orderButton.setEnabled(true);
                setOptionsEnabled(true);
                searchButton.setEnabled(true);
                searchField.setEnabled(true);
            } catch (InterruptedException | ExecutionException ex){
                status.setText("Could not load game data");
                JOptionPane.showMessageDialog(frame, "Error loading games: " + ex.getMessage());
            }
        }
    }

    /**
     * Replaces the table's contents with the games found by a search.
     * 
     * @param results the games found by the search
     * @param querry the text that was searched for
     */
    private void showSearchResults(ArrayList<RobloxGame> results, String querry){
        int sortChoice = selectedIndex(sortButtons);

        //make newly found games part of the ranked list too
        for(RobloxGame game : results){
            if(!allGames.contains(game)){
                allGames.add(game);
            }
        }

        ArrayList<RobloxGame> sorted = new ArrayList<>(results);
        sorted.sort(Comparator.comparingDouble(g -> statOf(g, sortChoice)));
        games = sorted;

        model.setRowCount(0);
        rowGames.clear();
        int size = games.size();
        if (descending){
            for(int i = size -1; i >= 0; i--){
                addRow(i, size, sortChoice);
            }
        } else {
            for (int i = 0; i < size; i++){
                addRow(i, size, sortChoice);
            }
        }

        table.getColumnModel().getColumn(2).setHeaderValue(sortingHeaders[sortChoice]);
        table.getTableHeader().repaint();
        status.setText("Found " + size + " game(s) for \"" + querry
            + "\" - pick any sort option to return to the rankings");
        
        //a single result is shown in the default window right away
        if (size == 1){
            table.setRowSelectionInterval(0,0);
        }
    }

}
