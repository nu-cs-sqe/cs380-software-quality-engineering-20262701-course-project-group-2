# Deferred / Future Design Scope

This file lists work not present (or not fully complete) in the current source. The implemented behavior is described in `current_design_methods.md`.

## Additional automatic draw rules

- **75-move rule:** not yet tracked or detected. It requires a half-move counter that resets on pawn movement or capture and an automatic draw at 150 half-moves, except where the last move checkmates.

## Already implemented (no longer deferred)

The game now exposes a `GameResult` for checkmate and the implemented draw conditions, shows localized results in `GameOverDialog`, and offers New Game/Exit Game. These do not require a proposed `getWinner()` API or a future winner screen.
Everything else (draw rules, dead position, stalemate, king of the hill game mode)
