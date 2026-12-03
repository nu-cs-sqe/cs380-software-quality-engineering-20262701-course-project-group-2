# BVA Analysis: `BoardController`

## Method under test: `handleSquareClick(Location location)`

**Purpose / use:** Converts a BoardView click into selection, reselection, deselection, or delegation of an approved move.

**Current behavior:**

1. off-board click → ignore and preserve current selection;
2. highlighted destination → call `Game.movePiece`, call `Game.switchTurn`, clear selection/highlights;
3. different active-player piece → select it and copy `Game.getPlayableMoves(Game.getLegalMoves(...), ...)` into highlights;
4. every other in-board click → clear selection/highlights.

The selection/delegation unit tests use a mocked Game. C18, C25, C27, and C28 use a real Game; C27 and C28 also verify real Board mutation.

### Nothing selected

| Test Case ID                                                                 | Method(s) under test          | State of the System                                                                | Expected Output                                                    | Implemented?       |
|------------------------------------------------------------------------------|-------------------------------|------------------------------------------------------------------------------------|--------------------------------------------------------------------|--------------------|
| C1<br><sub>HandleSquareClick_SelectOwnPawn_NoPriorSelection_NewSelection</sub>                | `handleSquareClick(Location)` | Mocked standard board; Game reports WHITE; click `(4,6)` and moves `{(4,5),(4,4)}` | selected `(4,6)`; highlights `{(4,5),(4,4)}`                       | :white_check_mark: |
| C2<br><sub>HandleSquareClick_SelectOwnPiece_NoValidDestinations_NoHighlights</sub> | `handleSquareClick(Location)` | Mocked standard board; WHITE; click boxed-in rook `(0,7)`; Game returns `{}`       | selected `(0,7)`; highlights empty                                 | :white_check_mark: |
| C3<br><sub>HandleSquareClick_SelectEmptySquare_NoPriorSelection_NoChange</sub>                    | `handleSquareClick(Location)` | Mocked standard board; WHITE; click empty `(4,4)`                                  | selected `null`; highlights empty                                  | :white_check_mark: |
| C4<br><sub>HandleSquareClick_SelectOpponentPiece_NoPriorSelection_NoChange</sub>                 | `handleSquareClick(Location)` | Mocked standard board; WHITE; click BLACK pawn `(4,1)`                             | selected `null`; highlights empty                                  | :white_check_mark: |
| C24<br><sub>HandleSquareClick_BlackTurn_SelectBlackPiece</sub>        | `handleSquareClick(Location)` | Mock Game reports BLACK turn and black-pawn moves; click `(4,1)`                   | selected `(4,1)`; highlights equal Game result; turn remains BLACK | :white_check_mark: |
| C29<br><sub>HandleSquareClick_GameFiltersDestinations_UsePlayableMovesForHighlights</sub> | `handleSquareClick(Location)`, selection getters | Mock Game reports WHITE; select own pawn `(4,6)`; `getLegalMoves` returns `{(4,5),(4,4)}`; `getPlayableMoves` returns only `{(4,5)}` | Selected square remains `(4,6)`; highlights are exactly `{(4,5)}`; no move or turn switch | :x: |

### Selection populated

| Test Case ID                                                                          | Method(s) under test          | State of the System                                                                       | Expected Output                                                                       | Implemented?       |
|---------------------------------------------------------------------------------------|-------------------------------|-------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------|--------------------|
| C5<br><sub>HandleSquareClick_MoveToHighlightedSquare_MoveCompletedAndTurnProgresses</sub>   | `handleSquareClick(Location)` | Select `(4,6)`; click highlighted `(4,5)`                                                 | `Game.movePiece((4,6),(4,5))` and `switchTurn()` called; selection/highlights cleared | :white_check_mark: |
| C6<br><sub>HandleSquareClick_MoveToHighlightedCaptureSquare_MoveCompletedAndTurnProgresses</sub> | `handleSquareClick(Location)` | Mock board has WHITE `(4,4)`, BLACK `(5,3)`; select WHITE; click highlighted BLACK square | `Game.movePiece((4,4),(5,3))` and `switchTurn()` called; selection/highlights cleared | :white_check_mark: |
| C7<br><sub>HandleSquareClick_ClickSelectedSquareAgain_ClearSelection</sub>            | `handleSquareClick(Location)` | Select `(4,6)`; click `(4,6)` again                                                       | selection/highlights cleared; no move call                                            | :white_check_mark: |
| C8<br><sub>HandleSquareClick_ClickOtherOwnPieceWhileSelected_NewSelection</sub>                    | `handleSquareClick(Location)` | Select WHITE pawn; click WHITE knight `(1,7)`                                             | knight selected; highlights replaced with knight moves                                | :white_check_mark: |
| C9<br><sub>HandleSquareClick_ClickUnhighlightedEmptySquare_ClearSelection</sub>             | `handleSquareClick(Location)` | Select WHITE pawn; click unhighlighted empty `(6,5)`                                      | selection/highlights cleared; no move call                                            | :white_check_mark: |
| C10<br><sub>HandleSquareClick_ClickUnhighlightedOpponentPiece_ClearSelection</sub>         | `handleSquareClick(Location)` | Select WHITE pawn; click unhighlighted BLACK piece `(3,1)`                                | selection/highlights cleared; no move call                                            | :white_check_mark: |
| C11<br><sub>HandleSquareClick_ClickOutsideBoardUpperColumnWhileSelected_NoChange</sub>                                | `handleSquareClick(Location)` | Selection exists; click `(8,5)`                                                           | selection/highlights preserved                                                        | :white_check_mark: |
| C20<br><sub>HandleSquareClick_ClickOutsideBoardLowerColumnWhileSelected_NoChange</sub>                          | `handleSquareClick(Location)` | Selection exists; click `(-1,5)`                                                          | selection/highlights preserved                                                        | :white_check_mark: |
| C21<br><sub>HandleSquareClick_ClickOutsideBoardLowerRowWhileSelected_NoChange</sub>                             | `handleSquareClick(Location)` | Selection exists; click `(5,-1)`                                                          | selection/highlights preserved                                                        | :white_check_mark: |
| C22<br><sub>HandleSquareClick_ClickOutsideBoardUpperRowWhileSelected_NoChange</sub>                                   | `handleSquareClick(Location)` | Selection exists; click `(5,8)`                                                           | selection/highlights preserved                                                        | :white_check_mark: |

