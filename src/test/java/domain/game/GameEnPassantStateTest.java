package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameEnPassantStateTest {

    // GEP13
    @Test
    public void EnPassant_SkipCapture_PawnRemainsAndOpportunityExpires() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        assertTrue(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
        game.movePiece(new Location(4, 7), new Location(5, 7));

        assertEquals(PieceColor.BLACK, game.getBoardSnapshot()[3][3].getColor());
        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    // GEP22
    @Test
    public void EnPassant_OpensRookLine_ReportsCheck() {
        Game game = gameWith(
                square(6, 7, new King(PieceColor.WHITE)),
                square(7, 3, new King(PieceColor.BLACK)),
                square(0, 3, new Rook(PieceColor.WHITE)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(5, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        assertFalse(game.isInCheck(PieceColor.BLACK));

        game.movePiece(new Location(4, 3), new Location(5, 2));

        assertNull(game.getBoardSnapshot()[3][5]);
        assertTrue(game.isInCheck(PieceColor.BLACK));
    }

    // GEP23
    @Test
    public void EnPassant_MoveThenSwitchTurn_ExactlyOnce() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        game.movePiece(new Location(4, 3), new Location(3, 2));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertEquals(PieceColor.WHITE, game.getBoardSnapshot()[2][3].getColor());
        assertNull(game.getBoardSnapshot()[3][3]);
        game.switchTurn();
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }
}
