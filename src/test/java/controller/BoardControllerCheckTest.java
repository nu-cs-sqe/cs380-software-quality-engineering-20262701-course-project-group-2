
package controller;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BoardControllerCheckTest {

    @Test
    public void GetCheckedKingLocation_NoCheck_ReturnNull() {
        BoardController controller = new BoardController(new Game());

        assertNull(controller.getCheckedKingLocation());
    }

    @Test
    public void GetCheckedKingLocation_WhiteKingInCheck_ReturnSquare() {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(4, 4));
        board.movePiece(new Location(0, 0), new Location(4, 5));
        BoardController controller = new BoardController(new Game(board));

        assertEquals(new Location(4, 7), controller.getCheckedKingLocation());
    }

    @Test
    public void GetCheckedKingLocation_BlackKingInCheck_ReturnSquare() {
        Board board = new Board();
        board.movePiece(new Location(4, 1), new Location(4, 3));
        board.movePiece(new Location(0, 7), new Location(4, 2));
        Game game = new Game(board);
        game.switchTurn();
        BoardController controller = new BoardController(game);

        assertEquals(new Location(4, 0), controller.getCheckedKingLocation());
    }

    @Test
    public void GetCheckedKingLocation_CheckReportedButKingMissing_ThrowException() {
        Board board = new Board();
        board.replacePiece(new Location(4, 7), null);
        Game game = createMock(Game.class);
        expect(game.getCurrentTurn()).andReturn(PieceColor.WHITE);
        expect(game.isInCheck(PieceColor.WHITE)).andReturn(true);
        expect(game.getBoardSnapshot()).andReturn(board.getSnapshot());
        replay(game);
        BoardController controller = new BoardController(game);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class, controller::getCheckedKingLocation);

        assertEquals("Checked king not found", exception.getMessage());
        verify(game);
    }
}
