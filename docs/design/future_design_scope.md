# Deferred / Future Design Scope

This file lists work not present (or not fully complete) in the current source. The implemented behavior is described in `current_design_methods.md`.

## Additional automatic draw rules

- **75-move rule:** not yet tracked or detected. It requires a half-move counter that resets on pawn movement or capture and an automatic draw at 150 half-moves, except where the last move checkmates.
- **Exhaustive dead-position recognition:** `Game.isDeadPosition()` handles bare kings, lone minor pieces, and bishops all confined to the same square color. Other geometrically locked positions can also be dead but are not detected by the current material-based method.

Stalemate, fivefold-repetition counting (including castling rights), and basic dead-position handling already exist. The claim-based threefold repetition and 50-move rule are outside the team's current automatic-draw-only scope.

## King of the Hill game mode

`GameMode` defines `CLASSIC` and `KING_OF_THE_HILL`, but the enum is not used by `Game` or the UI. Future integration would need game-mode selection, center-square win detection, tests, and game-result/UI handling.

## Possible Board queries

Earlier documents proposed `getPieceAt`, `getValidMovesByPiece`, and `findKing`. These methods are not in the current `Board` API. Add them only if a future requirement justifies moving a responsibility into `Board`.

## Already implemented (no longer deferred)

The game now exposes a `GameResult` for checkmate and the implemented draw conditions, shows localized results in `GameOverDialog`, and offers New Game/Exit Game. These do not require a proposed `getWinner()` API or a future winner screen.
