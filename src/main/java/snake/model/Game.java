package snake.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The model of the game: the board, the rattlesnake, the food, the score,
 * the speed and the elapsed time, together with all the rules.
 * <p>
 * The rules:
 * <ul>
 * <li>The snake starts in the center of the board, two cells long, in a
 * randomly chosen direction.</li>
 * <li>There is exactly one piece of food on the board at a time, on a random
 * cell that is neither a stone nor covered by the snake.</li>
 * <li>When the head reaches the food, the snake grows by one cell, the score
 * increases by one, the snake becomes faster and new food appears.</li>
 * <li>The game is over when the snake runs into a stone, the edge of the
 * board or its own body. It is also over when the snake fills the whole
 * board, because there is no cell left for new food.</li>
 * </ul>
 * <p>
 * Time is measured in steps: the view calls {@link #step()} from a timer
 * and asks {@link #getDelayMs()} how long to wait before the next call.
 * Every successful step adds the current delay to {@link #getElapsedMillis()},
 * so the elapsed time is exact and can be tested without a real clock.
 * <p>
 * The class contains no Swing and no database code, so it can be tested
 * without a window.
 *
 * @see Rattlesnake
 * @see Board
 */
public class Game {

    /** The number of rows of a generated board. */
    public static final int DEFAULT_ROWS = 20;
    /** The number of columns of a generated board. */
    public static final int DEFAULT_COLS = 20;
    /** The number of stones of a generated board. */
    public static final int DEFAULT_STONES = 25;
    /** The time between two steps at the start, in milliseconds. */
    public static final int INITIAL_DELAY_MS = 200;
    /** How much shorter the delay becomes with every piece of food eaten. */
    public static final int SPEEDUP_MS = 5;
    /** The shortest possible delay, so the game stays playable. */
    public static final int MIN_DELAY_MS = 80;

    private final Board board;
    private final Random random;
    private final Rattlesnake snake;
    private Position food;
    private int score;
    private boolean over;
    private long elapsedMillis;

    /**
     * Creates a game on a newly generated board.
     */
    public Game() {
        this(new Random());
    }

    /**
     * Creates a game on a newly generated board of the default size, using
     * the given source of randomness for the stones, the starting direction
     * and the food.
     *
     * @param random the source of randomness; a seeded one makes the whole
     * game repeatable
     */
    public Game(Random random) {
        this(BoardGenerator.generate(DEFAULT_ROWS, DEFAULT_COLS, DEFAULT_STONES, random), random);
    }

    /**
     * Creates a game on the given board. The snake starts in the center of
     * the board in a random direction.
     *
     * @param board the board; the center and the cell behind it must be free
     * @param random the source of randomness for the starting direction and
     * the food
     * @throws IllegalArgumentException if the snake does not fit in the start
     * position
     */
    public Game(Board board, Random random) {
        this(board, random, Direction.values()[random.nextInt(Direction.values().length)]);
    }

    /**
     * Creates a game with a given starting direction. Package-private: the
     * tests use it to avoid depending on random numbers.
     *
     * @param board the board; the center and the cell behind it must be free
     * @param random the source of randomness for the food
     * @param startDirection the starting direction of the snake
     * @throws IllegalArgumentException if the snake does not fit in the start
     * position
     */
    Game(Board board, Random random, Direction startDirection) {
        Position head = board.center();
        if (!board.isFree(head) || !board.isFree(head.step(startDirection.opposite()))) {
            throw new IllegalArgumentException("The snake does not fit in the start position");
        }
        this.board = board;
        this.random = random;
        this.snake = new Rattlesnake(head, startDirection);
        placeFood();
    }

    /**
     * Returns the board.
     *
     * @return the terrain; the caller must not modify it
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the snake.
     *
     * @return the snake; the view only reads it, the game moves it
     */
    public Rattlesnake getSnake() {
        return snake;
    }

    /**
     * Returns the position of the food.
     *
     * @return the cell of the food, or {@code null} if the snake fills the
     * board and there is no food any more
     */
    public Position getFood() {
        return food;
    }

    /**
     * Returns the score.
     *
     * @return the number of pieces of food eaten so far
     */
    public int getScore() {
        return score;
    }

    /**
     * Tells whether the game has ended.
     *
     * @return {@code true} after a collision or when the board is full
     */
    public boolean isOver() {
        return over;
    }

    /**
     * Returns the time since the start of the game, measured in steps.
     *
     * @return the sum of the delays of all successful steps, in milliseconds
     */
    public long getElapsedMillis() {
        return elapsedMillis;
    }

    /**
     * Returns the time to wait before the next step. It shrinks with every
     * piece of food eaten, down to {@link #MIN_DELAY_MS}.
     *
     * @return the current delay in milliseconds
     */
    public int getDelayMs() {
        return Math.max(MIN_DELAY_MS, INITIAL_DELAY_MS - SPEEDUP_MS * score);
    }

    /**
     * Asks the snake to turn in the next step. It does nothing when the
     * game is over; see {@link Rattlesnake#turn(Direction)} for the rules.
     *
     * @param direction the wanted direction
     */
    public void turn(Direction direction) {
        if (!over) {
            snake.turn(direction);
        }
    }

    /**
     * Advances the game by one step. The snake moves one cell; if the cell
     * holds the food, the snake eats it. A step into a stone, the edge or the
     * snake's own body ends the game and the snake stays where it is. Does
     * nothing when the game is already over.
     */
    public void step() {
        if (over) {
            return;
        }
        Position next = snake.nextHead();
        boolean eats = next.equals(food);
        if (!board.isFree(next) || snake.wouldHitItself(eats)) {
            over = true;
            return;
        }
        snake.move(eats);
        elapsedMillis += getDelayMs();
        if (eats) {
            score++;
            placeFood();
        }
    }

    /**
     * Puts the food on a random cell that is free and not covered by the
     * snake. If there is no such cell, there is no food and the game is
     * over.
     */
    private void placeFood() {
        List<Position> candidates = new ArrayList<>();
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Position position = new Position(r, c);
                if (board.isFree(position) && !snake.occupies(position)) {
                    candidates.add(position);
                }
            }
        }
        if (candidates.isEmpty()) {
            food = null;
            over = true;
        } else {
            food = candidates.get(random.nextInt(candidates.size()));
        }
    }

    /**
     * Moves the food to a given cell. Package-private: the tests use it to
     * set up a situation without depending on random numbers.
     *
     * @param position the new position of the food
     */
    void setFood(Position position) {
        this.food = position;
    }
}