# BVA Analysis: `Board`

## Method under test: `getSnapshot()`

**Purpose / use:** Returns an independent representation of the current 8×8 board for Game, controller, and view code.

**Expected behavior:** The returned array has eight rows and eight columns, contains copies of the pieces in the current board state, and cannot be used to mutate the Board's internal array.

### Inputs / state partitions

- board state: newly initialized; later, relocated/captured state;
- square content: `Piece` or `null`;
- coordinates represented in the returned array: `[0, 7]` for rows and columns;
- occupied-square count on a new board: 32;
- piece colors: BLACK and WHITE.

| Test Case ID                                                            | Method(s) under test | State of the System                                                | Expected Output                                                                       | Implemented?       |
|-------------------------------------------------------------------------|----------------------|--------------------------------------------------------------------|---------------------------------------------------------------------------------------|--------------------|
| B1                                                                      | `getSnapshot()`      | Newly initialized `Board`                                          | Exactly 8 rows and 8 columns per row                                                  | :white_check_mark: |
| B2                                                                      | `getSnapshot()`      | Newly initialized `Board`                                          | Boundary positions are correct: `[0][0]` is a BLACK ROOK and `[7][7]` is a WHITE ROOK | :white_check_mark: |
| B3                                                                      | `getSnapshot()`      | Newly initialized `Board`                                          | 32 occupied squares: 16 BLACK, 16 WHITE; 32 empty squares                             | :white_check_mark: |
| B4                                                                      | `getSnapshot()`      | Newly initialized `Board`                                          | All 32 pieces are in their standard starting positions                                | :white_check_mark: |
| B5<br><sub>getSnapshot_ModifyReturnedArray_InternalBoardUnchanged</sub> | `getSnapshot()`      | Obtain snapshot A; set `snapshotA[6][4] = null`; obtain snapshot B | Snapshot B still contains the WHITE PAWN at `[6][4]`                                  | :X:                |
| B6<br><sub>getSnapshot_TwoSnapshots_ReturnDistinctPieceObjects</sub>    | `getSnapshot()`      | Obtain two snapshots from the same Board                           | Corresponding non-null pieces have the same type/color but are distinct objects       | :X:                |

---

## Method under test: `movePiece(Location from, Location to)`

**Purpose / use:** Performs the raw board-state mutation after Game/controller logic has already approved a move.

**Current contract:**

- the source is expected to contain the piece being relocated;
- the destination is expected to be an approved in-board square;
- the source becomes empty;
- the destination receives the moving piece;
- an existing destination piece is replaced, which performs a capture;
- Board does not validate chess legality or switch turns.

| Test Case ID                                                            | Method(s) under test                    | State of the System                                                               | Expected Output                                                    | Implemented?       |
|-------------------------------------------------------------------------|-----------------------------------------|-----------------------------------------------------------------------------------|--------------------------------------------------------------------|--------------------|
| M37<br><sub>movePiece_ToEmptySquare_PieceRelocated</sub>                | `movePiece(Location from, Location to)` | Standard board; move WHITE PAWN `(4,6) → (4,5)`                                   | `[6][4]` is `null`; `[5][4]` is a WHITE PAWN                       | :white_check_mark: |
| M38<br><sub>movePiece_ToEmptySquareTwoRows_PieceRelocated</sub>         | `movePiece(Location from, Location to)` | Standard board; move WHITE PAWN `(4,6) → (4,4)`                                   | `[6][4]` is `null`; `[4][4]` is a WHITE PAWN                       | :white_check_mark: |
| M39<br><sub>movePiece_ToOccupiedSquare_CaptureReplacesDestination</sub> | `movePiece(Location from, Location to)` | After WHITE `(4,6) → (4,4)` and BLACK `(5,1) → (5,3)`; move WHITE `(4,4) → (5,3)` | `[4][4]` is `null`; `[3][5]` is a WHITE PAWN; occupied count is 31 | :white_check_mark: |

## Removed stale API plans

`getPieceAt(...)`, `getValidMovesByPiece(...)`, and `findKing(...)` are not current `Board` methods. They are not active BVA targets. Any future need for them must be reconsidered during the feature that requires them; see [`../../design/future_design_scope.md`](../../design/future_design_scope.md).

