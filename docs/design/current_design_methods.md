# Current Design Methods

This document describes the classes and responsibilities implemented in the current `src/main/java` tree. It is a description of existing behavior, not a proposed API.

## `Main`

- `main(String[] args)` — schedules `WelcomeView` creation on the Swing event-dispatch thread.

## `domain.Location`

- `getColumn()` / `getRow()` — return zero-based board coordinates.
- `equals(Object)` / `hashCode()` — define coordinate-based identity for move sets and selections.

## `domain.Board`

- `Board()` — creates the standard starting position.
- `Board(Board other)` — creates an independent copy of another board.
- `getSnapshot()` — returns an 8×8 array of copied pieces rather than the internal array.
- `movePiece(Location from, Location to)` — relocates a piece, replacing a destination occupant for ordinary captures; move legality is decided elsewhere.
- `removePiece(Location location)` — clears a square (used for an en passant capture).
- `replacePiece(Location location, Piece replacement)` — replaces a piece (used for promotion).

Board owns the mutable `Piece[][]` but does not enforce turns or chess rules.

## `domain.Game`

- `Game()` / `Game(Board board)` — start with WHITE; the supplied board is copied, and the initial position is recorded in `GameHistory` using a private `InitialState` during construction.
- `getCurrentTurn()` / `getBoardSnapshot()` — expose the player to move and a defensive board snapshot.
- `getLegalMoves(Location from)` — generates board-aware movement, ordinary captures, en passant and castling candidates; ordinary moves still require king-safety filtering.
- `getPlayableMoves(Set<Location> moves, Location from)` — excludes moves that would leave the moving side's king in check.
- `movePiece(Location from, Location to)` — executes an approved move; removes the bypassed pawn for en passant or moves the rook during castling, records the move in `GameHistory`, and marks a turn as pending. It does not switch turns.
- `switchTurn()` — changes the player to move and records the resulting position only when a move was pending. A promotion is completed before the controller switches turns.
- `isPromotionRequired(Location location)` / `promotePawn(Location location, PieceType promotionType)` — detect and complete promotion without separately switching turns.
- `isInCheck(PieceColor color)` / `isCheckmate(PieceColor color)` — detect threats and checkmate.
- `isStalemate(PieceColor color)` — true if that color is not in check and has no playable move.
- `isDeadPosition()` — recognizes bare kings, bare kings plus a single bishop/knight, and bishop-only positions where all bishops occupy the same square color. It does not exhaustively detect every geometrically locked dead position.
- `getResult()` — checks for checkmate first, then returns `DRAW_STALEMATE`, `DRAW_FIVEFOLD_REPETITION`, `DRAW_DEAD_POSITION`, or `IN_PROGRESS` as appropriate.
- `isCastleMove(Piece[][] snapshot, Location from, Location to)` — checks the proper two-square destination on the king's home rank, remaining right, own rook, unobstructed path, and king safety before/during/after castling.
- `calculateCastleRookLocation(Location kingDestination)` — maps the castling destination column to its corresponding corner rook square.
- `getLegalMovesWithEnPassant(...)`, `isEnPassantMove(...)` and `isValidEnPassantTarget(...)` — handle en passant move generation and validation.
- `afterMove(...)` — simulates moves for king safety, removing the captured pawn in en passant simulations.
- `hasPlayableMove(...)` — supports checkmate and stalemate detection.
- `positionKey()` / `canCaptureEnPassant(...)` — encode the board, player to move, castling rights, and a *legally available* en passant target for repetition counting. The initial position includes the same castling-rights key.

## `domain.GameHistory`

- `recordMove(Piece piece, Location from, Location to)` — updates en passant availability and revokes castling rights as applicable. This class does not store a full ordered list of moves.
- `getEnPassantTarget(PieceColor capturingColor)` — returns a currently available target for the eligible opposing side.
- `canCastle(Location rookLocation)` — checks whether the specified corner still retains its castling right.
- `getCastlingRightsKey()` — encodes remaining castling rights as `KQkq` (or `-` when none remain) for repetition identity.
- `disallowCastling(Piece piece, Location from, Location to)` — revokes rights following king/rook movement or a move to a rook's corner.
- `recordPosition(String positionKey)` — records a completed position occurrence.
- `getCurrentPositionCount()` — returns the number of occurrences of the current recorded position.
- `isFivefoldRepetition()` — becomes true when that count reaches five.
- `recordHalfMove(Piece piece, boolean capture)` — called by `Game.movePiece` for every half-move; resets the 75-move count on a pawn move or capture, otherwise adds 1.
- `isSeventyFiveMoveDraw()` — true once 150 half-moves in a row had no pawn move and no capture.

`GameHistory` contains an en passant target/eligible capturer, a set of eligible rook corners, and a map of position counts. `Game` determines *when* a completed position should be recorded.

## `domain.GameHelpers`

Package-private utility class with `boardPositionKey(Piece[][] snapshot, PieceColor turn)` to encode piece locations and the player to move, and `findNonKingPieces(Piece[][] snapshot)` plus `onlySameSquareColorBishops(Piece[][] snapshot)` to support dead-position checks.

## `domain.piece.Piece`

- `getType()` / `getColor()` — return immutable piece metadata.
- `makeCopy()` — abstract same-type/same-color copy.
- `getValidMoves(Location from)` — abstract geometric move generation.
- `getDirectionalMoves(...)` / `isInsideBoard(...)` — protected helpers.

`Pawn`, `Knight`, `Bishop`, `Rook`, `Queen`, and `King` implement `makeCopy()` and geometric `getValidMoves(...)`; `Game` enforces occupancy, special-move, and king-safety rules.

## `controller.BoardController`

- `handleSquareClick(Location)` — selects pieces or executes highlighted moves; promotion defers the turn switch.
- `getSelectedSquare()` / `getHighlightedSquares()` — expose selection and playable destinations.
- `isPromotionPending()` / `promotePawn(PieceType)` — manage promotion and complete the turn after the replacement.
- `getCheckedKingLocation()` — finds the current player's king when in check, for visual highlighting.
- `getCurrentTurn()` / `getBoardSnapshot()` / `getResult()` — delegate game state and result queries to `Game`.

## Views

- `WelcomeView` — collects player names, validates input, selects among the supported locales, and launches `MainView`.
- `MainView` — constructs the game/controller/views, wires promotion, turn updates and game-over callbacks, and returns players to a new `WelcomeView` when New Game is selected.
- `BoardView` — renders the board, pieces, selections and move indicators, animates a check glow with a Swing timer, handles clicks/promotion, and reports completed game results. It ignores board clicks after the game is over.
- `GameOverDialog` — displays localized checkmate or draw messages with New Game and Exit Game actions, using the existing UI styling.
- `PromotionChooser` — modal, localized queen/rook/bishop/knight selection with images; promotion cannot be dismissed without choosing.
- `GameStatsView` — displays names and localized turn information; `refreshCurrentPlayer()` updates after a turn switch.

Localized UI text is provided by the `labels` resource bundles (English, Spanish and French).

## `domain.GameResult`

Current values: `IN_PROGRESS`, `WHITE_WINS`, `BLACK_WINS`, `WHITE_WINS_KING_OF_THE_HILL`, `BLACK_WINS_KING_OF_THE_HILL`, `DRAW_STALEMATE`, `DRAW_FIVEFOLD_REPETITION`, `DRAW_DEAD_POSITION`, `DRAW_SEVENTY_FIVE_MOVES`.
## `domain.GameMode`

`CLASSIC` and `KING_OF_THE_HILL` are declared, but mode selection and King of the Hill gameplay are not wired into `Game` or the views.
