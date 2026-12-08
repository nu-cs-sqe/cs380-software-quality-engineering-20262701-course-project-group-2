# Current Design Methods

This document describes the classes and responsibilities implemented in the current `src/main/java` tree. It is a description of existing behavior, not a proposed API.

## `Main`

- `main(String[] args)` — schedules `WelcomeView` creation on the Swing event-dispatch thread.

## `domain.Location`

- `getColumn()` / `getRow()` — return zero-based board coordinates.
- `equals(Object)` / `hashCode()` — define coordinate-based identity for move sets and selections.

## `domain.Board`
manages the `Piece[][]` array (moves, removes, and replaces pieces) and has helpers for assisitng with Game calculation

- `Board()` — creates the standard starting position.
- `Board(Board other)` — creates an independent copy of another board.
- `getSnapshot()` — returns an 8×8 array of copied pieces rather than the internal array.
- `movePiece(Location from, Location to)` — relocates a piece, replacing a destination occupant for ordinary captures; move legality is decided elsewhere.
- `removePiece(Location location)` — clears a square (used for an en passant capture).
- `replacePiece(Location location, Piece replacement)` — replaces a piece (used for promotion).
- `afterMove(Piece[][] snapshot, Location from, Location to)` — package-private; returns a copy of the snapshot with the move applied, leaving the input untouched.
- `findKing(Piece[][] boardState, PieceColor color)` — package-private; returns the king's square or throws when that color has no king.
- `pieceAt(Piece[][] boardState, Location location)` — package-private; returns the occupant of a square, or `null`.
- `isBlockedByFriendly(Piece[][] boardState, Piece piece, Location destination)` — package-private; true when the destination holds a piece of the same color.
- `isPathClear(Piece[][] boardState, Location from, Location to)` — package-private; true when no piece lies strictly between the two squares.


## `domain.MoveGenerator`
Generates the actual playable set of moves for the piece including castling rights and the en passant target 

- `getLegalMovesWithSpecialMovesConsidered(Piece[][] snapshot, Location from)` — geometric moves, ordinary captures (excluding king capture), and the en passant and castling candidates that are currently available.
- `getPlayableMoves(Piece[][] snapshot, Set<Location> moves, Location from)` — filters out candidates that would leave the moving side's king in check or capture the opposing king.
- `isInCheck(Piece[][] snapshot, PieceColor color)` — true when any opposing piece can reach that color's king.
- `isCastleMove(Piece[][] snapshot, Location from, Location to)` — validates a castling destination against the king's home square, the remaining right, the own rook, the clear path, and king safety before, during and after the move.
- `castleRookLocation(Location kingDestination)` — maps a castling destination column to its corner rook square.
- `castleRookDestination(Location corner)` — returns the square the corner rook moves to.
- `isEnPassantMove(Piece[][] snapshot, Location from, Location to)` / `canCaptureEnPassant(Piece[][] snapshot, Location target, PieceColor turn)` — validate an en passant capture and decide whether a recorded target is still legally available for repetition counting.
- `simulateMove(Piece[][] snapshot, Location from, Location to)` — returns the snapshot after the move, removing the bypassed pawn in en passant simulations; used for king-safety filtering.

## `domain.GameStatus`
checks status of the game, helper for game calcs

- `isCheckmate(Piece[][] snapshot, PieceColor color)` / `isStalemate(Piece[][] snapshot, PieceColor color)` — checkmate and stalemate from check state plus the absence of a playable move.
- `isDeadPosition(Piece[][] snapshot)` — recognizes bare kings, bare kings plus a single bishop/knight, and bishop-only positions where all bishops occupy the same square color. It does not exhaustively detect every geometrically locked dead position.
- `getResult(Piece[][] snapshot, PieceColor color)` — checkmate first, then `DRAW_STALEMATE`, `DRAW_FIVEFOLD_REPETITION`, `DRAW_DEAD_POSITION` (only in `CLASSIC` mode), `DRAW_SEVENTY_FIVE_MOVES`, or `IN_PROGRESS`.
- `onlySameSquareColorBishops(Piece[][] snapshot)` — package-private static, also exercised directly by `GameHelpersCoverageTest`.

private `hasPlayableMove(...)` and `findNonKingPieces(...)` support the checks above

## `domain.Game`

`Game` is the method aggregate/root which the controller talks to. It manages the turn, the pending move, and the King of the Hill winner.

