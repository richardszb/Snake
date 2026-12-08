package snake.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import snake.model.Board;
import snake.model.Direction;
import snake.model.Game;
import snake.model.Position;
import snake.model.Tile;

/**
 * Draws the board and handles the keyboard: one half of the <em>view</em>.
 * <p>
 * {@link #paintComponent(Graphics)} draws the state of the {@link Game} with
 * basic graphics, {@link #CELL} x {@link #CELL} pixels per cell: sand, stones,
 * the food, and the snake (the head with eyes, the body, and the rattle at the
 * tail). The panel keeps no game state of its own: everything comes from the
 * model, and the timer of the window asks for a repaint after every step.
 * <p>
 * The keyboard uses <b>key bindings</b> (an {@code InputMap} and an
 * {@code ActionMap}) in {@code WHEN_IN_FOCUSED_WINDOW} mode, so the keys work
 * wherever the focus is inside the window. W/A/S/D is the required layout, the
 * arrow keys are an extra. A key press only <em>asks</em> the snake to turn
 * ({@link Game#turn(Direction)}); the turn happens in one of the next steps.
 * After every press a listener is called, which the window uses to start the
 * game with the first key. Until then a hint is shown.
 *
 * @see Game
 */
@SuppressWarnings("serial") // JPanel is Serializable, but the panel is never saved
public final class GamePanel extends JPanel {

    /** The size of one cell in pixels. */
    public static final int CELL = 28;

    static final Color SAND_LIGHT = new Color(0xE8, 0xC9, 0x87);
    static final Color SAND_DARK = new Color(0xDD, 0xBB, 0x77);
    static final Color STONE = new Color(0x6B, 0x5B, 0x4B);
    static final Color STONE_LIGHT = new Color(0x8A, 0x78, 0x66);
    static final Color FOOD = new Color(0xD3, 0x2F, 0x2F);
    static final Color SNAKE_BODY = new Color(0x2E, 0x7D, 0x32);
    static final Color SNAKE_HEAD = new Color(0x1B, 0x5E, 0x20);
    static final Color RATTLE = new Color(0x8D, 0x6E, 0x63);
    private static final Color EYE = Color.WHITE;
    private static final Color PUPIL = Color.BLACK;
    private static final Color OVERLAY = new Color(0, 0, 0, 120);

    /** Key name -> direction (W/A/S/D and the arrow keys). */
    private static final Map<String, Direction> KEYS = Map.of(
            "W", Direction.UP, "UP", Direction.UP,
            "S", Direction.DOWN, "DOWN", Direction.DOWN,
            "A", Direction.LEFT, "LEFT", Direction.LEFT,
            "D", Direction.RIGHT, "RIGHT", Direction.RIGHT);

    /** The model. It is replaced when a new game starts ({@link #setGame(Game)}). */
    private Game game;
    /** Called after every direction key press; the window uses it to start the game. */
    private Runnable keyPressListener;
    /** Whether the "press a key to start" hint is shown. */
    private boolean waitingForStart;

    /**
     * Creates the panel for a game and binds the keys.
     *
     * @param game the game to draw and control
     */
    public GamePanel(Game game) {
        this.game = game;
        updatePreferredSize();
        bindKeys();
    }

    /**
     * Starts drawing and controlling a new game.
     *
     * @param game the new game
     */
    public void setGame(Game game) {
        this.game = game;
        updatePreferredSize();
        repaint();
    }

    /**
     * Sets what happens after a direction key is pressed. The window uses it
     * to start the game with the first key press.
     *
     * @param listener the code to run after every direction key press, may be
     * {@code null}
     */
    public void setKeyPressListener(Runnable listener) {
        this.keyPressListener = listener;
    }

    /**
     * Turns the "press a key to start" hint on or off.
     *
     * @param waiting {@code true} while the game waits for the first key
     */
    public void setWaitingForStart(boolean waiting) {
        this.waitingForStart = waiting;
        repaint();
    }

    /**
     * Sets the size of the panel to fit the board of the current game. The
     * window calls it after a new game and then packs itself again.
     */
    public void updatePreferredSize() {
        Board board = game.getBoard();
        setPreferredSize(new Dimension(board.getCols() * CELL, board.getRows() * CELL));
    }

