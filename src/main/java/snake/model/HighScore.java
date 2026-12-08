package snake.model;

import java.time.LocalDateTime;

/**
 * One result on the leaderboard: the <em>model</em>. The leaderboard logic
 * ({@link Leaderboard}) and the storage ({@link HighScoreRepository}) work
 * with it. It is one row of the database table as a Java object, and the
 * columns match the fields one to one:
 * <pre>
 * name       VARCHAR(50)  -&gt;  String name
 * score      INTEGER      -&gt;  int score
 * created_at TIMESTAMP    -&gt;  LocalDateTime createdAt
 * </pre>
 * The view does not get this class but a {@link HighScoreDto} made from it,
 * so the model can change without touching the view.
 * <p>
 * It is a record because a result never changes after it is created.
 *
 * @param name the name of the player
 * @param score the score: the number of pieces of food eaten
 * @param createdAt when the result was created
 * @see HighScoreDto
 */
public record HighScore(String name, int score, LocalDateTime createdAt) {

}