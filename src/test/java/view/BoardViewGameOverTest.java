package view;

import controller.BoardController;
import domain.Board;
import domain.Game;
import domain.GameResult;
import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardViewGameOverTest {

    @Test
    public void MouseClicked_MoveDeliversCheckmate_ReportWhiteWins() {
        List<GameResult> reported = new ArrayList<>();
        BoardView boardView = boardViewOnBackRankMate(reported);

        clickSquare(boardView, 0, 5);
        clickSquare(boardView, 0, 0);

        List<GameResult> expected = List.of(GameResult.WHITE_WINS);
        assertEquals(expected, reported);
    }

    @Test
    public void MouseClicked_ClickAfterCheckmate_ReportNothingNew() {
        List<GameResult> reported = new ArrayList<>();
        BoardView boardView = boardViewOnBackRankMate(reported);
        clickSquare(boardView, 0, 5);
        clickSquare(boardView, 0, 0);

        clickSquare(boardView, 3, 1);

        List<GameResult> expected = List.of(GameResult.WHITE_WINS);
        assertEquals(expected, reported);
    }

    private BoardView boardViewOnBackRankMate(List<GameResult> reported) {
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.replacePiece(new Location(column, row), null);
            }
        }
        board.replacePiece(new Location(4, 0), new King(PieceColor.BLACK));
        board.replacePiece(new Location(3, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(4, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(5, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(7, 7), new King(PieceColor.WHITE));
        board.replacePiece(new Location(0, 5), new Rook(PieceColor.WHITE));
        BoardController controller = new BoardController(new Game(board));
        BoardView boardView = new BoardView(controller,
                new BoardViewHandlers(() -> { }, color -> PieceType.QUEEN, reported::add));
        boardView.setSize(boardView.getPreferredSize());
        return boardView;
    }

    private void clickSquare(BoardView boardView, int column, int row) {
        int tileSize = boardView.getPreferredSize().width / 8;
        MouseEvent click = new MouseEvent(boardView, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, column * tileSize + tileSize / 2,
                row * tileSize + tileSize / 2, 1, false);
        for (MouseListener listener : boardView.getMouseListeners()) {
            listener.mouseClicked(click);
        }
    }
}
