# Current Design Methods

This document reflects the current source tree.

## `Main`

- `main(String[] args)` — schedules `WelcomeView` creation on the Swing event-dispatch thread.

## `domain.Location`

- `getColumn()` / `getRow()` — return the stored coordinates.
- `equals(Object)` / `hashCode()` — provide coordinate-based equality for sets and highlighted-square membership.

## `domain.Board`

- `getSnapshot()` — returns an 8×8 array containing copies of the current pieces.
- `movePiece(Location from, Location to)` — performs raw relocation/replacement after a move has already been approved.
- `replacePiece(Location location, Piece replacement)` — stores an approved replacement at the location.

Board owns the mutable `Piece[][]`. It does not determine legal moves or switch turns.

## `domain.Game`

- `Game()` — creates a standard Board and starts with WHITE.
- `Game(Board board)` — public dependency injection used by tests.
- `getCurrentTurn()` — returns WHITE or BLACK.
- `getBoardSnapshot()` — delegates to Board.
- `isPromotionRequired(Location location)` — returns whether the square contains a pawn on its color's promotion row.
- `promotePawn(Location location, PieceType promotionType)` — validates eligibility and piece choice, then delegates replacement to Board without switching turns.
- `getLegalMoves(Location from)` — returns current board-aware moves: piece geometry plus blockers/friendly-destination/pawn-capture rules. It does not apply king-safety filtering.
- `movePiece(Location from, Location to)` — delegates an approved move to Board without switching turns.
- `switchTurn()` — toggles WHITE/BLACK.
- `getPlayableMoves(Set<Location> moves, Location from)` — filters candidate moves that leave the moving player's king in check.
- `isInCheck(PieceColor color)` — determines whether the specified color's king is attacked.
- `isCheckmate(PieceColor color)` — determines whether that color is in check with no move that escapes it.
- `getResult()` — returns the winner when the player to move is checkmated, a draw from `checkDraw()`, or `IN_PROGRESS`.
- `isStalemate(PieceColor color)` — true when that color is not in check and has no playable move.
- `isDeadPosition()` — true when neither side can ever checkmate: only the two kings, or the two kings plus one knight or one bishop, are left.

## `domain.piece.Piece`

- `getType()` / `getColor()` — immutable piece metadata.
- `makeCopy()` — abstract same-type/same-color copy.
- `getValidMoves(Location from)` — abstract geometric move generation.
- `toString()` — `<COLOR> <TYPE>`.
- `getDirectionalMoves(...)` / `isInsideBoard(...)` — protected helpers.

`Pawn`, `Knight`, `Bishop`, `Rook`, `Queen`, and `King` implement `makeCopy()` and `getValidMoves(Location)`.

## `controller.BoardController`

- `handleSquareClick(Location)` — handles selection and approved moves, defers the turn change for promotion, and ignores clicks while promotion is pending.
- `getSelectedSquare()` — current controller selection or `null`.
- `getHighlightedSquares()` — destinations filtered by `Game.getPlayableMoves(...)`.
- `isPromotionPending()` — reports whether a pawn is awaiting a promotion choice.
- `promotePawn(PieceType promotionType)` — completes the pending replacement, clears pending state, and switches the turn. Rejects requests when no promotion is pending.
- `getCurrentTurn()` — delegates to Game.
- `getBoardSnapshot()` — delegates to Game.
- `getResult()` — delegates to Game.

## Views

- `WelcomeView` selects the locale, validates player names through shared private checks, and creates `MainView`.
- `MainView` creates the game views and wires the selected-locale promotion chooser, the turn-change callback, and the game-over dialog.
- `BoardView` draws the board and move indicators, forwards clicks, and completes a newly pending promotion after the player chooses a piece - once the game is over it reports the result through a callback and ignores later clicks.
- `GameOverDialog` shows the localized game-over message: the winner's name and color, or the kind of draw.
- `PromotionChooser` shows a required-choice modal dialog with localized labels and the corresponding piece images above them.
- `GameStatsView` displays player names and the localized current player/color. `refreshCurrentPlayer()` updates the indicator after a turn change.

## `domain.GameResult`

Lists how a game stands: `IN_PROGRESS`, `WHITE_WINS`, `BLACK_WINS`, `DRAW_STALEMATE`, `DRAW_FIVEFOLD_REPETITION`, `DRAW_DEAD_POSITION`.

## `domain.GameMode`

The enum exists with `CLASSIC` and `KING_OF_THE_HILL`, but it is not connected to Game or the UI in the current source tree.

## Fivefold repetition (in progress)

`GameHistory` additionally counts recorded position keys, and `Game` records the initial
position and one position per completed turn. The draw result and localized UI message
are not yet implemented at the merged step-14 checkpoint. Castling rights remain
a pending integration with the separate castling work.
