package snake.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.Test;
import snake.model.Board;
import snake.model.Direction;
import snake.model.Game;
import snake.model.Position;

/**
 * Tests of the {@link GamePanel} class without a window: the panel is drawn
 * onto an image and single pixels are checked, and the key actions are
 * called directly. The tests need no screen, so they also run on a server.
 */
public class GamePanelTest {

    /** A 5x5 board with a stone in the top right corner; the center is free. */
    private static Game newGame() {
        Board board = Board.parse(List.of(
                "....#",
                ".....",
                ".....",
                ".....",
                "....."));
        return new Game(board, new Random(1));
    }

    /** Draws the panel onto an image of its preferred size. */
    private static BufferedImage render(GamePanel panel) {
        Dimension size = panel.getPreferredSize();
        panel.setSize(size);
        BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        return image;
    }

    private static Color pixel(BufferedImage image, int x, int y) {
        return new Color(image.getRGB(x, y));
    }

    /** The panel is as big as the board: columns x CELL wide, rows x CELL high. */
    @Test
    public void preferredSizeFollowsTheBoard() {
        GamePanel panel = new GamePanel(newGame());
        assertEquals(new Dimension(5 * GamePanel.CELL, 5 * GamePanel.CELL), panel.getPreferredSize());
    }

    /** After setGame the panel is resized for the new board. */
    @Test
    public void setGameResizesThePanel() {
        GamePanel panel = new GamePanel(newGame());
        Board wide = Board.parse(List.of(".......", ".......", ".......", ".......", "......."));
        panel.setGame(new Game(wide, new Random(1)));
        assertEquals(new Dimension(7 * GamePanel.CELL, 5 * GamePanel.CELL), panel.getPreferredSize());
    }

    /** A stone is drawn in the stone color, an empty cell in a sand color. */
    @Test
    public void stonesAndSandAreDrawn() {
        BufferedImage image = render(new GamePanel(newGame()));
        assertEquals(GamePanel.STONE, pixel(image, 4 * GamePanel.CELL + 1, 1));
        assertEquals(GamePanel.SAND_LIGHT, pixel(image, 2, 2));
    }

    /** The food is drawn as a circle in the middle of its cell. */
    @Test
    public void foodIsDrawnInTheMiddleOfItsCell() {
        Game game = newGame();
        BufferedImage image = render(new GamePanel(game));
        Position food = game.getFood();
        int x = food.col() * GamePanel.CELL + GamePanel.CELL / 2;
        int y = food.row() * GamePanel.CELL + GamePanel.CELL / 2;
        assertEquals(GamePanel.FOOD, pixel(image, x, y));
    }

    /** The head and the tail (the rattle) of the snake have their own colors. */
    @Test
    public void snakeHeadAndRattleAreDrawn() {
        Game game = newGame();
        BufferedImage image = render(new GamePanel(game));
        Position head = game.getSnake().getHead();
        Position tail = game.getSnake().getTail();
        assertEquals(GamePanel.SNAKE_HEAD,
                pixel(image, head.col() * GamePanel.CELL + 3, head.row() * GamePanel.CELL + 3));
        assertEquals(GamePanel.RATTLE,
                pixel(image, tail.col() * GamePanel.CELL + 4, tail.row() * GamePanel.CELL + 4));
    }

    /** Drawing a finished game does not fail. */
    @Test
    public void gameOverScreenCanBeDrawn() {
        Game game = newGame();
        for (int i = 0; i < 10; i++) {
            game.step();
        }
        assertTrue(game.isOver());
        assertNotNull(render(new GamePanel(game)));
    }

    /** All eight keys (W/A/S/D and the arrows) are bound. */
    @Test
    public void allKeysAreBound() {
        GamePanel panel = new GamePanel(newGame());
        for (String key : List.of("W", "A", "S", "D", "UP", "DOWN", "LEFT", "RIGHT")) {
            Object name = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .get(KeyStroke.getKeyStroke("pressed " + key));
            assertNotNull(key, name);
            assertNotNull(key, panel.getActionMap().get(name));
        }
    }

    /** A key action asks the snake to turn: W turns it up, or D to the right if it moves vertically. */
    @Test
    public void keyActionTurnsTheSnake() {
        Game game = newGame();
        GamePanel panel = new GamePanel(game);
        Direction current = game.getSnake().getDirection();
        boolean vertical = current == Direction.UP || current == Direction.DOWN;
        String key = vertical ? "D" : "W";
        Direction expected = vertical ? Direction.RIGHT : Direction.UP;

        panel.getActionMap().get("turn-" + key).actionPerformed(null);

        assertEquals(game.getSnake().getHead().step(expected), game.getSnake().nextHead());
    }

    /** The key press listener is called after a key action. */
    @Test
    public void keyActionCallsTheListener() {
        GamePanel panel = new GamePanel(newGame());
        int[] calls = {0};
        panel.setKeyPressListener(() -> calls[0]++);

        panel.getActionMap().get("turn-W").actionPerformed(null);

        assertEquals(1, calls[0]);
    }

    /** The start hint can be drawn and does not cover the corner of the board. */
    @Test
    public void startHintCanBeDrawn() {
        GamePanel panel = new GamePanel(newGame());
        panel.setWaitingForStart(true);
        BufferedImage image = render(panel);
        assertEquals(GamePanel.SAND_LIGHT, pixel(image, 2, 2));
    }

}