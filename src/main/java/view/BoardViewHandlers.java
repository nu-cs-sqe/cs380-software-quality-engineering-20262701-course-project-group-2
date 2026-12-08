package view;

import domain.GameResult;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.function.Consumer;
import java.util.function.Function;

final class BoardViewHandlers {
    private final Runnable turnChangedHandler;
    private final Function<PieceColor, PieceType> promotionChooser;
    private final Consumer<GameResult> gameOverHandler;

    BoardViewHandlers(Runnable turnChangedHandler,
                      Function<PieceColor, PieceType> promotionChooser,
                      Consumer<GameResult> gameOverHandler) {
        this.turnChangedHandler = turnChangedHandler;
        this.promotionChooser = promotionChooser;
        this.gameOverHandler = gameOverHandler;
    }

    Runnable turnChangedHandler() {
        return turnChangedHandler;
    }

    Function<PieceColor, PieceType> promotionChooser() {
        return promotionChooser;
    }

    Consumer<GameResult> gameOverHandler() {
        return gameOverHandler;
    }
}
