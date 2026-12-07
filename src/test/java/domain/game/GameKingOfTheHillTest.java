package domain.game;

import domain.Board;
import domain.Game;
import domain.GameMode;
import domain.GameResult;
import domain.Location;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameKingOfTheHillTest {

    // KOH25
    @Test
    public void GetGameMode_ReflectsSelectedMode() {
        assertEquals(GameMode.CLASSIC, new Game().getGameMode());
        assertEquals(GameMode.KING_OF_THE_HILL,
                new Game(GameMode.KING_OF_THE_HILL).getGameMode());
    }

    @Test
    public void DefaultGame_RemainsClassic() {
        Game game = new Game();
        play(game, new Location(4, 6), new Location(4, 5));
        play(game, new Location(0, 1), new Location(0, 2));
        play(game, new Location(4, 5), new Location(4, 4));
        play(game, new Location(0, 2), new Location(0, 3));
        play(game, new Location(4, 4), new Location(4, 3));
        play(game, new Location(0, 3), new Location(0, 4));
        play(game, new Location(4, 7), new Location(4, 6));
        play(game, new Location(7, 1), new Location(7, 2));
        play(game, new Location(4, 6), new Location(4, 5));
        play(game, new Location(7, 2), new Location(7, 3));
        play(game, new Location(4, 5), new Location(4, 4));
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    @Test
    public void InjectedBoard_DefaultsClassic() {
        Board board = boardWithKings(new Location(3, 4), new Location(7, 0));
        board.replacePiece(new Location(0, 7), new Rook(PieceColor.WHITE));
        assertEquals(GameResult.IN_PROGRESS, new Game(board).getResult());
    }

    @Test
    public void KingOfTheHill_StandardStart_InProgress() {
        assertEquals(GameResult.IN_PROGRESS,
                new Game(GameMode.KING_OF_THE_HILL).getResult());
    }

    @Test
    public void WhiteKing_D4_Wins() {
        assertKingWins(PieceColor.WHITE, new Location(3, 5),
                new Location(3, 4));
    }

    @Test
    public void WhiteKing_E4_Wins() {
        assertKingWins(PieceColor.WHITE, new Location(4, 5),
                new Location(4, 4));
    }

    @Test
    public void WhiteKing_D5_Wins() {
        assertKingWins(PieceColor.WHITE, new Location(2, 3),
                new Location(3, 3));
    }

    @Test
    public void WhiteKing_E5_Wins() {
        assertKingWins(PieceColor.WHITE, new Location(5, 3),
                new Location(4, 3));
    }

    @Test
    public void BlackKing_D4_Wins() {
        assertKingWins(PieceColor.BLACK, new Location(2, 4),
                new Location(3, 4));
    }

    @Test
    public void BlackKing_E4_Wins() {
        assertKingWins(PieceColor.BLACK, new Location(5, 4),
                new Location(4, 4));
    }

    @Test
    public void BlackKing_D5_Wins() {
        assertKingWins(PieceColor.BLACK, new Location(3, 2),
                new Location(3, 3));
    }

    @Test
    public void BlackKing_E5_Wins() {
        assertKingWins(PieceColor.BLACK, new Location(4, 2),
                new Location(4, 3));
    }

    @Test
    public void OnlyKings_NoCenter_GameContinues() {
        Game game = new Game(boardWithKings(new Location(7, 7),
                new Location(0, 0)), GameMode.KING_OF_THE_HILL);
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    @Test
    public void OnlyKings_CenterVictory_PrecedesDeadDraw() {
        assertKingWins(PieceColor.WHITE, new Location(4, 5), new Location(4, 4));
    }

    @Test
    public void ExplicitClassic_NoCenterVictory() {
        Board board = boardWithKings(new Location(4, 4), new Location(7, 0));
        board.replacePiece(new Location(0, 7), new Rook(PieceColor.WHITE));
        assertEquals(GameResult.IN_PROGRESS, new Game(board, GameMode.CLASSIC).getResult());
    }

    @Test
    public void King_LeftOfCenter_NoWin() {
        assertNoHillWin(PieceColor.WHITE, new Location(2, 5),
                new Location(2, 4));
    }

    @Test
    public void King_RightOfCenter_NoWin() {
        assertNoHillWin(PieceColor.WHITE, new Location(5, 2),
                new Location(5, 3));
    }

    @Test
    public void King_AboveCenter_NoWin() {
        assertNoHillWin(PieceColor.WHITE, new Location(3, 1),
                new Location(3, 2));
    }

    @Test
    public void King_BelowCenter_NoWin() {
        assertNoHillWin(PieceColor.WHITE, new Location(4, 6),
                new Location(4, 5));
    }

    @Test
    public void NonKingOnCenter_NoWin() {
        Board board = boardWithKings(new Location(7, 7), new Location(7, 0));
        board.replacePiece(new Location(2, 5), new Knight(PieceColor.WHITE));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        Location from = new Location(2, 5);
        Location to = new Location(3, 3);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    @Test
    public void AttackedCenter_IllegalKingMove_NoWin() {
        Board board = boardWithKings(new Location(3, 5), new Location(7, 0));
        board.replacePiece(new Location(3, 0), new Rook(PieceColor.BLACK));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        Location from = new Location(3, 5);
        Location to = new Location(3, 4);
        assertFalse(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    @Test
    public void CheckmateWithoutCenter_StillCheckmate() {
        Board board = boardWithKings(new Location(7, 7), new Location(4, 0));
        board.replacePiece(new Location(3, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(4, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(5, 1), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(7, 0), new Rook(PieceColor.WHITE));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        game.switchTurn();
        assertEquals(GameResult.WHITE_WINS, game.getResult());
    }

    @Test
    public void StalemateWithoutCenter_StillDraw() {
        Board board = boardWithKings(new Location(2, 1), new Location(0, 0));
        board.replacePiece(new Location(1, 2), new Queen(PieceColor.WHITE));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        game.switchTurn();
        assertEquals(GameResult.DRAW_STALEMATE, game.getResult());
    }

    @Test
    public void LegalEscapeFromCheckToCenter_Wins() {
        Board board = boardWithKings(new Location(3, 5), new Location(7, 0));
        board.replacePiece(new Location(7, 5), new Rook(PieceColor.BLACK));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        Location from = new Location(3, 5);
        Location to = new Location(3, 4);
        assertTrue(game.isInCheck(PieceColor.WHITE));
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
        assertEquals(GameResult.WHITE_WINS_KING_OF_THE_HILL, game.getResult());
    }

    @Test
    public void OpponentsKingMovedOutOfTurn_DoesNotWin() {
        Board board = boardWithKings(new Location(7, 7), new Location(4, 2));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        game.movePiece(new Location(4, 2), new Location(4, 3));
        game.switchTurn();
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    // KOH26
    @Test
    public void King_AttackedCenterMove_DoesNotAwardVictory() {
        Location from = new Location(2, 4);
        Location to = new Location(3, 4);
        Board board = boardWithKings(from, new Location(7, 0));
        board.replacePiece(new Location(3, 0), new Rook(PieceColor.BLACK));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);

        assertTrue(game.getLegalMoves(from).contains(to));
        assertFalse(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();

        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }


    private static void play(Game game, Location from, Location to) {
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
    }

    private static Board boardWithKings(Location white, Location black) {
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.removePiece(new Location(column, row));
            }
        }
        board.replacePiece(white, new King(PieceColor.WHITE));
        board.replacePiece(black, new King(PieceColor.BLACK));
        return board;
    }

    private static Game gameForKing(PieceColor color, Location from) {
        Location white = color == PieceColor.WHITE ? from : new Location(7, 7);
        Location black = color == PieceColor.BLACK ? from : new Location(7, 0);
        Game game = new Game(boardWithKings(white, black), GameMode.KING_OF_THE_HILL);
        if (color == PieceColor.BLACK) {
            game.switchTurn();
        }
        return game;
    }

    private static void assertKingWins(PieceColor color, Location from, Location to) {
        Game game = gameForKing(color, from);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
        assertEquals(color == PieceColor.WHITE
                ? GameResult.WHITE_WINS_KING_OF_THE_HILL
                : GameResult.BLACK_WINS_KING_OF_THE_HILL, game.getResult());
        assertEquals(PieceColor.BLACK == color ? PieceColor.WHITE : PieceColor.BLACK,
                game.getCurrentTurn());
    }

    private static void assertNoHillWin(PieceColor color, Location from, Location to) {
        Game game = gameForKing(color, from);
        assertTrue(game.getPlayableMoves(game.getLegalMoves(from), from).contains(to));
        game.movePiece(from, to);
        game.switchTurn();
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }
}