---

## Method under test: `replacePiece(Location location, Piece replacement)`

**Purpose / use:** Performs an approved piece replacement for pawn promotion.

**Inputs:** An in-board location and a non-null replacement piece approved by Game.

**Expected behavior:** Stores the supplied piece at the location. Other squares remain unchanged. Board does not validate promotion eligibility or piece choice.

| Test Case ID                                                      | Method(s) under test            | State of the System                                                                                                            | Expected Output                                                                                     | Implemented?       |
|-------------------------------------------------------------------|---------------------------------|--------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|--------------------|
| PPB1<br><sub>ReplacePiece_FirstSquare_StoreWhiteQueen</sub>       | `replacePiece(Location, Piece)` | Standard Board; use existing raw `movePiece((0,6),(0,0))` to stage a WHITE pawn at `(0,0)`; replace it with `new Queen(WHITE)` | `getSnapshot()[0][0]` contains a WHITE QUEEN                                                        | :white_check_mark: |
| PPB2<br><sub>ReplacePiece_LastSquare_StoreBlackRook</sub>         | `replacePiece(Location, Piece)` | Standard Board; stage a BLACK pawn with raw `movePiece((7,1),(7,7))`; replace it with `new Rook(BLACK)`                        | `getSnapshot()[7][7]` contains a BLACK ROOK                                                         | :white_check_mark: |
| PPB3<br><sub>ReplacePiece_OccupiedSquare_PreservePieceCount</sub> | `replacePiece(Location, Piece)` | Stage a WHITE pawn at `(0,0)` as in PPB1; count occupied squares before replacing it with a WHITE QUEEN                        | Occupied count is unchanged by replacement (31 before and after in this fixture)                    | :white_check_mark: |
| PPB4<br><sub>ReplacePiece_OneSquare_PreserveOtherSquares</sub>    | `replacePiece(Location, Piece)` | Standard Board; stage WHITE pawn `(7,6) -> (7,0)`; snapshot before replacement; replace at `(7,0)` with a WHITE QUEEN          | `snapshot[0][7]` contains the replacement; the other 63 squares retain their null/type/color values | :white_check_mark: |

---

## Method under test: `removePiece(Location location)` (planned)

**Purpose / use:** Clears the indicated square, including the pawn captured by en passant. `Game` checks whether the capture is legal; `Board` only removes the piece, without changing turns or other squares.

**Inputs:** An in-board location, whether currently occupied or empty.

| Test Case ID                                                       | Method(s) under test                     | State of the System                                                                         | Expected Output                                                                                  | Implemented?       |
|--------------------------------------------------------------------|------------------------------------------|---------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------------|
| BEP1<br><sub>RemovePiece_OccupiedPawnSquare_ClearsOnlyTarget</sub> | `removePiece(Location)`, `getSnapshot()` | BLACK pawn has moved d7 (3,1) to d5 (3,3); snapshot all 64 squares; call `removePiece(d5)`. | d5 is `null`; occupied-square count decreases by one; all other 63 squares are unchanged.        | :white_check_mark: |
| BEP2<br><sub>RemovePiece_AlreadyEmptySquare_NoOtherChanges</sub>   | `removePiece(Location)`, `getSnapshot()` | Start with empty d5 (3,3); call `removePiece(d5)` once, then again.                         | d5 remains `null`; occupied-square count and all other squares remain unchanged after each call. | :white_check_mark: |
| BEP3<br><sub>RemovePiece_FirstSquare_ClearsBlackRook</sub>         | `removePiece(Location)`, `getSnapshot()` | Standard Board; BLACK ROOK occupies a8 (0,0); call `removePiece(a8)`.                       | a8 becomes empty; occupied-square count changes from 32 to 31; other 63 squares are unchanged.   | :white_check_mark: |
| BEP4<br><sub>RemovePiece_LastSquare_ClearsWhiteRook</sub>          | `removePiece(Location)`, `getSnapshot()` | Standard Board; WHITE ROOK occupies h1 (7,7); call `removePiece(h1)`.                       | h1 becomes empty; occupied-square count changes from 32 to 31; other 63 squares are unchanged.   | :white_check_mark: |
