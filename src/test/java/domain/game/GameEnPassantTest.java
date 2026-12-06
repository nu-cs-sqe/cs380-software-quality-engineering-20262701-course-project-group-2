package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameEnPassantTest {

    // GEP1
    @Test
    public void WhiteEnPassant_CapturesLeft() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        Location to = new Location(3, 2);

        assertTrue(game.getLegalMoves(from).contains(to));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);

        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceType.PAWN, board[2][3].getType());
        assertEquals(PieceColor.WHITE, board[2][3].getColor());
        assertNull(board[3][3]);
        assertNull(board[3][4]);
    }

    // GEP2
    @Test
    public void WhiteEnPassant_CapturesRight() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(5, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        Location to = new Location(5, 2);

        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceColor.WHITE, board[2][5].getColor());
        assertNull(board[3][5]);
        assertNull(board[3][4]);
    }

    // GEP3
    @Test
    public void BlackEnPassant_CapturesLeft() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 4, new Pawn(PieceColor.BLACK)),
                square(3, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(3, 6), new Location(3, 4));
        game.switchTurn();
        Location from = new Location(4, 4);
        Location to = new Location(3, 5);

        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceColor.BLACK, board[5][3].getColor());
        assertNull(board[4][3]);
        assertNull(board[4][4]);
    }

    // GEP4
    @Test
    public void BlackEnPassant_CapturesRight() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, 4, new Pawn(PieceColor.BLACK)),
                square(4, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(4, 6), new Location(4, 4));
        game.switchTurn();
        Location from = new Location(3, 4);
        Location to = new Location(4, 5);

        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceColor.BLACK, board[5][4].getColor());
        assertNull(board[4][4]);
        assertNull(board[4][3]);
    }

    // GEP19
    @Test
    public void EnPassant_ExposesWhiteKingToRook_NotPlayable() {
        Game game = gameWith(
                square(7, 3, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(0, 3, new Rook(PieceColor.BLACK)),
                square(6, 3, new Pawn(PieceColor.WHITE)),
                square(5, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        Location from = new Location(6, 3);
        Location to = new Location(5, 2);

        assertTrue(game.getLegalMoves(from).contains(to));
        assertFalse(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
    }

    // GEP20
    @Test
    public void EnPassant_RemovesCheckingPawn_Playable() {
        Game game = gameWith(
                square(4, 4, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        Location to = new Location(3, 2);

        assertTrue(game.isInCheck(PieceColor.WHITE));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        assertFalse(game.isInCheck(PieceColor.WHITE));
    }

    // GEP21
    @Test
    public void IsCheckmate_EnPassantOnlyEscape_ReturnFalse() {
        Game game = gameWith(
                square(4, 4, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK)),
                square(3, 0, new Rook(PieceColor.BLACK)),
                square(3, 5, new Pawn(PieceColor.WHITE)),
                square(3, 4, new Pawn(PieceColor.WHITE)),
                square(4, 5, new Pawn(PieceColor.WHITE)),
                square(5, 5, new Pawn(PieceColor.WHITE)),
                square(5, 4, new Pawn(PieceColor.WHITE)),
                square(5, 3, new Pawn(PieceColor.WHITE))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();

        assertTrue(game.isInCheck(PieceColor.WHITE));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(new Location(4, 3)),
                new Location(4, 3)).contains(new Location(3, 2)));
        assertFalse(game.isCheckmate(PieceColor.WHITE));
    }

    // GEP18
    @Test
    public void EnPassant_MoveQueries_DoNotChangeBoardOrHistory() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        Location target = new Location(3, 2);
        Piece[][] before = game.getBoardSnapshot();

        for (int i = 0; i < 3; i++) {
            assertTrue(game.getLegalMoves(from).contains(target));
            assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(target));
            game.isInCheck(PieceColor.WHITE);
            game.getBoardSnapshot();
        }

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        Piece[][] after = game.getBoardSnapshot();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (before[r][c] == null) {
                    assertNull(after[r][c]);
                } else {
                    assertEquals(before[r][c].getType(), after[r][c].getType());
                    assertEquals(before[r][c].getColor(), after[r][c].getColor());
                }
            }
        }
        assertTrue(game.getLegalMoves(from).contains(target));
    }

    // GEP9
    @Test
    public void EnPassant_AdjacentOneSquareAdvance_NoCandidate() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 2, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 2), new Location(3, 3));
        game.switchTurn();
        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    // GEP10
    @Test
    public void EnPassant_NoRecordedJump_NoCandidate() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 3, new Pawn(PieceColor.BLACK))
        );
        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    // GEP12
    @Test
    public void EnPassant_DelayedAttempt_IsExpired() {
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
        game.switchTurn();
        game.movePiece(new Location(4, 0), new Location(5, 0));
        game.switchTurn();

        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    // GEP15
    @Test
    public void EnPassant_TwoAdjacentPawns_OnlyLatestJumpEligible() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 3, new Pawn(PieceColor.BLACK)),
                square(5, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        assertFalse(game.getLegalMoves(from).contains(new Location(3, 2)));
        assertTrue(game.getLegalMoves(from).contains(new Location(5, 2)));

        game.movePiece(from, new Location(5, 2));
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceColor.BLACK, board[3][3].getColor());
        assertNull(board[3][5]);
    }

    // GEP14
    @Test
    public void EnPassant_TwoWhitePawns_BothCanCaptureSameJump() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(2, 3, new Pawn(PieceColor.WHITE)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Location target = new Location(3, 2);
        Location leftFrom = new Location(2, 3);
        Location rightFrom = new Location(4, 3);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(leftFrom), leftFrom).contains(target));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(rightFrom), rightFrom).contains(target));
    }

    // GEP16
    @Test
    public void EnPassant_NormalDiagonalCapture_NotChanged() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(5, 2, new Bishop(PieceColor.BLACK))
        );
        Location from = new Location(4, 3);
        Location to = new Location(5, 2);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceColor.WHITE, board[2][5].getColor());
        assertNull(board[3][4]);
    }

    // GEP17
    @Test
    public void EnPassant_BishopMovesToCrossedSquare_DoesNotCapture() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Bishop(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Location from = new Location(4, 3);
        Location to = new Location(3, 2);
        assertTrue(game.getLegalMoves(from).contains(to));
        game.movePiece(from, to);
        Piece[][] board = game.getBoardSnapshot();
        assertEquals(PieceType.BISHOP, board[2][3].getType());
        assertEquals(PieceColor.BLACK, board[3][3].getColor());
    }

    // GEP24
    @Test
    public void EnPassant_ExposesBlackKingToRook_NotPlayable() {
        Game game = gameWith(
                square(7, 4, new King(PieceColor.BLACK)),
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 4, new Rook(PieceColor.WHITE)),
                square(6, 4, new Pawn(PieceColor.BLACK)),
                square(5, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(5, 6), new Location(5, 4));
        game.switchTurn();
        Location from = new Location(6, 4);
        Location to = new Location(5, 5);
        assertTrue(game.getLegalMoves(from).contains(to));
        assertFalse(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
    }

    // GEP25
    @Test
    public void EnPassant_BlackRemovesCheckingPawn_Playable() {
        Game game = gameWith(
                square(4, 3, new King(PieceColor.BLACK)),
                square(0, 7, new King(PieceColor.WHITE)),
                square(4, 4, new Pawn(PieceColor.BLACK)),
                square(3, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(3, 6), new Location(3, 4));
        game.switchTurn();
        Location from = new Location(4, 4);
        Location to = new Location(3, 5);
        assertTrue(game.isInCheck(PieceColor.BLACK));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        assertFalse(game.isInCheck(PieceColor.BLACK));
    }

    // GEP5
    @Test
    public void EnPassant_WhiteOnAFile_OnlyInBoundsCapture() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(0, 3, new Pawn(PieceColor.WHITE)),
                square(1, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(1, 1), new Location(1, 3));
        game.switchTurn();
        Location from = new Location(0, 3);
        Set<Location> moves = game.getPlayableMoves(game.getLegalMoves(from), from);
        assertTrue(moves.contains(new Location(1, 2)));
        for (Location move : moves) {
            assertTrue(move.getColumn() >= 0 && move.getColumn() < 8);
        }
    }

    // GEP6
    @Test
    public void EnPassant_BlackOnHFile_OnlyInBoundsCapture() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(7, 4, new Pawn(PieceColor.BLACK)),
                square(6, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(6, 6), new Location(6, 4));
        game.switchTurn();
        Location from = new Location(7, 4);
        Set<Location> moves = game.getPlayableMoves(game.getLegalMoves(from), from);
        assertTrue(moves.contains(new Location(6, 5)));
        for (Location move : moves) {
            assertTrue(move.getColumn() >= 0 && move.getColumn() < 8);
        }
    }

    // GEP7
    @Test
    public void EnPassant_WhitePawnOnFourthRank_NoEnPassant() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 4, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        Set<Location> moves = game.getLegalMoves(new Location(4, 4));
        assertFalse(moves.contains(new Location(3, 2)));
        assertTrue(moves.contains(new Location(3, 3)));
    }

    // GEP8
    @Test
    public void EnPassant_BlackPawnOnFifthRank_NoEnPassant() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, 3, new Pawn(PieceColor.BLACK)),
                square(4, 6, new Pawn(PieceColor.WHITE))
        );
        game.movePiece(new Location(4, 6), new Location(4, 4));
        game.switchTurn();
        Set<Location> moves = game.getLegalMoves(new Location(3, 3));
        assertFalse(moves.contains(new Location(4, 5)));
        assertTrue(moves.contains(new Location(4, 4)));
    }

    // GEP11
    @Test
    public void EnPassant_JumpingPawnTwoFilesAway_NoEnPassant() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(2, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(2, 1), new Location(2, 3));
        game.switchTurn();
        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(2, 2)));
    }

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
