package snake.model;

import java.time.LocalDateTime;

/**
 * One row of the leaderboard as the <em>view</em> receives it: a DTO (data
 * transfer object). The {@link Leaderboard} builds it from a
 * {@link HighScore} and adds the rank, which the model does not store
 * because it is the result of the query, not a property of the row.
 * <p>
 * The DTO is the contract between the model and the view: the view only
 * reads it and knows nothing about the database or the model class. To save
 * a result, the view gives plain values to
 * {@link Leaderboard#save(String, int)} instead of sending a DTO back.
 *
 * @param rank the rank, starting at 1
 * @param name the name of the player
 * @param score the score: the number of pieces of food eaten
 * @param createdAt when the result was created
 * @see HighScore
 */
public record HighScoreDto(int rank, String name, int score, LocalDateTime createdAt) {

}