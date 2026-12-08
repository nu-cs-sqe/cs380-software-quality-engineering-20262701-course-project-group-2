package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.cleared;
import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static domain.game.GameHelpers.standardGameWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameCastleTests {

    @Test
    public void IsCastleMove_WhiteKingSide_ReturnTrue() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE))
        );

        assertTrue(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_WhiteQueenSide_ReturnTrue() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE))
        );

        assertTrue(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(2, 7)));
    }

    @Test
    public void IsCastleMove_BlackKingSide_ReturnTrue() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(7, 0, new Rook(PieceColor.BLACK))
        );

        assertTrue(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 0), new Location(6, 0)));
    }

    @Test
    public void IsCastleMove_BlackQueenSide_ReturnTrue() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(0, 0, new Rook(PieceColor.BLACK))
        );

        assertTrue(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 0), new Location(2, 0)));
    }

    @Test
    public void IsCastleMove_DestinationNotCastleColumn_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(5, 7)));
    }

    @Test
    public void IsCastleMove_KingNotOnHomeSquare_ReturnFalse() {
        Game game = gameWith(
                square(3, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(3, 7), new Location(2, 7)));
    }

    @Test
    public void IsCastleMove_MovingPieceNotKing_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new Rook(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_RightRevoked_ReturnFalse() {
        Game game = standardGameWith(
                cleared(4, 6),
                cleared(5, 7),
                cleared(6, 7)
        );
        game.movePiece(new Location(4, 7), new Location(4, 6));
        game.movePiece(new Location(4, 6), new Location(4, 7));

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_CornerRookMissing_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_EnemyRookOnCorner_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_KingsidePathOccupied_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(5, 7, new Knight(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_QueensideBFileOccupied_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(1, 7, new Knight(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(2, 7)));
    }

    @Test
    public void IsCastleMove_KingInCheck_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(4, 0, new Rook(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_KingsideTransitSquareAttacked_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(5, 0, new Rook(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_QueensideTransitSquareAttacked_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(3, 0, new Rook(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(2, 7)));
    }

    @Test
    public void IsCastleMove_DestinationAttacked_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(6, 0, new Rook(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void IsCastleMove_BlackQueensideBFileOccupied_ReturnFalse() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(0, 0, new Rook(PieceColor.BLACK)),
                square(1, 0, new Knight(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 0), new Location(2, 0)));
    }

    @Test
    public void CastleRookLocation_WhiteKingSide_ReturnH1() {
        Game game = new Game();

        Location expected = new Location(7, 7);
        Location actual = game.castleRookLocation(new Location(6, 7));

        assertEquals(expected, actual);
    }

    @Test
    public void CastleRookLocation_WhiteQueenSide_ReturnA1() {
        Game game = new Game();

        Location expected = new Location(0, 7);
        Location actual = game.castleRookLocation(new Location(2, 7));

        assertEquals(expected, actual);
    }

    @Test
    public void CastleRookLocation_BlackKingSide_ReturnH8() {
        Game game = new Game();

        Location expected = new Location(7, 0);
        Location actual = game.castleRookLocation(new Location(6, 0));

        assertEquals(expected, actual);
    }

    @Test
    public void CastleRookLocation_BlackQueenSide_ReturnA8() {
        Game game = new Game();

        Location expected = new Location(0, 0);
        Location actual = game.castleRookLocation(new Location(2, 0));

        assertEquals(expected, actual);
    }

    // KR5
    @Test
    public void CastleRookLocation_KingHomeColumn_ReturnH1() {
        Game game = new Game();
        assertEquals(new Location(7, 7), game.castleRookLocation(new Location(4, 7)));
    }

    // KR6
    @Test
    public void CastleRookLocation_TransitColumn_ReturnH1() {
        Game game = new Game();
        assertEquals(new Location(7, 7), game.castleRookLocation(new Location(5, 7)));
    }

    // KR7
    @Test
    public void CastleRookLocation_RookHomeColumn_ReturnH1() {
        Game game = new Game();
        assertEquals(new Location(7, 7), game.castleRookLocation(new Location(7, 7)));
    }

    @Test
    public void CastleRookLocation_NonHomeRow_MapsColumnOnly() {
        Game game = new Game();

        Location expected = new Location(7, 3);
        Location actual = game.castleRookLocation(new Location(6, 3));

        assertEquals(expected, actual);
    }

    @Test
    public void IsCastleMove_OneSquareQueensideWithRook_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(3, 7)));
    }

    @Test
    public void IsCastleMove_DestinationOnDifferentRank_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 6, new Rook(PieceColor.WHITE))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 6)));
    }



    // CAS20
    @Test
    public void IsCastleMove_KingOnWrongRank_ReturnFalse() {
        Game game = gameWith(
                square(4, 6, new King(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 6), new Location(6, 7)));
    }

    // CAS21
    @Test
    public void IsCastleMove_KnightOnCorner_ReturnFalse() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(7, 7, new Knight(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK))
        );

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    // CAS22
    @Test
    public void IsCastleMove_RookMovedAndReturned_RightRevoked() {
        Game game = standardGameWith(cleared(5, 7), cleared(6, 7));
        game.movePiece(new Location(7, 7), new Location(6, 7));
        game.movePiece(new Location(6, 7), new Location(7, 7));

        assertFalse(game.isCastleMove(
                game.getBoardSnapshot(), new Location(4, 7), new Location(6, 7)));
    }

    @Test
    public void QueensideCastle_RookLandsOnD1() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK))
        );

        game.movePiece(new Location(4, 7), new Location(2, 7));

        Piece rook = game.getBoardSnapshot()[7][3];
        assertNotNull(rook);
        assertEquals(PieceType.ROOK, rook.getType());
        assertNull(game.getBoardSnapshot()[7][5]);
    }

}
