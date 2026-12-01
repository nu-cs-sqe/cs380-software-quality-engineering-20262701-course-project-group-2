package domain.game;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GameTest {

    // G1
    @Test
    public void GetCurrentTurn_OnNewGame_ReturnWhite() {
        Game game = new Game();
        PieceColor expected = PieceColor.WHITE;
        PieceColor actual = game.getCurrentTurn();
        assertEquals(expected, actual);
    }

    // G5
    @Test
    public void GetBoardSnapshot_OnNewGame_Return8x8Snapshot() {
        Game game = new Game();
        Piece[][] snapshot = game.getBoardSnapshot();
        assertEquals(8, snapshot.length);
        for (Piece[] row : snapshot) {
            assertEquals(8, row.length);
        }
    }

    // Supporting setup integration smoke test (G1 + G5)
    @Test
    public void NewGame_InitializeBoardAndWhiteTurn() {
        Game game = new Game();
        Piece[][] snapshot = game.getBoardSnapshot();
        PieceColor currentTurn = game.getCurrentTurn();
        assertEquals(8, snapshot.length);
        assertEquals(PieceColor.WHITE, currentTurn);
    }

    // G2
    @Test
    public void MovePiece_ApprovedMove_DelegateToBoardAndKeepTurn() {
        Board board = createMock(Board.class);
        Location from = new Location(4, 6);
        Location to = new Location(4, 4);

        board.movePiece(from, to);
        replay(board);

        Game game = new Game(board);

        game.movePiece(from, to);

        PieceColor expectedTurn = PieceColor.WHITE;
        PieceColor actualTurn = game.getCurrentTurn();

        assertEquals(expectedTurn, actualTurn);
        verify(board);
    }

    // G3
    @Test
    public void SwitchTurn_White_ReturnBlack() {
        Game game = new Game();

        game.switchTurn();

        PieceColor expected = PieceColor.BLACK;
        PieceColor actual = game.getCurrentTurn();
        assertEquals(expected, actual);
    }

    // G4
    @Test
    public void SwitchTurn_Black_ReturnWhite() {
        Game game = new Game();
        game.switchTurn();

        game.switchTurn();

        PieceColor expected = PieceColor.WHITE;
        PieceColor actual = game.getCurrentTurn();
        assertEquals(expected, actual);
    }

    // G6
    @Test
    public void GetBoardSnapshot_AfterMove_ReturnUpdatedBoard() {
        Game game = new Game();
        Location from = new Location(4, 6);
        Location to = new Location(4, 5);

        game.movePiece(from, to);

        Piece[][] snapshot = game.getBoardSnapshot();

        assertNull(snapshot[6][4]);
        assertNotNull(snapshot[5][4]);
        assertEquals(
                PieceType.PAWN,
                snapshot[5][4].getType()
        );
        assertEquals(
                PieceColor.WHITE,
                snapshot[5][4].getColor()
        );
    }
}
