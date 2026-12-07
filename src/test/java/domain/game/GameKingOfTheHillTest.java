package domain.game;

import domain.Board;
import domain.Game;
import domain.GameMode;
import domain.GameResult;
import domain.Location;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameKingOfTheHillTest {

    @Test
    public void DefaultGame_RemainsClassic() {
        Game game = new Game();
        play(game, new Location(4, 6), new Location(4, 5));
        play(game, new Location(0, 1), new Location(0, 2));
        play(game, new Location(4, 5), new Location(4, 4));
        play(game, new Location(0, 2), new Location(0, 3));
        play(game, new Location(4, 4), new Location(4, 3));
        play(game, new Location(0, 3), new Location(0, 4));
        play(game, new Location(4, 7), new Location(4, 6));
        play(game, new Location(7, 1), new Location(7, 2));
        play(game, new Location(4, 6), new Location(4, 5));
        play(game, new Location(7, 2), new Location(7, 3));
        play(game, new Location(4, 5), new Location(4, 4));
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    private static void play(Game game, Location from, Location to) {
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
    }

}