---

## Getter methods

| Test Case ID                                                             | Method(s) under test      | State of the System                                    | Expected Output                            | Implemented?       |
|--------------------------------------------------------------------------|---------------------------|--------------------------------------------------------|--------------------------------------------|--------------------|
| C12<br><sub>GetSelectedSquare_NoClick_ReturnNull</sub>                   | `getSelectedSquare()`     | New controller                                         | `null`                                     | :white_check_mark: |
| C13<br><sub>getSelectedSquare_AfterSelection_ReturnLocation</sub>        | `getSelectedSquare()`     | C1 selection performed                                 | `(4,6)`                                    | implemented by C1  |
| C14<br><sub>getSelectedSquare_AfterDelegatedMove_ReturnNull</sub>        | `getSelectedSquare()`     | C5 move delegation completed                           | `null`                                     | implemented by C5  |
| C15<br><sub>GetHighlightedSquares_NoSelection_ReturnEmpty</sub>          | `getHighlightedSquares()` | New controller                                         | empty set                                  | :white_check_mark: |
| C16<br><sub>getHighlightedSquares_SelectedPieceNoMoves_ReturnEmpty</sub> | `getHighlightedSquares()` | C2 selection performed                                 | empty set while selected square is `(0,7)` | implemented by C2  |
| C17<br><sub>getHighlightedSquares_SelectedPawn_ReturnTwo</sub>           | `getHighlightedSquares()` | C1 selection performed                                 | `{(4,5),(4,4)}`                            | implemented by C1  |
| C23<br><sub>GetHighlightedSquares_SelectionWithExactlyOneMove_ReturnOne</sub>     | `getHighlightedSquares()` | Mock Game returns exactly `{(4,6)}` for selected king  | exactly `{(4,6)}`                          | :white_check_mark: |
| C18<br><sub>GetCurrentTurn_OnNewGame_ReturnWhite</sub>                     | `getCurrentTurn()`        | Controller with real new Game                          | WHITE                                      | :white_check_mark: |
| C19<br><sub>getCurrentTurn_AfterRealMove_ReturnBlack</sub>               | `getCurrentTurn()`        | Complete a real WHITE move through the controller      | BLACK                                      | implemented by C27 |
| C25<br><sub>GetBoardSnapshot_FromGame_ReturnInitializedBoard</sub>       | `getBoardSnapshot()`      | Controller with real new Game                          | 8 rows and 8 columns per row               | :white_check_mark: |
| C26<br><sub>getBoardSnapshot_AfterRealMove_ReturnUpdatedBoard</sub>      | `getBoardSnapshot()`      | Complete real WHITE `(4,6) → (4,5)` through controller | source empty; destination WHITE PAWN       | implemented by C27 |

---

## Feature-thread integration cases

These cases use a real Game and Board. They are intentionally separate from C5/C6, which are controller unit tests with mocks.