    /**
     * Binds every key of {@link #KEYS} to an action that asks the game to
     * turn the snake.
     */
    private void bindKeys() {
        for (Map.Entry<String, Direction> entry : KEYS.entrySet()) {
            String key = entry.getKey();
            Direction direction = entry.getValue();
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("pressed " + key), "turn-" + key);
            getActionMap().put("turn-" + key, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    game.turn(direction);
                    if (keyPressListener != null) {
                        keyPressListener.run();
                    }
                }
            });
        }
    }

    /**
     * Draws the whole board: the cells, the food, the snake and, when the
     * game is over, a "GAME OVER" text.
     *
     * @param g the graphics to draw on
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Board board = game.getBoard();
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                drawTile(g2, new Position(row, col));
            }
        }
        if (game.getFood() != null) {
            drawFood(g2, game.getFood());
        }
        drawSnake(g2);
        if (game.isOver()) {
            drawGameOver(g2);
        } else if (waitingForStart) {
            drawStartHint(g2);
        }
    }

    /**
     * Writes the hint "Press W/A/S/D or an arrow key to start" on a dark
     * band in the middle of the board.
     */
    private void drawStartHint(Graphics2D g2) {
        String text = "Press W/A/S/D or an arrow key to start";
        g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
        FontMetrics metrics = g2.getFontMetrics();
        int bandHeight = metrics.getHeight() + 16;
        int y = (getHeight() - bandHeight) / 2;
        g2.setColor(OVERLAY);
        g2.fillRect(0, y, getWidth(), bandHeight);
        g2.setColor(Color.WHITE);
        g2.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2, y + 8 + metrics.getAscent());
    }

    /**
     * Draws one cell of the terrain: a stone, or sand in a checkerboard
     * pattern so the cells are visible.
     */
    private void drawTile(Graphics2D g2, Position position) {
        int x = position.col() * CELL;
        int y = position.row() * CELL;
        if (game.getBoard().getTile(position) == Tile.STONE) {
            g2.setColor(STONE);
            g2.fillRect(x, y, CELL, CELL);
            g2.setColor(STONE_LIGHT);
            g2.fillRect(x + 3, y + 3, CELL - 6, CELL - 6);
        } else {
            g2.setColor((position.row() + position.col()) % 2 == 0 ? SAND_LIGHT : SAND_DARK);
            g2.fillRect(x, y, CELL, CELL);
        }
    }

    /**
     * Draws the food as a red circle in the middle of its cell.
     */
    private void drawFood(Graphics2D g2, Position food) {
        int d = CELL * 2 / 3;
        g2.setColor(FOOD);
        g2.fillOval(food.col() * CELL + (CELL - d) / 2, food.row() * CELL + (CELL - d) / 2, d, d);
    }

    /**
     * Draws the snake: the body cells, the rattle (the last cell) and the
     * head with two eyes that look in the direction of the snake.
     */
    private void drawSnake(Graphics2D g2) {
        List<Position> body = game.getSnake().getBody();
        for (int i = body.size() - 1; i >= 1; i--) {
            Position p = body.get(i);
            g2.setColor(i == body.size() - 1 ? RATTLE : SNAKE_BODY);
            g2.fillRoundRect(p.col() * CELL + 2, p.row() * CELL + 2, CELL - 4, CELL - 4, 8, 8);
        }
        Position head = body.get(0);
        g2.setColor(SNAKE_HEAD);
        g2.fillRoundRect(head.col() * CELL + 1, head.row() * CELL + 1, CELL - 2, CELL - 2, 10, 10);
        drawEyes(g2, head, game.getSnake().getDirection());
    }

    /**
     * Draws the two eyes on the head, in front of the middle of the cell in
     * the given direction.
     */
    private void drawEyes(Graphics2D g2, Position head, Direction direction) {
        int cx = head.col() * CELL + CELL / 2 + direction.getDCol() * 5;
        int cy = head.row() * CELL + CELL / 2 + direction.getDRow() * 5;
        // The eyes are side by side, perpendicular to the direction.
        int sideX = Math.abs(direction.getDRow()) * 5;
        int sideY = Math.abs(direction.getDCol()) * 5;
        for (int sign = -1; sign <= 1; sign += 2) {
            int ex = cx + sign * sideX;
            int ey = cy + sign * sideY;
            g2.setColor(EYE);
            g2.fillOval(ex - 3, ey - 3, 7, 7);
            g2.setColor(PUPIL);
            g2.fillOval(ex - 1, ey - 1, 3, 3);
        }
    }

    /**
     * Darkens the board and writes "GAME OVER" in the middle.
     */
    private void drawGameOver(Graphics2D g2) {
        g2.setColor(OVERLAY);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Color.WHITE);
        g2.setFont(getFont().deriveFont(Font.BOLD, 32f));
        FontMetrics metrics = g2.getFontMetrics();
        String text = "GAME OVER";
        g2.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2,
                getHeight() / 2 + metrics.getAscent() / 2);
    }

}