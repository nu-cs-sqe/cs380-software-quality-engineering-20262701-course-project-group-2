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

Board owns the mutable `Piece[][]`. It does not determine legal moves or switch turns.

## `domain.Game`

- `Game()` — creates a standard Board and starts with WHITE.
- `Game(Board board)` — public dependency injection used by tests.
- `getCurrentTurn()` — returns WHITE or BLACK.
- `getBoardSnapshot()` — delegates to Board.
- `getLegalMoves(Location from)` — returns current board-aware moves: piece geometry plus blockers/friendly-destination/pawn-capture rules. It does not apply king-safety filtering.
- `movePiece(Location from, Location to)` — delegates an approved move to Board without switching turns.
- `switchTurn()` — toggles WHITE/BLACK.
- `getPlayableMoves(Set<Location> moves, Location from)` — filters candidate moves that leave the moving player's king in check.
- `isInCheck(PieceColor color)` — determines whether the specified color's king is attacked.
- `isCheckmate(PieceColor color)` — determines whether that color is in check with no move that escapes it.

## `domain.piece.Piece`

- `getType()` / `getColor()` — immutable piece metadata.
- `makeCopy()` — abstract same-type/same-color copy.
- `getValidMoves(Location from)` — abstract geometric move generation.
- `toString()` — `<COLOR> <TYPE>`.
- `getDirectionalMoves(...)` / `isInsideBoard(...)` — protected helpers.

`Pawn`, `Knight`, `Bishop`, `Rook`, `Queen`, and `King` implement `makeCopy()` and `getValidMoves(Location)`.

## `controller.BoardController`

- `handleSquareClick(Location)` — handles selection, reselection, deselection, and approved-move delegation.
- `getSelectedSquare()` — current controller selection or `null`.
- `getHighlightedSquares()` — destinations filtered by `Game.getPlayableMoves(...)`.
- `getCurrentTurn()` — delegates to Game.
- `getBoardSnapshot()` — delegates to Game.

## Views

- `WelcomeView` selects the locale, validates player names through shared private checks, and creates `MainView`.
- `MainView` creates one Game, BoardController, BoardView, and GameStatsView, passing the selected locale and wiring the turn-change callback.
- `BoardView` draws the board, pieces, controller selection, and purple move indicators; forwards clicks; and repaints after controller updates.
- `GameStatsView` displays player names and the localized current player/color. `refreshCurrentPlayer()` updates the indicator after a turn change.

## `domain.GameMode`

The enum exists with `CLASSIC` and `KING_OF_THE_HILL`, but it is not connected to Game or the UI in the current source tree.
