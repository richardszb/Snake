package snake.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import snake.model.Game;
import snake.model.HighScoreDto;
import snake.model.Leaderboard;
import snake.model.StorageException;

/**
 * The window: the other half of the <em>view</em>. It has the menu, the
 * status bar (score, length, elapsed time), the board ({@link GamePanel})
 * and the {@link Timer} that drives the game.
 * <p>
 * How the game runs:
 * <ol>
 * <li>The game waits until the first direction key is pressed. Then the
 * timer calls {@link Game#step()} and repaints the board. After
 * every step the timer delay is set to {@link Game#getDelayMs()}, so the
 * snake gets faster as it eats.</li>
 * <li>When the model says the game is over, the timer stops, a dialog asks
 * for the name, the result is saved through the {@link Leaderboard}, the
 * high scores are shown and a new game starts.</li>
 * <li>The <i>Game &gt; High scores</i> menu item shows the leaderboard at any
 * time (the game waits meanwhile), <i>Game &gt; New game</i> starts a new
 * game.</li>
 * </ol>
 * The view calls only the backend: the {@link Game} for the game and the
 * {@link Leaderboard} for the high scores, and gets DTOs. It sees no SQL and
 * no connection. If the database is not available, the leaderboard throws a
 * {@link StorageException}, the view shows a message, and the game stays
 * playable.
 */
public class SnakeGUI {

    /** The number of results shown on the leaderboard. */
    private static final int TOP = 10;

    private final JFrame frame;
    private final GamePanel gamePanel;
    private final JLabel scoreLabel = new JLabel();
    private final JLabel lengthLabel = new JLabel();
    private final JLabel timeLabel = new JLabel();
    private final Timer timer;
    /** The backend of the leaderboard. */
    private final Leaderboard leaderboard;
    /** The model. */
    private Game game;

    /**
     * Builds and shows the window, and starts the first game.
     *
     * @param leaderboard the backend of the leaderboard (the main method
     * connects it to the storage)
     */
    public SnakeGUI(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
        game = new Game();

        frame = new JFrame("Snake");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setJMenuBar(createMenuBar());

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        statusBar.add(scoreLabel);
        statusBar.add(lengthLabel);
        statusBar.add(timeLabel);
        frame.add(statusBar, BorderLayout.NORTH);

        gamePanel = new GamePanel(game);
        frame.add(gamePanel, BorderLayout.CENTER);

        timer = new Timer(game.getDelayMs(), e -> tick());
        // The game waits until the first direction key is pressed.
        gamePanel.setKeyPressListener(this::startIfWaiting);
        gamePanel.setWaitingForStart(true);

        refreshStatus();
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Starts the timer if the game is waiting. It is called after every
     * direction key press, so the first key press starts the game.
     */
    private void startIfWaiting() {
        if (!game.isOver() && !timer.isRunning()) {
            gamePanel.setWaitingForStart(false);
            timer.start();
        }
    }

    /**
     * Creates the menu bar: Game &gt; New game, High scores, Exit.
     */
    private JMenuBar createMenuBar() {
        // The shortcut key of the menu: Ctrl on Windows and Linux, Cmd on macOS.
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);

        JMenuItem newGame = new JMenuItem("New game");
        newGame.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcut));
        newGame.addActionListener(e -> newGame());
        gameMenu.add(newGame);

        JMenuItem highScoresItem = new JMenuItem("High scores");
        highScoresItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, shortcut));
        highScoresItem.addActionListener(e -> showHighScores());
        gameMenu.add(highScoresItem);

        gameMenu.addSeparator();
        JMenuItem exit = new JMenuItem("Exit");
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcut));
        exit.addActionListener(e -> System.exit(0));
        gameMenu.add(exit);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(gameMenu);
        return menuBar;
    }

    /**
     * One beat of the timer: the model steps, the view is updated, the delay
     * follows the speed of the snake, and at the end of the game the result is
     * saved and a new game starts.
     */
    private void tick() {
        game.step();
        timer.setDelay(game.getDelayMs());
        gamePanel.repaint();
        refreshStatus();
        if (game.isOver()) {
            timer.stop();
            gameOver();
        }
    }

    /**
     * Updates the labels of the status bar from the model.
     */
    private void refreshStatus() {
        scoreLabel.setText("Score: " + game.getScore());
        lengthLabel.setText("Length: " + game.getSnake().getLength());
        timeLabel.setText("Time: " + formatTime(game.getElapsedMillis()));
    }

    /**
     * Formats a time as minutes and seconds, for example {@code 1:05}.
     *
     * @param millis the time in milliseconds, not negative
     * @return the time as {@code m:ss}
     */
    static String formatTime(long millis) {
        long seconds = millis / 1000;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /**
     * The end of the game: asks for the name, saves the result, shows the
     * leaderboard and starts a new game.
     */
    private void gameOver() {
        String name = askName();
        if (name != null) {
            try {
                leaderboard.save(name, game.getScore());
            } catch (StorageException e) {
                showDatabaseError(e);
            }
        }
        showHighScores();
        newGame();
    }

    /**
     * Asks for the name until it is valid or the player chooses Cancel.
     *
     * @return the name, or {@code null} if the player does not want to save
     */
    private String askName() {
        String message = "Game over! You ate " + game.getScore() + " pieces of food in "
                + formatTime(game.getElapsedMillis()) + ".\nYour name:";
        while (true) {
            String name = JOptionPane.showInputDialog(frame, message, "Game over",
                    JOptionPane.PLAIN_MESSAGE);
            if (name == null) {
                return null;
            }
            if (Leaderboard.isValidName(name)) {
                return name.strip();
            }
            message = "Please enter a name (1-" + Leaderboard.MAX_NAME_LENGTH + " characters):";
        }
    }

    /**
     * Shows the leaderboard. The game waits while the window is open.
     */
    private void showHighScores() {
        boolean wasRunning = timer.isRunning();
        timer.stop();
        try {
            List<HighScoreDto> top = leaderboard.top(TOP);
            new HighScoresDialog(frame, top).setVisible(true);
        } catch (StorageException e) {
            showDatabaseError(e);
        }
        if (wasRunning) {
            timer.start();
        }
    }

    /**
     * Tells the player that the database is not available. The game goes on.
     */
    private void showDatabaseError(StorageException e) {
        JOptionPane.showMessageDialog(frame,
                "The database is not available:\n" + e.getMessage()
                + "\n\nIs the MySQL container running? (See Database.java.)",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Starts a new game on a newly generated board. The game waits for the
     * first direction key before it runs.
     */
    private void newGame() {
        game = new Game();
        gamePanel.setGame(game);
        frame.pack();
        refreshStatus();
        timer.setDelay(game.getDelayMs());
        timer.stop();
        gamePanel.setWaitingForStart(true);
    }

}