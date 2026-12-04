package domain.game;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.Piece;

final class GameHelpers {
    private GameHelpers() {
    }

    static Square square(int column, int row, Piece piece) {
        return new Square(column, row, piece);
    }

    static Square cleared(int column, int row) {
        return new Square(column, row, null);
    }

    static Game gameOnStandardBoard() {
        return gameOn(new Board().getSnapshot());
    }

    static Game gameWith(Square... placements) {
        return gameOn(placeOn(new Piece[8][8], placements));
    }

    static Game standardGameWith(Square... placements) {
        return gameOn(placeOn(new Board().getSnapshot(), placements));
    }

    static Game gameOn(Piece[][] boardState) {
        Board board = new Board();
        for (int row = 0; row < boardState.length; row++) {
            for (int column = 0; column < boardState[row].length; column++) {
                board.replacePiece(new Location(column, row), boardState[row][column]);
            }
        }
        return new Game(board);
    }

    static Piece[][] placeOn(Piece[][] boardState, Square... placements) {
        for (Square placement : placements) {
            int row = placement.location.getRow();
            int column = placement.location.getColumn();
            boardState[row][column] = placement.piece;
        }
        return boardState;
    }

    static final class Square {
        private final Location location;
        private final Piece piece;

        private Square(int column, int row, Piece piece) {
            this.location = new Location(column, row);
            this.piece = piece;
        }
    }
}