| Test Case ID                                                                         | Methods under test                                                           | State of the System                                                            | Expected Output                                                                            | Implemented?       |
|--------------------------------------------------------------------------------------|------------------------------------------------------------------------------|--------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------|--------------------|
| C27<br><sub>HandleSquareClick_RealGameOrdinaryMove_UpdateBoardTurnAndSelection</sub> | `handleSquareClick`, `getBoardSnapshot`, `getCurrentTurn`, selection getters | New game; click `(4,6)`, then `(4,5)`                                          | WHITE pawn relocated; turn BLACK; selection/highlights empty                               | :white_check_mark: |
| C28<br><sub>HandleSquareClick_RealGameCapture_UpdateBoardTurnAndPieceCount</sub>     | same feature thread                                                          | Arrange WHITE pawn `(4,4)`, BLACK pawn `(5,3)`, WHITE to move; capture `(5,3)` | WHITE pawn at destination; source empty; 31 pieces; turn BLACK; selection/highlights empty | :white_check_mark: |

## Removed stale API plans

`getGameMode()` and `getWinner()` are not current BoardController methods. They are deferred in [`../../design/future_design_scope.md`](../../design/future_design_scope.md).

## Planned pawn promotion interaction

| Test Case ID | Method(s) under test | State of the System | Expected Output | Implemented? |
|--------------|----------------------|---------------------|-----------------|--------------|
| PPC1<br><sub>IsPromotionPending_NewController_ReturnFalse</sub> | `isPromotionPending()` (planned) | New controller and standard Game | `false`; no board or turn change | :x: |
| PPC2<br><sub>MoveWhitePawnToLastRank_WaitForPromotion</sub> | `handleSquareClick()`; `isPromotionPending()` (planned) | WHITE pawn makes an approved move from row 1 to row 0 | Pawn remains at destination pending choice; turn WHITE; pending true; selection/highlights cleared | :x: |
| PPC3<br><sub>MoveBlackPawnToLastRank_WaitForPromotion</sub> | `handleSquareClick()`; `isPromotionPending()` (planned) | BLACK pawn makes an approved move from row 6 to row 7 | Pawn remains at destination pending choice; turn BLACK; pending true; selection/highlights cleared | :x: |
| PPC4<br><sub>HandleSquareClick_PromotionPending_PreserveState</sub> | `handleSquareClick()` | A promotion is pending; another own-piece square is clicked | No second move or selection; board, turn, and pending state unchanged | :x: |
| PPC5<br><sub>PromotePawn_WhitePendingQueen_CompleteTurn</sub> | `promotePawn(PieceType)` (planned) | WHITE promotion pending; choose QUEEN | WHITE QUEEN replaces pawn; turn becomes BLACK exactly once; pending false; selection/highlights empty | :x: |
| PPC6<br><sub>PromotePawn_BlackPendingKnight_CompleteTurn</sub> | `promotePawn(PieceType)` (planned) | BLACK promotion pending; choose KNIGHT | BLACK KNIGHT replaces pawn; turn becomes WHITE exactly once; pending false | :x: |
| PPC7<br><sub>PromotePawn_KingChoice_PreservePendingState</sub> | `promotePawn(PieceType)` (planned) | Valid pending pawn; choose KING directly | `IllegalArgumentException`; board, turn, and pending state unchanged | :x: |
| PPC8<br><sub>PromotePawn_PawnChoice_PreservePendingState</sub> | `promotePawn(PieceType)` (planned) | Valid pending pawn; choose PAWN directly | `IllegalArgumentException`; board, turn, and pending state unchanged | :x: |
| PPC9<br><sub>PromotePawn_NoPendingPromotion_Reject</sub> | `promotePawn(PieceType)` (planned) | No pending promotion; choose a permitted type | `IllegalStateException`; no domain call or state change | :x: |
| PPC10<br><sub>PromotePawn_AlreadyCompleted_RejectSecondCompletion</sub> | `promotePawn(PieceType)` (planned) | A promotion was already completed; attempt another completion | `IllegalStateException`; replacement remains; no second turn switch | :x: |
| PPC11<br><sub>MoveOrdinaryPawn_SwitchTurnWithoutPendingPromotion</sub> | `handleSquareClick()`; `isPromotionPending()` (planned) | Ordinary approved pawn move below the final rank | Existing movement/turn/selection behavior remains; pending false | :x: |
| PPC12<br><sub>CaptureOnPromotionRank_CompleteOnlyAfterChoice</sub> | `handleSquareClick()`; `promotePawn(PieceType)` (planned) | WHITE pawn (4,1) captures BLACK ROOK (5,0) on the final row, then chooses BISHOP | Before choice, turn WHITE and pending; after choice WHITE BISHOP, turn BLACK; exactly one captured piece removed | :x: |
| PPC13<br><sub>ClickSelfCheckingPromotionDestination_DoNotStartPromotion</sub> | `handleSquareClick()` | Otherwise empty board: pinned WHITE pawn (4,1), WHITE king (4,7), BLACK rook (4,0), BLACK bishop (5,0), BLACK king (7,0); attempt capture (5,0) | Self-checking destination is not highlighted; no mutation, turn change, or pending promotion | :x: |
