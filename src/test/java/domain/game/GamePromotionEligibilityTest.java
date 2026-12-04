package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GamePromotionEligibilityTest {

    // PPG1
    @Test
    public void IsPromotionRequired_WhitePawnBeforeLastRank_ReturnFalse() {
        Game game = gameWith(square(4, 1, new Pawn(PieceColor.WHITE)));

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 1));

        assertEquals(expected, actual);
    }

    // PPG2
    @Test
    public void IsPromotionRequired_WhitePawnOnLastRank_ReturnTrue() {
        Game game = gameWith(square(4, 0, new Pawn(PieceColor.WHITE)));
        game.switchTurn();

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(4, 0));

        assertEquals(expected, actual);
    }

    // PPG3
    @Test
    public void IsPromotionRequired_BlackPawnOnLastRank_ReturnTrue() {
        Game game = gameWith(square(4, 7, new Pawn(PieceColor.BLACK)));

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(4, 7));

        assertEquals(expected, actual);
    }

    // PPG4
    @Test
    public void IsPromotionRequired_BlackPawnBeforeLastRank_ReturnFalse() {
        Game game = gameWith(square(4, 6, new Pawn(PieceColor.BLACK)));

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 6));

        assertEquals(expected, actual);
    }

    // PPG5
    @Test
    public void IsPromotionRequired_WhitePawnOnOppositeEdge_ReturnFalse() {
        Game game = gameWith(square(4, 7, new Pawn(PieceColor.WHITE)));

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 7));

        assertEquals(expected, actual);
    }

    // PPG6
    @Test
    public void IsPromotionRequired_BlackPawnOnOppositeEdge_ReturnFalse() {
        Game game = gameWith(square(4, 0, new Pawn(PieceColor.BLACK)));

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 0));

        assertEquals(expected, actual);
    }

    // PPG7
    @Test
    public void IsPromotionRequired_RookOnLastRank_ReturnFalse() {
        Game game = gameWith(square(4, 0, new Rook(PieceColor.WHITE)));

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 0));

        assertEquals(expected, actual);
    }

    // PPG8
    @Test
    public void IsPromotionRequired_EmptySquare_ReturnFalse() {
        Game game = gameWith();

        boolean expected = false;
        boolean actual = game.isPromotionRequired(new Location(4, 0));

        assertEquals(expected, actual);
    }

    // PPG9
    @Test
    public void IsPromotionRequired_WhitePawnOnLeftFile_ReturnTrue() {
        Game game = gameWith(square(0, 0, new Pawn(PieceColor.WHITE)));

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(0, 0));

        assertEquals(expected, actual);
    }

    // PPG10
    @Test
    public void IsPromotionRequired_WhitePawnOnRightFile_ReturnTrue() {
        Game game = gameWith(square(7, 0, new Pawn(PieceColor.WHITE)));

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(7, 0));

        assertEquals(expected, actual);
    }

    // PPG11
    @Test
    public void IsPromotionRequired_BlackPawnOnLeftFile_ReturnTrue() {
        Game game = gameWith(square(0, 7, new Pawn(PieceColor.BLACK)));

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(0, 7));

        assertEquals(expected, actual);
    }

    // PPG12
    @Test
    public void IsPromotionRequired_BlackPawnOnRightFile_ReturnTrue() {
        Game game = gameWith(square(7, 7, new Pawn(PieceColor.BLACK)));

        boolean expected = true;
        boolean actual = game.isPromotionRequired(new Location(7, 7));

        assertEquals(expected, actual);
    }
}
