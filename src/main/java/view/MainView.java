package view;

import controller.BoardController;
import domain.Game;
import domain.GameMode;
import domain.GameResult;
import java.awt.BorderLayout;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.JFrame;

public class MainView extends JFrame {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 1200;

    private final PlayerNames players;
    private final BoardController boardController;
    private final Locale locale;
    private GameStatsView gameStatsView;

    public MainView(String player1Name, String player2Name, Locale locale) {
        this(new PlayerNames(player1Name, player2Name), locale, GameMode.CLASSIC);
    }

    public MainView(PlayerNames players, Locale locale, GameMode mode) {
        this.players = players;
        this.locale = locale;

        Game game = new Game(mode);
        boardController = new BoardController(game);

        configureMainView();
        addGameStatsView();
        addBoardView();

        setVisible(true);
        validate();
    }

    private void configureMainView() {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);

        setTitle(labels.getString("gameWindowTitle"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLocationRelativeTo(null);
    }

    private void addGameStatsView() {
        gameStatsView = new GameStatsView(players, boardController, locale);
        add(gameStatsView, BorderLayout.PAGE_START);
    }

    private void addBoardView() {
        BoardView boardView = new BoardView(
                boardController,
                gameStatsView::refreshCurrentPlayer,
                color -> new PromotionChooser(locale, color).showDialog(this),
                this::showGameOverDialog
        );
        add(boardView, BorderLayout.CENTER);
    }

    private void showGameOverDialog(GameResult result) {
        new GameOverDialog(locale, players, result).showDialog(
                this, this::returnToWelcome, this::dispose);
    }

    private void returnToWelcome() {
        dispose();
        new WelcomeView().setVisible(true);
    }
}
