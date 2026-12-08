# BoardView UI Verification Plan

`BoardView` is a View class, so these are UI/acceptance checks rather than non-view BVA cases.

## Current implementation facts

- `BoardView` draws the board and pieces from `BoardController.getBoardSnapshot()`.
- It paints the selected square reported by `BoardController.getSelectedSquare()`.
- It draws centered purple circles on `BoardController.getHighlightedSquares()`.
- The controller obtains highlighted destinations through `Game.getPlayableMoves(...)`.
- The mouse listener forwards the click to the controller, invokes the current-player
  refresh callback if the turn changes, and repaints the board.

## Acceptance checks

| ID | Scenario                                           | Expected UI result                                                  | Status             |
|----|----------------------------------------------------|---------------------------------------------------------------------|--------------------|
| V1 | Select an active-player piece                      | Only `BoardController.getSelectedSquare()` is painted as selected   | :white_check_mark: |
| V2 | Select a piece with two Game-reported destinations | Exactly those two destinations are highlighted                      | :white_check_mark: |
| V3 | Reselect another active-player piece               | Old selection/highlights disappear; new selection/highlights appear | :white_check_mark: |
| V4 | Click an unhighlighted in-board square             | Selection/highlights disappear visually                             | :white_check_mark:                |
| V5 | Complete a legal move                              | Piece redraws at destination; selection/highlights disappear        | :white_check_mark: |
| V6 | Click outside the board component                  | Controller/UI state remains unchanged                               | :white_check_mark:                |

## Check indicator

| ID  | Scenario                        | Expected UI result                       | Status             |
|-----|---------------------------------|------------------------------------------|--------------------|
| CI1 | Current player is not in check  | No red glow                              | :white_check_mark: |
| CI2 | White or Black king is in check | Pulsing red glow behind the checked king | :white_check_mark: |
| CI3 | Check is resolved               | Glow disappears                          | :white_check_mark: |

