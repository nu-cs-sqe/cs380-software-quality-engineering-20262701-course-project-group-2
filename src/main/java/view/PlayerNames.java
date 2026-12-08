package view;

final class PlayerNames {
    private final String white;
    private final String black;

    PlayerNames(String white, String black) {
        this.white = white;
        this.black = black;
    }

    String white() {
        return white;
    }

    String black() {
        return black;
    }
}
