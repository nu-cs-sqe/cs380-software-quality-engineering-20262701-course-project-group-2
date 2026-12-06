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
- `getLegalMoves(Location from)` — returns current board-aware moves: piece geometry, blockers, friendly-destination and pawn-capture rules, plus castling when the king would not cross an attacked square. That transit rule is the only king-safety filtering it applies.
- `movePiece(Location from, Location to)` — delegates an approved move to Board without switching turns, relocating the rook as well for a castle.
- `switchTurn()` — toggles WHITE/BLACK.
- `getPlayableMoves(Set<Location> moves, Location from)` — filters candidate moves that leave the moving player's king in check.
- `isInCheck(PieceColor color)` — determines whether the specified color's king is attacked.
- `isCheckmate(PieceColor color)` — determines whether that color is in check with no move that escapes it.
- `getResult()` — returns `IN_PROGRESS`, or the winner when the player to move is checkmated.
- `isCastleMove(Piece[][] snapshot, Location from, Location to)` — whether a king move is a legal castle: king on its home square, right held, own rook on its corner, path clear, and the king not in check, not crossing an attacked square, not landing in check. The single gate used by move generation, `movePiece` and the simulation copy.
- `rookLocationForCastle(Location kingDestination)` — the rook home square for a castling king destination, or `null` when the destination column is not a castling column.
- `isRookOfColor(Piece[][] snapshot, Location location, PieceColor color)` — whether that square holds a rook of that color.

The three castling methods above are the approved design and are not yet in the source tree. Castling covers both colors and both sides; the king may not castle out of, through, or into check, and the squares between king and rook must be empty. `isCastleMove` keeps castling into check out of the `getLegalMoves` contract only for the through-square case that `getPlayableMoves` cannot see; landing in check is still filtered by `getPlayableMoves` like any other king move. The instance move generator offers the castle when `isCastleMove` holds and is renamed `getLegalMovesWithEnPassant` → `getLegalMovesWithSpecialMoves`; `movePiece` and the simulation copy `afterMove` relocate the rook to the square the king crossed, `(from.getColumn() + to.getColumn()) / 2`, so simulation-based check filtering sees the rook move too.

## `domain.GameHistory`

- `recordMove(Piece piece, Location from, Location to)` — records an approved move and derives the en passant target or the castling rights it revokes.
- `getEnPassantTarget(PieceColor capturingColor)` — the en passant target available to that color, or `null`.
- `canCastle(Location rookLocation)` — whether that rook still holds its castling right.
- `disallowCastling(Piece piece, Location from, Location to)` — clears the rights lost by a king move, a rook move, or a capture on a rook home square.

Rights are one `Set<Location>` of rook home squares, seeded at construction with `a1`, `h1`, `a8`, `h8`, so a home square identifies both color and side. `canCastle` and `disallowCastling` are the approved castling design and are not yet in the source tree.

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

Lists how a game stands: `IN_PROGRESS`, `WHITE_WINS`, or `BLACK_WINS`.

## `domain.GameMode`

The enum exists with `CLASSIC` and `KING_OF_THE_HILL`, but it is not connected to Game or the UI in the current source tree.
