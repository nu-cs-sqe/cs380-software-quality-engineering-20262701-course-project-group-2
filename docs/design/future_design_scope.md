# Deferred / Future Design Scope

The items below are not yet implemented.

## End-of-game behavior

Potential capabilities:

- expose a winner after a game-ending condition.

A candidate `getWinner` API requires a defined game-ending state.

## Special chess moves

Deferred:

- castling and castling rights;
- en passant;
- pawn promotion and promotion choice.

## Game modes

`GameMode` exists but is unused. Integrating Classic versus King of the Hill requires explicit requirements, constructor/UI changes, win rules, BVA, and tests.

## Possible Board queries

Earlier documents proposed `getPieceAt`, `getValidMovesByPiece`, and `findKing`. These methods are not in the current source and are not automatically approved. Reintroduce only if a future feature demonstrates a clear responsibility that cannot be expressed cleanly through the current architecture.

## UI synchronization

Planned:

- display a winner when winner behavior exists.
