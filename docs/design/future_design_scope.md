# Deferred / Future Design Scope

Implemented behavior is described in `current_design_methods.md`.

- Dead-position detection covers common material-based cases, not every possible blocked position in which checkmate is impossible.
- Player-claimed threefold repetition, the 50-move rule, and draw by agreement are outside the automatic-draw scope.

The 75-move rule, fivefold repetition, stalemate, common dead positions, and King of the Hill are implemented.
