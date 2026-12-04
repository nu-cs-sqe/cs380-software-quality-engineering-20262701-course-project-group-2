package domain.game;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GamePromotionIntegrationTest {

    // PPG26
    @Test
    public void PromotePawn_AfterWhiteCapture_ReplaceCapturedSquare() {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(4, 1));
        board.movePiece(new Location(0, 0), new Location(5, 0));
        Game game = new Game(board);
        Location from = new Location(4, 1);
        Location to = new Location(5, 0);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        assertPiece(game.getBoardSnapshot()[0][5], PieceType.ROOK, PieceColor.BLACK);
        final int beforeCount = countPieces(game.getBoardSnapshot());

        game.movePiece(from, to);

        Piece[][] afterCapture = game.getBoardSnapshot();
        assertNull(afterCapture[1][4]);
        assertPiece(afterCapture[0][5], PieceType.PAWN, PieceColor.WHITE);
        assertEquals(beforeCount - 1, countPieces(afterCapture));

        game.promotePawn(to, PieceType.QUEEN);

        Piece[][] afterPromotion = game.getBoardSnapshot();
        assertNull(afterPromotion[1][4]);
        assertPiece(afterPromotion[0][5], PieceType.QUEEN, PieceColor.WHITE);
        assertEquals(countPieces(afterCapture), countPieces(afterPromotion));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG27
    @Test
    public void PromotePawn_AfterBlackCapture_ReplaceCapturedSquare() {
        Board board = new Board();
        board.movePiece(new Location(4, 1), new Location(4, 6));
        board.movePiece(new Location(0, 7), new Location(5, 7));
        Game game = new Game(board);
        game.switchTurn();
        Location from = new Location(4, 6);
        Location to = new Location(5, 7);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        assertPiece(game.getBoardSnapshot()[7][5], PieceType.ROOK, PieceColor.WHITE);
        final int beforeCount = countPieces(game.getBoardSnapshot());

        game.movePiece(from, to);

        Piece[][] afterCapture = game.getBoardSnapshot();
        assertNull(afterCapture[6][4]);
        assertPiece(afterCapture[7][5], PieceType.PAWN, PieceColor.BLACK);
        assertEquals(beforeCount - 1, countPieces(afterCapture));

        game.promotePawn(to, PieceType.QUEEN);

        Piece[][] afterPromotion = game.getBoardSnapshot();
        assertNull(afterPromotion[6][4]);
        assertPiece(afterPromotion[7][5], PieceType.QUEEN, PieceColor.BLACK);
        assertEquals(countPieces(afterCapture), countPieces(afterPromotion));
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    // PPG28
    @Test
    public void PromotePawn_QueenAttacksKing_CheckDetectedImmediately() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(7, 0));
        board.movePiece(new Location(5, 0), new Location(0, 2));
        board.movePiece(new Location(6, 0), new Location(1, 2));
        board.movePiece(new Location(4, 6), new Location(4, 0));
        Game game = new Game(board);
        assertFalse(game.isInCheck(PieceColor.BLACK));

        game.promotePawn(new Location(4, 0), PieceType.QUEEN);

        assertTrue(game.isInCheck(PieceColor.BLACK));
    }

    // PPG29
    @Test
    public void PromotePawn_KnightAttacksKing_CheckDetectedImmediately() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 0));
        Game game = new Game(board);
        assertFalse(game.isInCheck(PieceColor.BLACK));

        game.promotePawn(new Location(4, 0), PieceType.KNIGHT);

        assertTrue(game.isInCheck(PieceColor.BLACK));
    }

    // PPG30
    @Test
    public void PromotePawn_QueenCompletesMate_CheckmateDetected() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(0, 0));
        board.movePiece(new Location(3, 0), new Location(7, 2));
        board.movePiece(new Location(4, 7), new Location(2, 1));
        board.movePiece(new Location(0, 6), new Location(1, 0));
        Game game = new Game(board);
        assertFalse(game.isCheckmate(PieceColor.BLACK));

        game.promotePawn(new Location(1, 0), PieceType.QUEEN);

        assertTrue(game.isCheckmate(PieceColor.BLACK));
    }

    // PPG31
    @Test
    public void PromotePawn_Knight_UsesKnightMoves() {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(0, 0));
        Game game = new Game(board);
        Location from = new Location(0, 0);

        game.promotePawn(from, PieceType.KNIGHT);

        Set<Location> expected = Set.of(new Location(1, 2), new Location(2, 1));
        assertEquals(expected, game.getLegalMoves(from));

        game.movePiece(from, new Location(1, 2));

        Piece[][] actual = game.getBoardSnapshot();
        assertNull(actual[0][0]);
        assertPiece(actual[2][1], PieceType.KNIGHT, PieceColor.WHITE);
    }

    // PPG32
    @Test
    public void PromotePawn_ExistingWhiteQueen_AllowAnotherQueen() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 0));
        Game game = new Game(board);
        assertPiece(game.getBoardSnapshot()[7][3], PieceType.QUEEN, PieceColor.WHITE);

        game.promotePawn(new Location(4, 0), PieceType.QUEEN);

        Piece[][] actual = game.getBoardSnapshot();
        assertPiece(actual[0][4], PieceType.QUEEN, PieceColor.WHITE);
        assertPiece(actual[7][3], PieceType.QUEEN, PieceColor.WHITE);
    }

    private int countPieces(Piece[][] snapshot) {
        int count = 0;
        for (Piece[] row : snapshot) {
            for (Piece piece : row) {
                if (piece != null) {
                    count++;
                }
            }
        }
        return count;
    }

    private void assertPiece(Piece actual, PieceType expectedType, PieceColor expectedColor) {
        assertEquals(expectedType, actual.getType());
        assertEquals(expectedColor, actual.getColor());
    }
}