- `Game()` / `Game(Board board)` / `Game(GameMode mode)` / `Game(Board board, GameMode mode)` — start with WHITE; the supplied board is copied and the initial position is recorded in `GameHistory` using a private `InitialState` during construction.
- `getCurrentTurn()` / `getGameMode()` / `getBoardSnapshot()` — expose the player to move, the selected mode and a defensive board snapshot.
- `getLegalMoves(Location from)` — delegates to `MoveGenerator.getLegalMovesWithSpecialMovesConsidered(...)`.
- `getPlayableMoves(Set<Location> moves, Location from)` — delegates to `MoveGenerator.getPlayableMoves(...)`.
- `movePiece(Location from, Location to)` — executes an approved move, rejects king capture, handles en passant and castling, updates `GameHistory`, latches a King of the Hill win on a legal center arrival, and marks a turn as pending without switching turns.
- `switchTurn()` — changes the player to move and records the resulting position only when a move was pending. A promotion is completed before the controller switches turns.
- `isPromotionRequired(Location location)` / `promotePawn(Location location, PieceType promotionType)` — detect and complete promotion without separately switching turns.
- `isInCheck(PieceColor color)` / `isCheckmate(PieceColor color)` / `isStalemate(PieceColor color)` / `isDeadPosition()` — one-line delegates to `MoveGenerator` or `GameStatus`.
- `isCastleMove(Piece[][] snapshot, Location from, Location to)` / `castleRookLocation(Location kingDestination)` — delegates that keep the snapshot-taking test surface.
- `getResult()` — returns the latched King of the Hill result when present, otherwise delegates to `GameStatus.getResult(...)`.
- private `moveCastleRook(Location kingTo)` and `isHillWinningMove(Piece piece, Location from, Location to)` — castling rook placement and the King of the Hill check (king moving to a playable center square in `KING_OF_THE_HILL` mode).
- private `positionKey()` — combines `GameHelpers.boardPositionKey(...)` with castling rights and a legally available en passant target for repetition counting. The initial position includes the same castling-rights key.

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

Package-private final utility class with `boardPositionKey(Piece[][] snapshot, PieceColor turn)`, which encodes piece locations in row-major order plus the player to move, and `isCenterSquare(Location square)`, which identifies the four central squares used by King of the Hill.

## `domain.piece.Piece`

- `getType()` / `getColor()` — return immutable piece metadata.
- `makeCopy()` — abstract same-type/same-color copy.
- `getValidMoves(Location from)` — abstract geometric move generation.
- `getCaptureMoves(Location from)` — diagonal capture squares; only `Pawn` returns any, every other piece returns an empty set.
- `jumpsOverPieces()` — true only for `Knight`, which tells `MoveGenerator` to skip the path check.
- `mustLandOnEmptySquare()` — true only for `Pawn`, which stops a pawn's forward move from landing on an occupied square.
- `getDirectionalMoves(...)` / `isInsideBoard(...)` — protected helpers.

`Pawn`, `Knight`, `Bishop`, `Rook`, `Queen`, and `King` implement `makeCopy()` and geometric `getValidMoves(...)`; `Pawn` also overrides the capture and empty-square rules and `Knight` overrides `jumpsOverPieces()`. `MoveGenerator` enforces occupancy, special-move, and king-safety rules.

## `controller.BoardController`

- `handleSquareClick(Location)` — selects pieces or executes highlighted moves; promotion defers the turn switch.
- `getSelectedSquare()` / `getHighlightedSquares()` — expose selection and playable destinations.
- `isPromotionPending()` / `promotePawn(PieceType)` — manage promotion and complete the turn after the replacement.
- `getCheckedKingLocation()` — finds the current player's king when in check, for visual highlighting.
- `getCurrentTurn()` / `getGameMode()` / `getBoardSnapshot()` / `getResult()` — delegate game state and result queries to `Game`.

## Views

- `PlayerNames` — a small immutable pair carrying the white and black player names, so the views pass one value instead of two loose strings.
- `BoardViewHandlers` — bundles the three callbacks `BoardView` needs (turn changed, promotion choice, game over), so the view takes one constructor argument instead of three.
- `WelcomeView` — collects player names, validates input, selects among the supported locales and game modes, and launches `MainView` with the selected `GameMode`.
- `MainView` — constructs the game/controller/views for the selected locale and mode, groups the promotion, turn-update and game-over callbacks into `BoardViewHandlers`, and returns players to a new `WelcomeView` when New Game is selected.
- `BoardView` — renders the board, pieces, selections and move indicators, draws the center-square crowns in King of the Hill mode, animates a check glow with a Swing timer, handles clicks/promotion, and reports completed game results. It ignores board clicks after the game is over.
- `GameOverDialog` — takes the `PlayerNames` pair and displays localized checkmate, King of the Hill or draw messages with New Game and Exit Game actions, using the existing UI styling.
- `PromotionChooser` — modal, localized queen/rook/bishop/knight selection with images; promotion cannot be dismissed without choosing.
- `GameStatsView` — displays the `PlayerNames` pair and localized turn information; `refreshCurrentPlayer()` updates after a turn switch.

Localized UI text is provided by the `labels` resource bundles (English, Spanish and French).

## `domain.GameResult`

Current values: `IN_PROGRESS`, `WHITE_WINS`, `BLACK_WINS`, `WHITE_WINS_KING_OF_THE_HILL`, `BLACK_WINS_KING_OF_THE_HILL`, `DRAW_STALEMATE`, `DRAW_FIVEFOLD_REPETITION`, `DRAW_DEAD_POSITION`, and `DRAW_SEVENTY_FIVE_MOVES`.

## `domain.GameMode`

`CLASSIC` and `KING_OF_THE_HILL` are declared. Mode selection and King of the Hill gameplay are wired into `Game` and the views now. Yay
