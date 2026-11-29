package edu.radford;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * A custom Swing JPanel that displays historical statistics
 * for an individual Roblox game.
 *
 * Displays historical player counts or likes over time using
 * snapshots stored in the RobloxDataHistory class.
 *
 * The graph is drawn using Java's Graphics2D class and
 * automatically redraws when the panel is resized.
 *
 * @author Peyton Slusser
 * @version 11-29-2026
 * @since 11-29-2026
 */

public class HistoricalGraphPanel extends JPanel {

    // The game whose historical information will be displayed
    private RobloxGame game;

    // Determines which statistic will be displayed
    public enum Metric {
        PLAYERS, LIKES
    }

    private Metric metric = Metric.PLAYERS;

    // Graph formatting
    private static final int LEFT_MARGIN = 80;
    private static final int RIGHT_MARGIN = 100;
    private static final int TOP_MARGIN = 60;
    private static final int BOTTOM_MARGIN = 65;

    /**
     * Constructs a HistoricalGraphPanel with no game chosen yet.
     * Use setGame to choose which game is graphed.
     */
    public HistoricalGraphPanel(){
        this(null);
    }


    /**
     * Constructs a HistoricalGraphPanel for a specific Roblox game.
     *
     * @param game the RobloxGame whose historical statistics will be displayed
     */
    public HistoricalGraphPanel(RobloxGame game) {
        this.game = game;

        setBackground(Color.WHITE);
        setPreferredSize(new java.awt.Dimension(750, 450));
    }

    /**
     * Changes which game is graphed an redraws the graph.
     * 
     * @param game the RobloxGame whose historical stats will be displayed
     */
    public void setGame(RobloxGame game){
        this.game = game;
        repaint();
    }


    /**
     * Changes the statistic displayed by the graph.
     *
     * @param metric the statistic to display (players or likes)
     */
    public void setMetric(Metric metric) {
        this.metric = metric;
        repaint();
    }

    /**
     * Draws the historical graph using the snapshots for the selected Roblox game.
     *
     * @param g the Graphics object used to draw the graph
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        try {
            // Improve the appearance of graph lines
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Display a message if no game has been chose yet
            if(game == null){
                g2.setColor(Color.BLACK);
                g2.drawString("Select a game in the table to see its history.", 30, 50);
                return;
            }


            // Retrieve historical snapshots
            ArrayList<RobloxDataHistory.Snapshot> snapshots =
                new ArrayList<>(game.getHistory().getSnapshots());

            // Display a message if no historical data exists
            if (snapshots.isEmpty()) {
                g2.setColor(Color.BLACK);
                g2.drawString("No historical data available.", 30, 50);
                return;
            }

            // Graph dimensions
            int left = LEFT_MARGIN;
            int right = getWidth() - RIGHT_MARGIN;
            int top = TOP_MARGIN;
            int bottom = getHeight() - BOTTOM_MARGIN;

            // Determine the largest recorded value
            int maximum = 0;

            for (RobloxDataHistory.Snapshot snapshot : snapshots) {
                int value = getValue(snapshot);
                maximum = Math.max(maximum, value);
            }

            // Avoid dividing by zero
            if (maximum == 0) {
                maximum = 1;
            }

            // Add some space above the highest value
            maximum = (int) Math.ceil(maximum * 1.10);

            // Draw graph title
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 14));

            String title = game.getName() +
                (metric == Metric.PLAYERS
                    ? " - Player Count History"
                    : " - Likes History");

            g2.drawString(title, left, 30);

            // Draw axes
            g2.setColor(Color.BLACK);
            g2.drawLine(left, top, left, bottom);
            g2.drawLine(left, bottom, right, bottom);

            // Draw horizontal grid lines and Y-axis labels
            g2.setFont(new Font("Arial", Font.PLAIN, 11));

            for (int i = 0; i <= 5; i++) {

                int y = bottom - (i * (bottom - top) / 5);

                int value = maximum * i / 5;

                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(left, y, right, y);

                g2.setColor(Color.BLACK);
                g2.drawString(
                    String.format("%,d", value),
                    5, y + 5
                );
            }

            // Draw axis labels
            g2.drawString(
                metric == Metric.PLAYERS ? "Players" : "Likes",
                5, top - 15
            );

            g2.drawString("Time", right - 15, bottom + 40);

            // Draw historical data points and connecting lines
            g2.setColor(new Color(40, 120, 220));
            g2.setStroke(new java.awt.BasicStroke(2.5f));

            for (int i = 0; i < snapshots.size(); i++) {

                RobloxDataHistory.Snapshot current = snapshots.get(i);

                int x = getX(i, snapshots.size(), left, right);

                int y = bottom - (int)(
                    (double) getValue(current) / maximum
                    * (bottom - top)
                );

                // Connect the current point to the previous point
                if (i > 0) {

                    RobloxDataHistory.Snapshot previous = snapshots.get(i - 1);

                    int previousX = getX(
                        i - 1, snapshots.size(), left, right
                    );

                    int previousY = bottom - (int)(
                        (double) getValue(previous) / maximum
                        * (bottom - top)
                    );

                    g2.drawLine(previousX, previousY, x, y);
                }

                // Draw the data point
                g2.fillOval(x - 4, y - 4, 8, 8);
            }

            // Draw date labels along the X-axis
            g2.setColor(Color.BLACK);

            DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM dd HH:mm");

            int labelCount = Math.min(5, snapshots.size());

            for (int i = 0; i < labelCount; i++) {

                int index = labelCount == 1
                    ? 0
                    : i * (snapshots.size() - 1) / (labelCount - 1);

                LocalDateTime time =
                    snapshots.get(index).nonFormattedTime();

                String date = time == null
                    ? "Unknown"
                    : time.format(formatter);

                int x = getX(index, snapshots.size(), left, right);

                int labelWidth = g2.getFontMetrics().stringWidth(date);
                int labelX = x - labelWidth / 2;
                //keep timestamtp completely inside the graph panel
                labelX = Math.max(left, Math.min(labelX, getWidth() - labelWidth - 10));
                g2.drawString(date, labelX, bottom + 20);
            }

        } finally {
            g2.dispose();
        }
    }

    /**
     * Retrieves the historical statistic from a snapshot.
     *
     * @param snapshot the historical snapshot
     * @return the player count or likes count
     */
    private int getValue(RobloxDataHistory.Snapshot snapshot) {

        if (metric == Metric.PLAYERS) {
            return snapshot.playing();
        }

        return snapshot.upVotes();
    }

    /**
     * Calculates the horizontal position of a historical data point.
     *
     * @param index the index of the snapshot
     * @param size the total number of snapshots
     * @param left the left boundary of the graph
     * @param right the right boundary of the graph
     * @return the horizontal pixel coordinate
     */
    private int getX(int index, int size, int left, int right) {

        if (size <= 1) {
            return (left + right) / 2;
        }

        return left + (int)(
            (double) index / (size - 1) * (right - left)
        );
    }
}