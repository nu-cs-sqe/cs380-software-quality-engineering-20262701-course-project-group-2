package controller;

import domain.Board;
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

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardControllerPromotionTest {

    // PPC1
    @Test
    public void IsPromotionPending_NewController_ReturnFalse() {
        Game game = new Game();
        final Piece[][] before = game.getBoardSnapshot();
        BoardController controller = new BoardController(game);

        boolean actual = controller.isPromotionPending();

        assertFalse(actual);
        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
    }

    // PPC2
    @Test
    public void MoveWhitePawnToLastRank_WaitForPromotion() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        Location from = new Location(4, 1);
        Location to = new Location(4, 0);
        controller.handleSquareClick(from);
        assertTrue(controller.getHighlightedSquares().contains(to));

        controller.handleSquareClick(to);

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[1][4]);
        assertEquals(PieceType.PAWN, actual[0][4].getType());
        assertEquals(PieceColor.WHITE, actual[0][4].getColor());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC3
    @Test
    public void MoveBlackPawnToLastRank_WaitForPromotion() {
        Board board = new Board();
        board.movePiece(new Location(4, 7), new Location(5, 5));
        board.movePiece(new Location(4, 1), new Location(4, 6));
        TurnCountingGame game = new TurnCountingGame(board);
        game.switchTurn();
        final int switchesBeforeMove = game.getTurnSwitchCount();
        BoardController controller = new BoardController(game);
        Location from = new Location(4, 6);
        Location to = new Location(4, 7);
        controller.handleSquareClick(from);
        assertTrue(controller.getHighlightedSquares().contains(to));

        controller.handleSquareClick(to);

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[6][4]);
        assertEquals(PieceType.PAWN, actual[7][4].getType());
        assertEquals(PieceColor.BLACK, actual[7][4].getColor());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(switchesBeforeMove, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC4
    @Test
    public void HandleSquareClick_PromotionPending_PreserveState() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 1));
        controller.handleSquareClick(new Location(4, 0));
        assertTrue(controller.isPromotionPending());
        Piece[][] before = controller.getBoardSnapshot();

        controller.handleSquareClick(new Location(1, 7));

        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC5
    @Test
    public void PromotePawn_WhitePendingQueen_CompleteTurn() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 1));
        controller.handleSquareClick(new Location(4, 0));
        Piece[][] pending = controller.getBoardSnapshot();
        assertNull(pending[1][4]);
        assertEquals(PieceType.PAWN, pending[0][4].getType());
        assertEquals(PieceColor.WHITE, pending[0][4].getColor());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());

        controller.promotePawn(PieceType.QUEEN);

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[1][4]);
        assertEquals(PieceType.QUEEN, actual[0][4].getType());
        assertEquals(PieceColor.WHITE, actual[0][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(1, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC6
    @Test
    public void PromotePawn_BlackPendingKnight_CompleteTurn() {
        Board board = new Board();
        board.movePiece(new Location(4, 7), new Location(5, 5));
        board.movePiece(new Location(4, 1), new Location(4, 6));
        TurnCountingGame game = new TurnCountingGame(board);
        game.switchTurn();
        final int switchesBeforeMove = game.getTurnSwitchCount();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 6));
        controller.handleSquareClick(new Location(4, 7));
        Piece[][] pending = controller.getBoardSnapshot();
        assertNull(pending[6][4]);
        assertEquals(PieceType.PAWN, pending[7][4].getType());
        assertEquals(PieceColor.BLACK, pending[7][4].getColor());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(switchesBeforeMove, game.getTurnSwitchCount());

        controller.promotePawn(PieceType.KNIGHT);

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[6][4]);
        assertEquals(PieceType.KNIGHT, actual[7][4].getType());
        assertEquals(PieceColor.BLACK, actual[7][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(switchesBeforeMove + 1, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC7
    @Test
    public void PromotePawn_KingChoice_PreservePendingState() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 1));
        controller.handleSquareClick(new Location(4, 0));
        assertTrue(controller.isPromotionPending());
        Piece[][] before = controller.getBoardSnapshot();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.promotePawn(PieceType.KING)
        );

        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC8
    @Test
    public void PromotePawn_PawnChoice_PreservePendingState() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 1));
        controller.handleSquareClick(new Location(4, 0));
        assertTrue(controller.isPromotionPending());
        Piece[][] before = controller.getBoardSnapshot();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.promotePawn(PieceType.PAWN)
        );

        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC9
    @Test
    public void PromotePawn_NoPendingPromotion_Reject() {
        Game game = createMock(Game.class);
        replay(game);
        BoardController controller = new BoardController(game);

        assertThrows(
                IllegalStateException.class,
                () -> controller.promotePawn(PieceType.QUEEN)
        );

        assertFalse(controller.isPromotionPending());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
        verify(game);
    }

    // PPC10
    @Test
    public void PromotePawn_AlreadyCompleted_RejectSecondCompletion() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 1));
        controller.handleSquareClick(new Location(4, 0));
        controller.promotePawn(PieceType.QUEEN);
        final Piece[][] before = controller.getBoardSnapshot();
        assertEquals(PieceType.QUEEN, before[0][4].getType());
        assertEquals(PieceColor.WHITE, before[0][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(1, game.getTurnSwitchCount());

        assertThrows(
                IllegalStateException.class,
                () -> controller.promotePawn(PieceType.ROOK)
        );

        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(1, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC11
    @Test
    public void MoveOrdinaryPawn_SwitchTurnWithoutPendingPromotion() {
        TurnCountingGame game = new TurnCountingGame(new Board());
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 6));

        controller.handleSquareClick(new Location(4, 5));

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[6][4]);
        assertEquals(PieceType.PAWN, actual[5][4].getType());
        assertEquals(PieceColor.WHITE, actual[5][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(1, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC12
    @Test
    public void CaptureOnPromotionRank_CompleteOnlyAfterChoice() {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(4, 1));
        board.movePiece(new Location(0, 0), new Location(5, 0));
        TurnCountingGame game = new TurnCountingGame(board);
        BoardController controller = new BoardController(game);
        Location from = new Location(4, 1);
        Location to = new Location(5, 0);
        assertPiece(controller.getBoardSnapshot()[0][5], PieceType.ROOK, PieceColor.BLACK);
        final int beforeCount = countPieces(controller.getBoardSnapshot());
        controller.handleSquareClick(from);
        assertTrue(controller.getHighlightedSquares().contains(to));

        controller.handleSquareClick(to);

        Piece[][] pending = controller.getBoardSnapshot();
        assertNull(pending[1][4]);
        assertPiece(pending[0][5], PieceType.PAWN, PieceColor.WHITE);
        assertEquals(beforeCount - 1, countPieces(pending));
        assertTrue(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());

        controller.promotePawn(PieceType.BISHOP);

        Piece[][] actual = controller.getBoardSnapshot();
        assertNull(actual[1][4]);
        assertPiece(actual[0][5], PieceType.BISHOP, PieceColor.WHITE);
        assertEquals(beforeCount - 1, countPieces(actual));
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertEquals(1, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    // PPC13
    @Test
    public void ClickSelfCheckingPromotionDestination_DoNotStartPromotion() {
        final Piece[][] expected = new Piece[8][8];
        expected[1][4] = new Pawn(PieceColor.WHITE);
        expected[7][4] = new King(PieceColor.WHITE);
        expected[0][4] = new Rook(PieceColor.BLACK);
        expected[0][5] = new Bishop(PieceColor.BLACK);
        expected[0][7] = new King(PieceColor.BLACK);
        Piece[][] snapshot = new Piece[8][];
        for (int row = 0; row < expected.length; row++) {
            snapshot[row] = expected[row].clone();
        }
        Board board = new Board();
        for (int row = 0; row < snapshot.length; row++) {
            for (int column = 0; column < snapshot[row].length; column++) {
                board.replacePiece(new Location(column, row), snapshot[row][column]);
            }
        }
        TurnCountingGame game = new TurnCountingGame(board);
        Location from = new Location(4, 1);
        Location to = new Location(5, 0);
        assertFalse(game.isInCheck(PieceColor.WHITE));
        assertEquals(Set.of(to), game.getLegalMoves(from));
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(from);
        assertEquals(from, controller.getSelectedSquare());
        assertFalse(controller.getHighlightedSquares().contains(to));

        controller.handleSquareClick(to);

        assertBoardUnchanged(expected, controller.getBoardSnapshot());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(0, game.getTurnSwitchCount());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    private void assertBoardUnchanged(Piece[][] expected, Piece[][] actual) {
        for (int row = 0; row < expected.length; row++) {
            for (int column = 0; column < expected[row].length; column++) {
                Piece expectedPiece = expected[row][column];
                Piece actualPiece = actual[row][column];
                if (expectedPiece == null) {
                    assertNull(actualPiece);
                } else {
                    assertEquals(expectedPiece.getType(), actualPiece.getType());
                    assertEquals(expectedPiece.getColor(), actualPiece.getColor());
                }
            }
        }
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

    private static final class TurnCountingGame extends Game {
        private int turnSwitchCount;

        private TurnCountingGame(Board board) {
            super(board);
        }

        @Override
        public void switchTurn() {
            super.switchTurn();
            turnSwitchCount++;
        }

        private int getTurnSwitchCount() {
            return turnSwitchCount;
        }
    }
}
