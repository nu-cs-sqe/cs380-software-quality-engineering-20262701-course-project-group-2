package domain.game;

import domain.Game;
import domain.GameResult;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameOnStandardBoard;
import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameResultTest {

    @Test
    public void GetResult_NewGame_ReturnInProgress() {
        Game game = gameOnStandardBoard();

        GameResult expected = GameResult.IN_PROGRESS;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    @Test
    public void GetResult_BlackCheckmatedOnBlackTurn_ReturnWhiteWins() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, 1, new Pawn(PieceColor.BLACK)),
                square(4, 1, new Pawn(PieceColor.BLACK)),
                square(5, 1, new Pawn(PieceColor.BLACK)),
                square(7, 0, new Rook(PieceColor.WHITE)),
                square(7, 7, new King(PieceColor.WHITE))
        );
        game.switchTurn();

        GameResult expected = GameResult.WHITE_WINS;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    @Test
    public void GetResult_WhiteCheckmatedOnWhiteTurn_ReturnBlackWins() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(3, 6, new Pawn(PieceColor.WHITE)),
                square(4, 6, new Pawn(PieceColor.WHITE)),
                square(5, 6, new Pawn(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.BLACK)),
                square(7, 0, new King(PieceColor.BLACK))
        );

        GameResult expected = GameResult.BLACK_WINS;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    @Test
    public void GetResult_BlackStalematedOnBlackTurn_ReturnDrawStalemate() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 1, new King(PieceColor.WHITE)),
                square(1, 2, new Queen(PieceColor.WHITE))
        );
        game.switchTurn();

        GameResult expected = GameResult.DRAW_STALEMATE;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    @Test
    public void GetResult_OnlyKingsLeft_ReturnDrawDeadPosition() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK))
        );

        GameResult expected = GameResult.DRAW_DEAD_POSITION;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    @Test
    public void GetResult_SameSquareColorBishops_ReturnDrawDeadPosition() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 7, new Bishop(PieceColor.WHITE)),
                square(5, 0, new Bishop(PieceColor.BLACK))
        );

        assertEquals(GameResult.DRAW_DEAD_POSITION, game.getResult());
    }
}
