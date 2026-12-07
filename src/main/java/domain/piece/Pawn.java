package domain.piece;

import domain.Location;
import java.util.HashSet;
import java.util.Set;

public class Pawn extends Piece {
    private static final int WHITE_START_ROW = 6;
    private static final int BLACK_START_ROW = 1;
    private static final int WHITE_FORWARD = -1;
    private static final int BLACK_FORWARD = 1;

    public Pawn(PieceColor color) {
        super(PieceType.PAWN, color);
    }

    @Override
    public Piece makeCopy() {
        return new Pawn(getColor());
    }

    @Override
    public boolean mustLandOnEmptySquare() {
        return true;
    }

    @Override
    public Set<Location> getCaptureMoves(Location from) {
        Set<Location> moves = new HashSet<>();
        int direction = getColor() == PieceColor.WHITE ? WHITE_FORWARD : BLACK_FORWARD;
        int row = from.getRow() + direction;

        for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
            int column = from.getColumn() + columnOffset;
            if (isInsideBoard(column, row)) {
                moves.add(new Location(column, row));
            }
        }
        return moves;
    }

    public Set<Location> getValidMoves(Location from) {
        Set<Location> moves = new HashSet<>();
        int column = from.getColumn();
        int row = from.getRow();
        int direction = getColor() == PieceColor.WHITE ? WHITE_FORWARD : BLACK_FORWARD;
        int startRow = getColor() == PieceColor.WHITE ? WHITE_START_ROW : BLACK_START_ROW;
        int oneStepRow = row + direction;

        if (!isInsideBoard(column, oneStepRow)) {
            return moves;
        }
        moves.add(new Location(column, oneStepRow));

        if (row == startRow) {
            moves.add(new Location(column, oneStepRow + direction));
        }
        return moves;
    }
}
