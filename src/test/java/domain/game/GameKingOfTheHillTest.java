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

    // KOH1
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

    // KOH2
    @Test
    public void InjectedBoard_DefaultsClassic() {
        Board board = boardWithKings(new Location(3, 4), new Location(7, 0));
        board.replacePiece(new Location(0, 7), new Rook(PieceColor.WHITE));
        assertEquals(GameResult.IN_PROGRESS, new Game(board).getResult());
    }

    // KOH4
    @Test
    public void KingOfTheHill_StandardStart_InProgress() {
        assertEquals(GameResult.IN_PROGRESS,
                new Game(GameMode.KING_OF_THE_HILL).getResult());
    }

    private static void play(Game game, Location from, Location to) {
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
    }

    private static Board boardWithKings(Location white, Location black) {
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.removePiece(new Location(column, row));
            }
        }
        board.replacePiece(white, new King(PieceColor.WHITE));
        board.replacePiece(black, new King(PieceColor.BLACK));
        return board;
    }

}
