package domain.game;

import domain.Game;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.PieceColor;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameDeadPositionTest {

    @Test
    public void IsDeadPosition_KingVersusKing_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK))
        );

        boolean expected = true;
        boolean actual = game.isDeadPosition();

        assertEquals(expected, actual);
    }

    @Test
    public void IsDeadPosition_KingAndRookVersusKing_ReturnFalse() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(3, 3, new Rook(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isDeadPosition();

        assertEquals(expected, actual);
    }

    @Test
    public void IsDeadPosition_KingAndKnightVersusKing_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(3, 3, new Knight(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isDeadPosition();

        assertEquals(expected, actual);
    }

    @Test
    public void IsDeadPosition_KingAndBishopVersusKing_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(3, 3, new Bishop(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isDeadPosition();

        assertEquals(expected, actual);
    }

    @Test
    public void IsDeadPosition_TwoSameSquareColorBishops_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 7, new Bishop(PieceColor.WHITE)),
                square(5, 0, new Bishop(PieceColor.BLACK))
        );

        assertEquals(true, game.isDeadPosition());
    }

    @Test
    public void IsDeadPosition_BishopsOnOppositeSquareColors_ReturnFalse() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 7, new Bishop(PieceColor.WHITE)),
                square(2, 0, new Bishop(PieceColor.BLACK))
        );

        assertEquals(false, game.isDeadPosition());
    }

    @Test
    public void IsDeadPosition_ThreeSameSquareColorBishops_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 7, new Bishop(PieceColor.WHITE)),
                square(5, 0, new Bishop(PieceColor.BLACK)),
                square(4, 5, new Bishop(PieceColor.WHITE))
        );

        assertEquals(true, game.isDeadPosition());
    }

    @Test
    public void IsDeadPosition_BishopAndKnight_ReturnFalse() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 7, new Bishop(PieceColor.WHITE)),
                square(5, 0, new Knight(PieceColor.BLACK))
        );

        assertEquals(false, game.isDeadPosition());
    }

    @Test
    public void IsDeadPosition_TwoKnights_ReturnFalse() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(1, 7, new Knight(PieceColor.WHITE)),
                square(6, 0, new Knight(PieceColor.WHITE))
        );

        assertEquals(false, game.isDeadPosition());
    }

}
