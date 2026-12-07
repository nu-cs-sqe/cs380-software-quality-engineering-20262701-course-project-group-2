# BVA Analysis: `Game`

## Current scope

`Game` owns the Board, the current turn, and board-aware move generation. The current `getLegalMoves(Location)` implementation filters geometric moves for blockers, friendly destinations, pawn forward occupancy, and pawn captures. King safety is checked separately by `getPlayableMoves(...)`.

`Game(Board)` is public dependency injection used by tests.

## Method under test: `getCurrentTurn()`

| Test Case ID                                        | Method(s) under test | State of the System    | Expected Output    | Implemented?       |
|-----------------------------------------------------|----------------------|------------------------|--------------------|--------------------|
| G1<br><sub>getCurrentTurn_NewGame_ReturnWhite</sub> | `getCurrentTurn()`   | Newly initialized Game | `PieceColor.WHITE` | :white_check_mark: |

---

## Method under test: `getBoardSnapshot()`

**Purpose / use:** Delegates access to the current Board snapshot so controllers/views do not own Board directly.

| Test Case ID                                                   | Method(s) under test | State of the System                      | Expected Output                                         | Implemented?       |
|----------------------------------------------------------------|----------------------|------------------------------------------|---------------------------------------------------------|--------------------|
| G5<br><sub>getBoardSnapshot_NewGame_Return8x8Snapshot</sub>    | `getBoardSnapshot()` | Newly initialized Game                   | Non-null snapshot with 8 rows and 8 columns per row     | :white_check_mark: |
| G6<br><sub>getBoardSnapshot_AfterMove_ReturnUpdatedBoard</sub> | `getBoardSnapshot()` | New Game; call `movePiece((4,6), (4,5))` | Source is empty and destination contains the WHITE PAWN | :white_check_mark: |

---

## Method under test: `getLegalMoves(Location from)`

**Purpose / use:** Produces board-aware destinations for the piece at `from`.

**Precondition:** `from` is an in-board square containing a piece. Invalid/empty input behavior is not currently defined and must not be invented as part of the basic Move Piece implementation.

**Output:** An unmodifiable `Set<Location>` containing geometric destinations after current occupancy rules are applied.

### Pawn cases

| Test Case ID                                                          | Method(s) under test           | State of the System                                                        | Expected Output                                  | Implemented?       |
|-----------------------------------------------------------------------|--------------------------------|----------------------------------------------------------------------------|--------------------------------------------------|--------------------|
| M3<br><sub>getLegalMoves_Pawn_FriendlyPieceAhead_ReturnEmpty</sub>    | `getLegalMoves(Location from)` | WHITE pawn `(4,4)`; WHITE piece `(4,3)`                                    | `{}`                                             | :white_check_mark: |
| M4<br><sub>getLegalMoves_Pawn_OneCapturePossible_ReturnTwo</sub>      | `getLegalMoves(Location from)` | WHITE pawn `(4,4)`; BLACK piece `(5,3)`; forward square empty              | `{(4,3), (5,3)}`                                 | :white_check_mark: |
| M5<br><sub>getLegalMoves_Pawn_TwoCapturesPossible_ReturnThree</sub>   | `getLegalMoves(Location from)` | WHITE pawn `(4,4)`; BLACK pieces `(3,3)` and `(5,3)`; forward square empty | `{(4,3), (3,3), (5,3)}`                          | :white_check_mark: |
| M40<br><sub>getLegalMoves_Pawn_StartRowBlockedAhead_ReturnEmpty</sub> | `getLegalMoves(Location from)` | WHITE pawn `(4,6)`; occupied `(4,5)`; `(4,4)` empty                        | `{}`; pawn cannot enter or jump over the blocker | :white_check_mark: |
| M41<br><sub>getLegalMoves_Pawn_FriendlyPieceDiagonal_NotCapture</sub> | `getLegalMoves(Location from)` | WHITE pawn `(4,4)`; WHITE piece `(5,3)`; forward empty                     | `{(4,3)}`                                        | :white_check_mark: |
| M42<br><sub>getLegalMoves_Pawn_OpponentAhead_NotCapture</sub>         | `getLegalMoves(Location from)` | WHITE pawn `(4,4)`; BLACK piece `(4,3)`; diagonals empty                   | `{}`; pawn cannot capture forward                | :white_check_mark: |
| M43<br><sub>getLegalMoves_Pawn_LeftEdge_NoOffBoardDiagonal</sub>      | `getLegalMoves(Location from)` | WHITE pawn `(0,4)`; BLACK piece `(1,3)`                                    | `{(0,3), (1,3)}`; no column `-1`                 | :white_check_mark: |
| M82<br><sub>getLegalMoves_Pawn_RightEdge_NoOffBoardDiagonal</sub>     | `getLegalMoves(Location from)` | WHITE pawn `(7,4)`; BLACK piece `(6,3)`                                    | `{(7,3), (6,3)}`; no column `8`                  | :white_check_mark: |
| M83<br><sub>getLegalMoves_WhitePawn_LastRank_ReturnEmpty</sub>        | `getLegalMoves(Location from)` | WHITE pawn `(4,0)`                                                         | `{}`                                             | :white_check_mark: |
| M84<br><sub>getLegalMoves_BlackPawn_LastRank_ReturnEmpty</sub>        | `getLegalMoves(Location from)` | BLACK pawn `(4,7)`                                                         | `{}`                                             | :white_check_mark: |

### Knight cases

| Test Case ID                                                                         | Method(s) under test           | State of the System                                                           | Expected Output                                            | Implemented?       |
|--------------------------------------------------------------------------------------|--------------------------------|-------------------------------------------------------------------------------|------------------------------------------------------------|--------------------|
| M13<br><sub>getLegalMoves_Knight_JumpsOverBlockers_ExcludesFriendlyDestination</sub> | `getLegalMoves(Location from)` | Standard board; WHITE knight `(1,7)`                                          | `{(0,5), (2,5)}`; own pawn at `(3,6)` excluded             | :white_check_mark: |
| M19<br><sub>getLegalMoves_Knight_AllDestinationsFriendly_ReturnEmpty</sub>           | `getLegalMoves(Location from)` | WHITE knight `(0,0)`; WHITE pieces `(1,2)` and `(2,1)`                        | `{}`                                                       | :white_check_mark: |
| M20<br><sub>getLegalMoves_Knight_OpponentDestination_Included</sub>                  | `getLegalMoves(Location from)` | WHITE knight `(3,4)`; BLACK pawn `(5,3)`; all other knight destinations empty | `{(1,3), (1,5), (2,2), (2,6), (4,2), (4,6), (5,3), (5,5)}` | :white_check_mark: |

### Sliding-piece cases

| Test Case ID                                                                 | Method(s) under test           | State of the System                                                             | Expected Output                                                      | Implemented?       |
|------------------------------------------------------------------------------|--------------------------------|---------------------------------------------------------------------------------|----------------------------------------------------------------------|--------------------|
| M10<br><sub>getLegalMoves_Bishop_FriendlyBlockers_ReturnEmpty</sub>          | `getLegalMoves(Location from)` | WHITE bishop `(2,7)`; WHITE pieces `(1,6)` and `(3,6)`                          | `{}`                                                                 | :white_check_mark: |
| M12<br><sub>getLegalMoves_Bishop_OpponentOnDiagonal_ReturnUpToOpponent</sub> | `getLegalMoves(Location from)` | WHITE bishop `(2,7)`; BLACK pawn `(4,5)`; other squares empty                   | `{(0,5), (1,6), (3,6), (4,5)}`; opponent included, nothing beyond it | :white_check_mark: |
| M6<br><sub>getLegalMoves_Rook_FriendlyBlockers_ReturnEmpty</sub>             | `getLegalMoves(Location from)` | WHITE rook `(0,7)`; WHITE pieces `(0,6)` and `(1,7)`                            | `{}`                                                                 | :white_check_mark: |
| M7<br><sub>getLegalMoves_Rook_PartiallyOpen_ReturnUntilFriendlyBlocker</sub> | `getLegalMoves(Location from)` | Standard board modified so `(7,6)` and `(6,7)` are empty; WHITE blocker `(7,4)` | `{(7,6), (7,5), (6,7)}`                                              | :white_check_mark: |
| M9<br><sub>getLegalMoves_Rook_OpponentBlocker_ReturnUpToOpponent</sub>       | `getLegalMoves(Location from)` | WHITE rook `(7,7)`; BLACK piece `(7,3)`; WHITE piece `(6,7)`                    | `{(7,6), (7,5), (7,4), (7,3)}`                                       | :white_check_mark: |
| M16<br><sub>getLegalMoves_Queen_BoxedIn_ReturnEmpty</sub>                    | `getLegalMoves(Location from)` | Standard board; WHITE queen `(3,7)`                                             | `{}`                                                                 | :white_check_mark: |
| M17<br><sub>getLegalMoves_Queen_FilePartiallyOpened_ReturnTwo</sub>          | `getLegalMoves(Location from)` | Standard board; clear `(3,6)`; WHITE blocker `(3,4)`                            | `{(3,6), (3,5)}`                                                     | :white_check_mark: |
| M23<br><sub>getLegalMoves_Queen_OpponentInFile_ReturnUpToOpponent</sub>      | `getLegalMoves(Location from)` | Standard board; clear `(3,6)`; BLACK pawn `(3,3)`                               | `{(3,6), (3,5), (3,4), (3,3)}`                                       | :white_check_mark: |

### King cases under the current scope

These cases apply occupancy rules only. King-safety restrictions are checked by `getPlayableMoves(...)`.

| Test Case ID                                                        | Method(s) under test           | State of the System                                               | Expected Output | Implemented?       |
|---------------------------------------------------------------------|--------------------------------|-------------------------------------------------------------------|-----------------|--------------------|
| M14<br><sub>getLegalMoves_King_FriendlyNeighbours_ReturnEmpty</sub> | `getLegalMoves(Location from)` | Standard board; WHITE king `(4,7)`                                | `{}`            | :white_check_mark: |
| M15<br><sub>getLegalMoves_King_OneNeighbourFreed_ReturnOne</sub>    | `getLegalMoves(Location from)` | Standard board; clear `(4,6)` and place the moved pawn at `(4,4)` | `{(4,6)}`       | :white_check_mark: |
| M21<br><sub>getLegalMoves_King_OpponentAdjacent_Included</sub>      | `getLegalMoves(Location from)` | Standard board with BLACK pawn at `(4,6)`                         | `{(4,6)}`       | :white_check_mark: |

---

## Method under test: `movePiece(Location from, Location to)`

**Purpose / use:** Delegates an already-approved relocation to Board. It must not switch the turn by itself.

| Test Case ID                                                       | Method(s) under test                    | State of the System                            | Expected Output                                                    | Implemented?       |
|--------------------------------------------------------------------|-----------------------------------------|------------------------------------------------|--------------------------------------------------------------------|--------------------|
| G2<br><sub>movePiece_ApprovedMove_DelegateToBoardAndKeepTurn</sub> | `movePiece(Location from, Location to)` | Inject mocked Board; new Game; `(4,6) → (4,4)` | `Board.movePiece(from,to)` called once; current turn remains WHITE | :white_check_mark: |

---

## Method under test: `switchTurn()`

| Test Case ID                                  | Method(s) under test | State of the System                           | Expected Output            | Implemented?       |
|-----------------------------------------------|----------------------|-----------------------------------------------|----------------------------|--------------------|
| G3<br><sub>switchTurn_White_ReturnBlack</sub> | `switchTurn()`       | New Game; WHITE to move                       | Current turn becomes BLACK | :white_check_mark: |
| G4<br><sub>switchTurn_Black_ReturnWhite</sub> | `switchTurn()`       | Call `switchTurn()` once first; BLACK to move | Current turn becomes WHITE | :white_check_mark: |

---

## Method under test: `isInCheck(PieceColor color)`

**Purpose / use:** Determines whether a player's king is attacked.

**Expected behavior:** Returns `true` when the requested color's king is in check and `false` otherwise.

**Inputs:** current board state and the color whose king is being queried.

**Output:** boolean

| Test Case ID | Method(s) under test          | State of the System                                                         | Expected Output                | Implemented?       |
|--------------|-------------------------------|-----------------------------------------------------------------------------|--------------------------------|--------------------|
| IC1          | `isInCheck(PieceColor color)` | black king `(2,0)`, white bishop `(5,3)`, color = black                     | `true`                         | :white_check_mark: |
| IC2          | `isInCheck(PieceColor color)` | black king `(2,0)`, white bishop `(5,3)`, black pawn `(3,1)`, color = black | `false`                        | :white_check_mark: |
| IC3          | `isInCheck(PieceColor color)` | black king `(4,0)`, white rook `(4,7)`, white pawn `(4,4)`, color = black   | `false`                        | :white_check_mark: |
| IC4          | `isInCheck(PieceColor color)` | white king `(4,6)`, black pawn `(3,5)`, color = white                       | `true`                         | :white_check_mark: |
| IC5          | `isInCheck(PieceColor color)` | black king `(0,0)`, white king `(4,0)`, black rook `(4,7)`, color = black   | `false`                        | :white_check_mark: |
| IC6          | `isInCheck(PieceColor color)` | black king `(4,0)`, white knight `(4,5)`, color = black                     | `false`                        | :white_check_mark: |
| IC7          | `isInCheck(PieceColor color)` | white rook `(4,0)`, color = black, no black king on the board               | throws `IllegalStateException` | :white_check_mark: |

---

## Method under test: `getPlayableMoves(Set<Location> moves, Location from)`

**Purpose / use:** Determines the final set of playable moves that a player can move a piece after checking for king safety.

**Expected behavior:** Removes candidate moves that leave the moving player's king in check or capture the opposing king.

**Inputs:** current board state, an occupied in-board source square, and candidate destinations.

**Output:** An unmodifiable `Set<Location>`.

| Test Case ID                                                                        | Method(s) under test              | State of the System                                                                                                                   | Expected Output                                                                 | Implemented?       |
|-------------------------------------------------------------------------------------|-----------------------------------|---------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|--------------------|
| PM1<br><sub>getPlayableMoves_PawnBlockingCheck_returnEmpty</sub>                    | `getPlayableMoves(Set, Location)` | black king `(2,0)`, white bishop `(5,3)`, black pawn `(3,1)`; input: black pawn                                                       | `{}`; the pawn cannot move anywhere                                             | :white_check_mark: |
| PM2<br><sub>getPlayableMoves_BishopBlockingCheck_returnMultipleAllowableMoves</sub> | `getPlayableMoves(Set, Location)` | black king `(2,0)`, white bishop `(5,3)`, black bishop `(3,1)`; input: black bishop                                                   | `{(4,2), (5,3)}`; `(6,4)` leaves the king in check                              | :white_check_mark: |
| PM3<br><sub>getPlayableMoves_KingInRookCheck_filterMovesStayingOnFile</sub>         | `getPlayableMoves(Set, Location)` | black king `(4,0)`, white rook `(4,7)`; input: black king                                                                             | `{(3,0), (3,1), (5,0), (5,1)}`; `(4,1)` stays on the rook's file                | :white_check_mark: |
| PM4<br><sub>getPlayableMoves_KingAdjacentToRook_keepCapture</sub>                   | `getPlayableMoves(Set, Location)` | black king `(4,1)`, white rook `(4,2)`; input: black king                                                                             | `{(3,0), (3,1), (4,2), (5,0), (5,1)}`; capture kept, `(4,0)` and row 2 filtered | :white_check_mark: |
| PM5<br><sub>getPlayableMoves_KingCaptureDefendedRook_filterCapture</sub>            | `getPlayableMoves(Set, Location)` | black king `(4,1)`, white rook `(4,2)`, white bishop `(6,4)`; input: black king                                                       | `{(3,0), (3,1), (5,0), (5,1)}`; `(4,2)` is defended by the bishop               | :white_check_mark: |
| PM6<br><sub>getPlayableMoves_KnightBlockingCheck_returnBlockAndCapture</sub>        | `getPlayableMoves(Set, Location)` | black king `(4,0)`, white rook `(4,7)`, black knight `(5,5)`; input: black knight                                                     | `{(4,3), (4,7)}`; interpose or capture the checker                              | :white_check_mark: |
| PM7<br><sub>getPlayableMoves_NotInCheck_returnAllMoves</sub>                        | `getPlayableMoves(Set, Location)` | white king `(4,7)`, black king `(4,0)`, white knight `(0,0)`; input: white knight                                                     | `{(1,2), (2,1)}`; no move is filtered when the king is safe                     | :white_check_mark: |
| PM8<br><sub>GetPlayableMoves_PawnCaptureOpposingKing_ExcludeKingSquare</sub>        | `getPlayableMoves(Set, Location)` | Synthetic position: WHITE pawn `(4,1)`, WHITE king `(4,7)`, BLACK king `(5,0)`; `from = (4,1)`; candidates from `getLegalMoves(from)` | `{(4,0)}`; exclude `(5,0)` because an opposing king cannot be captured          | :x:                |

---

## Method under test: `isCheckmate(PieceColor color)`

**Purpose / use:** Determines whether a player has lost by checkmate.

**Expected behavior:** Returns `true` when the requested color is in check and has no legal move that escapes it; otherwise returns `false`.

**Inputs:** current state of the board, color of the player being tested

**Output:** boolean

| Test Case ID | Method(s) under test            | State of the System                                                                                                     | Expected Output                                                   | Implemented?       |
|--------------|---------------------------------|-------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|--------------------|
| CM1          | `isCheckmate(PieceColor color)` | black king `(4,0)`, black pawns `(3,1)`, `(4,1)`, `(5,1)`, white rook `(7,0)`, white king `(7,7)`, color = black        | `true`; no king move, block, or capture                           | :white_check_mark: |
| CM2          | `isCheckmate(PieceColor color)` | black king `(0,0)`, white king `(2,1)`, white queen `(1,2)`, color = black                                              | `false`; stalemate, the king is not in check                      | :white_check_mark: |
| CM3          | `isCheckmate(PieceColor color)` | black king `(4,0)`, white rook `(4,5)`, black knight `(5,3)`, color = black                                             | `false`; `(3,0)` and `(5,0)` are safe escapes                     | :white_check_mark: |
| CM4          | `isCheckmate(PieceColor color)` | black king `(0,0)`, black rooks `(1,0)`, `(1,4)`, black bishop `(0,1)`, white bishop `(3,3)`, color = black             | `false`; rook can block the diagonal at `(1,1)`                   | :white_check_mark: |
| CM5          | `isCheckmate(PieceColor color)` | black king `(0,0)`, black rook `(0,1)`, black bishop `(1,0)`, black knight `(1,1)`, white knight `(1,2)`, color = black | `true`; king boxed in, knight check cannot be blocked or captured | :white_check_mark: |

---

## Method under test: `isCastleMove(Piece[][] snapshot, Location from, Location to)`

**Purpose / use:** Decides whether a king move is a legal castle, so that move generation, `movePiece(...)`, and the simulation copy all answer the same way.

**Expected behavior:** Returns `true` only when the piece at `from` is a KING on its home square (column 4, own home row), the destination is column 6 or 2 on that row, the corner rook still holds its right through `canCastle(...)`, that corner holds a rook of the king's color, every square between king and destination is empty, the king is not in check, and the square the king crosses (column 5 kingside, 3 queenside) is not attacked. The destination square is checked as well, so a castle into an attacked square is rejected here. All three king-safety rules for a castle are answered in one place, and `getPlayableMoves(...)` never alters a castle. The snapshot is not mutated, and every other move returns `false`.

| Test Case ID                                                                     | Method(s) under test                                    | State of the System                                                                                                       | Expected Output                                                                                  | Implemented? |
|----------------------------------------------------------------------------------|---------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------|
| CAS1<br><sub>IsCastleMove_WhiteKingSide_ReturnTrue</sub>                         | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`; `(5,7)` and `(6,7)` empty; `from = (4,7)`, `to = (6,7)`.                            | `true`                                                                                            | :white_check_mark: |
| CAS2<br><sub>IsCastleMove_WhiteQueenSide_ReturnTrue</sub>                        | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(0,7)`; `(1,7)`, `(2,7)`, `(3,7)` empty; `to = (2,7)`.                                      | `true`                                                                                            | :white_check_mark: |
| CAS3<br><sub>IsCastleMove_BlackKingSide_ReturnTrue</sub>                         | `isCastleMove(...)`                                     | BLACK king `(4,0)`, BLACK rook `(7,0)`; `(5,0)` and `(6,0)` empty; `to = (6,0)`.                                           | `true`                                                                                            | :white_check_mark: |
| CAS4<br><sub>IsCastleMove_BlackQueenSide_ReturnTrue</sub>                        | `isCastleMove(...)`                                     | BLACK king `(4,0)`, BLACK rook `(0,0)`; `(1,0)`, `(2,0)`, `(3,0)` empty; `to = (2,0)`.                                      | `true`                                                                                            | :white_check_mark: |
| CAS5<br><sub>IsCastleMove_DestinationNotCastleColumn_ReturnFalse</sub>           | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`; `(5,7)`, `(6,7)` empty; `to = (5,7)`.                                               | `false`; column 5 is a plain king step, not a castle.                                             | :white_check_mark: |
| CAS6<br><sub>IsCastleMove_KingNotOnHomeSquare_ReturnFalse</sub>                  | `isCastleMove(...)`                                     | WHITE king `(3,7)`, WHITE rook `(7,7)`; `(4,7)`, `(5,7)`, `(6,7)` empty; `to = (2,7)`.                                      | `false`; the king has left its home column.                                                       | :white_check_mark: |
| CAS7<br><sub>IsCastleMove_MovingPieceNotKing_ReturnFalse</sub>                   | `isCastleMove(...)`                                     | WHITE ROOK `(4,7)`, WHITE rook `(7,7)`; `(5,7)`, `(6,7)` empty; `from = (4,7)`, `to = (6,7)`.                                | `false`; only a king can castle.                                                                  | :white_check_mark: |
| CAS8<br><sub>IsCastleMove_RightRevoked_ReturnFalse</sub>                         | `recordMove(...)`, `isCastleMove(...)`                  | Standard board; record WHITE KING e1 `(4,7)` to e2 `(4,6)` and back to e1; then `to = (6,7)`.                               | `false`; the board looks reset but the right is gone.                                             | :white_check_mark: |
| CAS9<br><sub>IsCastleMove_CornerRookMissing_ReturnFalse</sub>                    | `isCastleMove(...)`                                     | WHITE king `(4,7)`; `(5,7)`, `(6,7)`, `(7,7)` empty; `to = (6,7)`.                                                          | `false`; no rook on h1.                                                                           | :white_check_mark: |
| CAS10<br><sub>IsCastleMove_EnemyRookOnCorner_ReturnFalse</sub>                   | `isCastleMove(...)`                                     | WHITE king `(4,7)`, BLACK ROOK `(7,7)`; `(5,7)`, `(6,7)` empty; `to = (6,7)`.                                               | `false`; the corner rook is not the king's.                                                       | :white_check_mark: |
| CAS11<br><sub>IsCastleMove_KingsidePathOccupied_ReturnFalse</sub>                | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`, WHITE KNIGHT `(5,7)`; `(6,7)` empty; `to = (6,7)`.                                  | `false`; f1 must be empty.                                                                        | :white_check_mark: |
| CAS12<br><sub>IsCastleMove_QueensideBFileOccupied_ReturnFalse</sub>              | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(0,7)`, WHITE KNIGHT `(1,7)`; `(2,7)` and `(3,7)` empty; `to = (2,7)`.                      | `false`; b1 must be empty too, not only c1 and d1.                                                | :white_check_mark: |
| CAS13<br><sub>IsCastleMove_KingInCheck_ReturnFalse</sub>                         | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`; `(5,7)`, `(6,7)` empty; BLACK ROOK `(4,0)` with `(4,1)`–`(4,6)` empty; `to = (6,7)`. | `false`; a king may not castle out of check.                                                     | :white_check_mark: |
| CAS14<br><sub>IsCastleMove_KingsideTransitSquareAttacked_ReturnFalse</sub>       | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`; `(5,7)`, `(6,7)` empty; BLACK ROOK `(5,0)` with `(5,1)`–`(5,6)` empty; `to = (6,7)`. | `false`; f1 is attacked although e1 and g1 are not.                                              | :white_check_mark: |
| CAS15<br><sub>IsCastleMove_QueensideTransitSquareAttacked_ReturnFalse</sub>      | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(0,7)`; `(1,7)`–`(3,7)` empty; BLACK ROOK `(3,0)` with `(3,1)`–`(3,6)` empty; `to = (2,7)`.  | `false`; d1 is attacked.                                                                          | :white_check_mark: |
| CAS16<br><sub>IsCastleMove_DestinationAttacked_ReturnFalse</sub>                 | `isCastleMove(...)`                                     | WHITE king `(4,7)`, WHITE rook `(7,7)`; `(5,7)` empty; BLACK ROOK `(6,0)` with `(6,1)`–`(6,6)` empty; `to = (6,7)`.          | `false`; g1 is attacked, so the castle is rejected here and never reaches `getPlayableMoves(...)`. | :white_check_mark: |
| CAS17<br><sub>IsCastleMove_BlackQueensideBFileOccupied_ReturnFalse</sub>         | `isCastleMove(...)`                                     | BLACK king `(4,0)`, BLACK rook `(0,0)`, BLACK KNIGHT `(1,0)`; `(2,0)` and `(3,0)` empty; `to = (2,0)`.                      | `false`; b8 must be empty for BLACK as well.                                                      | :white_check_mark: |
| CAS18<br><sub>IsCastleMove_OneSquareQueensideWithRook_ReturnFalse</sub> | `isCastleMove(...)` | WHITE king e1 with white rooks on a1 and h1; destination d1 (one square). | `false`; a normal king move must not be treated as castling. | :white_check_mark: |
| CAS19<br><sub>IsCastleMove_DestinationOnDifferentRank_ReturnFalse</sub> | `isCastleMove(...)` | WHITE king e1, WHITE rook h2; destination g2 instead of g1. | `false`; castling is confined to the king's home rank. | :white_check_mark: |

---

## Method under test: `calculateCastleRookLocation(Location kingDestination)`

**Purpose / use:** Turns the king's castling destination into the square of the rook that castles, so `movePiece(...)` and the simulation copy relocate the correct rook.

**Expected behavior:** Column 6 maps to column 7 and column 2 maps to column 0, on the destination's row. The result is where the rook stands, not where it lands. Any other column returns `null`. The helper checks no rows, rights, occupancy, or attacks; `isCastleMove(...)` owns those rules.

| Test Case ID                                                                | Method(s) under test                       | State of the System                                    | Expected Output                                                              | Implemented? |
|-----------------------------------------------------------------------------|--------------------------------------------|--------------------------------------------------------|------------------------------------------------------------------------------|--------------|
| KR1<br><sub>CalculateCastleRookLocation_WhiteKingSide_ReturnH1</sub>          | `calculateCastleRookLocation(Location)`    | `kingDestination = (6,7)`.                              | `(7,7)`                                                                       | :white_check_mark: |
| KR2<br><sub>CalculateCastleRookLocation_WhiteQueenSide_ReturnA1</sub>         | `calculateCastleRookLocation(Location)`    | `kingDestination = (2,7)`.                              | `(0,7)`                                                                       | :white_check_mark: |
| KR3<br><sub>CalculateCastleRookLocation_BlackKingSide_ReturnH8</sub>          | `calculateCastleRookLocation(Location)`    | `kingDestination = (6,0)`.                              | `(7,0)`                                                                       | :white_check_mark: |
| KR4<br><sub>CalculateCastleRookLocation_BlackQueenSide_ReturnA8</sub>         | `calculateCastleRookLocation(Location)`    | `kingDestination = (2,0)`.                              | `(0,0)`                                                                       | :white_check_mark: |
| KR5<br><sub>CalculateCastleRookLocation_KingHomeColumn_ReturnNull</sub>       | `calculateCastleRookLocation(Location)`    | `kingDestination = (4,7)`.                              | `null`                                                                        | :white_check_mark: |
| KR6<br><sub>CalculateCastleRookLocation_TransitColumn_ReturnNull</sub>        | `calculateCastleRookLocation(Location)`    | `kingDestination = (5,7)`.                              | `null`; the crossed square is not a castling destination.                      | :white_check_mark: |
| KR7<br><sub>CalculateCastleRookLocation_RookHomeColumn_ReturnNull</sub>       | `calculateCastleRookLocation(Location)`    | `kingDestination = (7,7)`.                              | `null`                                                                        | :white_check_mark: |
| KR8<br><sub>CalculateCastleRookLocation_NonHomeRow_MapsColumnOnly</sub>       | `calculateCastleRookLocation(Location)`    | `kingDestination = (6,3)`.                              | `(7,3)`; the row is passed through, and `isCastleMove(...)` rejects the position instead. | :white_check_mark: |

---

## Method under test: `isPromotionRequired(Location location)`

**Purpose / use:** Determines whether a pawn must be promoted.

**Inputs:** Current board state and a non-null, in-board location.

**Expected behavior:** Returns `true` for a WHITE pawn on row `0` or a BLACK pawn on row `7`; otherwise `false`. The result is independent of the current turn. The board and turn remain unchanged.

| Test Case ID                                                               | Method(s) under test            | State of the System                                                        | Expected Output                                     | Implemented?      |
|----------------------------------------------------------------------------|---------------------------------|----------------------------------------------------------------------------|-----------------------------------------------------|-------------------|
| PPG1<br><sub>IsPromotionRequired_WhitePawnBeforeLastRank_ReturnFalse</sub> | `isPromotionRequired(Location)` | WHITE pawn `(4,1)`; query `(4,1)`                                          | `false`                                             | :white_checkmark: |
| PPG2<br><sub>IsPromotionRequired_WhitePawnOnLastRank_ReturnTrue</sub>      | `isPromotionRequired(Location)` | WHITE pawn `(4,0)`; switch the Game turn to BLACK before querying `(4,0)`  | `true`; eligibility does not depend on current turn | :white_checkmark: |
| PPG3<br><sub>IsPromotionRequired_BlackPawnOnLastRank_ReturnTrue</sub>      | `isPromotionRequired(Location)` | BLACK pawn `(4,7)`; newly created Game still has WHITE turn; query `(4,7)` | `true`; eligibility does not depend on current turn | :white_checkmark: |
| PPG4<br><sub>IsPromotionRequired_BlackPawnBeforeLastRank_ReturnFalse</sub> | `isPromotionRequired(Location)` | BLACK pawn `(4,6)`; query `(4,6)`                                          | `false`                                             | :white_checkmark: |
| PPG5<br><sub>IsPromotionRequired_WhitePawnOnOppositeEdge_ReturnFalse</sub> | `isPromotionRequired(Location)` | WHITE pawn `(4,7)` in a synthetic query fixture                            | `false`                                             | :white_checkmark: |
| PPG6<br><sub>IsPromotionRequired_BlackPawnOnOppositeEdge_ReturnFalse</sub> | `isPromotionRequired(Location)` | BLACK pawn `(4,0)` in a synthetic query fixture                            | `false`                                             | :white_checkmark: |
| PPG7<br><sub>IsPromotionRequired_RookOnLastRank_ReturnFalse</sub>          | `isPromotionRequired(Location)` | WHITE ROOK `(4,0)`; query `(4,0)`                                          | `false`                                             | :white_checkmark: |
| PPG8<br><sub>IsPromotionRequired_EmptySquare_ReturnFalse</sub>             | `isPromotionRequired(Location)` | Empty square `(4,0)` in the supplied Board snapshot                        | `false`                                             | :white_checkmark: |
| PPG9<br><sub>IsPromotionRequired_WhitePawnOnLeftFile_ReturnTrue</sub>      | `isPromotionRequired(Location)` | WHITE pawn `(0,0)`                                                         | `true`                                              | :white_checkmark: |
| PPG10<br><sub>IsPromotionRequired_WhitePawnOnRightFile_ReturnTrue</sub>    | `isPromotionRequired(Location)` | WHITE pawn `(7,0)`                                                         | `true`                                              | :white_checkmark: |
| PPG11<br><sub>IsPromotionRequired_BlackPawnOnLeftFile_ReturnTrue</sub>     | `isPromotionRequired(Location)` | BLACK pawn `(0,7)`                                                         | `true`                                              | :white_checkmark: |
| PPG12<br><sub>IsPromotionRequired_BlackPawnOnRightFile_ReturnTrue</sub>    | `isPromotionRequired(Location)` | BLACK pawn `(7,7)`                                                         | `true`                                              | :white_checkmark: |

---

## Method under test: `promotePawn(Location location, PieceType promotionType)`

**Purpose / use:** Replaces an eligible pawn with the selected piece.

**Inputs:** A non-null, in-board location and a non-null `PieceType`.

**Expected behavior:** Replaces the pawn with a QUEEN, ROOK, BISHOP, or KNIGHT of the pawn's color through `Board.replacePiece(...)`, without switching turns. KING/PAWN choices throw `IllegalArgumentException`. An empty square, non-pawn, or pawn on another rank throws `IllegalStateException`. Rejected requests leave the board and turn unchanged.

| Test Case ID                                                             | Method(s) under test               | State of the System                                                                                          | Expected Output                                                                                                                     | Implemented?      |
|--------------------------------------------------------------------------|------------------------------------|--------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|-------------------|
| PPG13<br><sub>PromotePawn_WhitePawnToQueen_ReplaceWithSameColor</sub>    | `promotePawn(Location, PieceType)` | Injected Board snapshot contains WHITE pawn `(4,0)`; set turn to WHITE; choose `QUEEN`                       | Exactly one `replacePiece((4,0), replacement)` call with a concrete `Queen` of color `WHITE` and type `QUEEN`; turn remains WHITE   | :white_checkmark: |
| PPG14<br><sub>PromotePawn_BlackPawnToQueen_ReplaceWithSameColor</sub>    | `promotePawn(Location, PieceType)` | Injected Board snapshot contains BLACK pawn `(4,7)`; leave the newly created Game turn WHITE; choose `QUEEN` | Exactly one `replacePiece((4,7), replacement)` call with a concrete `Queen` of color `BLACK` and type `QUEEN`; turn remains WHITE   | :white_checkmark: |
| PPG15<br><sub>PromotePawn_WhitePawnToRook_ReplaceWithSameColor</sub>     | `promotePawn(Location, PieceType)` | Injected Board snapshot contains WHITE pawn `(4,0)`; set turn to WHITE; choose `ROOK`                        | Exactly one `replacePiece((4,0), replacement)` call with a concrete `Rook` of color `WHITE` and type `ROOK`; turn remains WHITE     | :white_checkmark: |
| PPG16<br><sub>PromotePawn_BlackPawnToRook_ReplaceWithSameColor</sub>     | `promotePawn(Location, PieceType)` | Injected Board snapshot contains BLACK pawn `(4,7)`; set turn to BLACK; choose `ROOK`                        | Exactly one `replacePiece((4,7), replacement)` call with a concrete `Rook` of color `BLACK` and type `ROOK`; turn remains BLACK     | :white_checkmark: |
| PPG17<br><sub>PromotePawn_WhitePawnToBishop_ReplaceWithSameColor</sub>   | `promotePawn(Location, PieceType)` | Injected Board snapshot contains WHITE pawn `(4,0)`; set turn to WHITE; choose `BISHOP`                      | Exactly one `replacePiece((4,0), replacement)` call with a concrete `Bishop` of color `WHITE` and type `BISHOP`; turn remains WHITE | :white_checkmark: |
| PPG18<br><sub>PromotePawn_BlackPawnToBishop_ReplaceWithSameColor</sub>   | `promotePawn(Location, PieceType)` | Injected Board snapshot contains BLACK pawn `(4,7)`; set turn to BLACK; choose `BISHOP`                      | Exactly one `replacePiece((4,7), replacement)` call with a concrete `Bishop` of color `BLACK` and type `BISHOP`; turn remains BLACK | :white_checkmark: |
| PPG19<br><sub>PromotePawn_WhitePawnToKnight_ReplaceWithSameColor</sub>   | `promotePawn(Location, PieceType)` | Injected Board snapshot contains WHITE pawn `(4,0)`; set turn to WHITE; choose `KNIGHT`                      | Exactly one `replacePiece((4,0), replacement)` call with a concrete `Knight` of color `WHITE` and type `KNIGHT`; turn remains WHITE | :white_checkmark: |
| PPG20<br><sub>PromotePawn_BlackPawnToKnight_ReplaceWithSameColor</sub>   | `promotePawn(Location, PieceType)` | Injected Board snapshot contains BLACK pawn `(4,7)`; set turn to BLACK; choose `KNIGHT`                      | Exactly one `replacePiece((4,7), replacement)` call with a concrete `Knight` of color `BLACK` and type `KNIGHT`; turn remains BLACK | :white_checkmark: |
| PPG21<br><sub>PromotePawn_KingChoice_RejectWithoutMutation</sub>         | `promotePawn(Location, PieceType)` | Eligible WHITE pawn `(4,0)`; choose `KING`                                                                   | `IllegalArgumentException`; no Board replacement and no turn change                                                                 | :white_checkmark: |
| PPG22<br><sub>PromotePawn_PawnChoice_RejectWithoutMutation</sub>         | `promotePawn(Location, PieceType)` | Eligible WHITE pawn `(4,0)`; choose `PAWN`                                                                   | `IllegalArgumentException`; no Board replacement and no turn change                                                                 | :white_checkmark: |
| PPG23<br><sub>PromotePawn_EmptySquare_RejectWithoutMutation</sub>        | `promotePawn(Location, PieceType)` | Empty `(4,0)`; choose `QUEEN`                                                                                | `IllegalStateException`; no Board replacement and no turn change                                                                    | :white_checkmark: |
| PPG24<br><sub>PromotePawn_NonPawn_RejectWithoutMutation</sub>            | `promotePawn(Location, PieceType)` | WHITE ROOK `(4,0)`; choose `QUEEN`                                                                           | `IllegalStateException`; existing rook and current turn remain unchanged                                                            | :white_checkmark: |
| PPG25<br><sub>PromotePawn_PawnBeforeLastRank_RejectWithoutMutation</sub> | `promotePawn(Location, PieceType)` | WHITE pawn `(4,1)`; choose `QUEEN`                                                                           | `IllegalStateException`; existing pawn and current turn remain unchanged                                                            | :white_checkmark: |

### Promotion interactions

| Test Case ID                                                                     | Method(s) under test                                                                                   | State of the System                                                                                                                                                                                        | Expected Output                                                                                                                                                            | Implemented?      |
|----------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------|
| PPG26<br><sub>PromotePawn_AfterWhiteCapture_ReplaceCapturedSquare</sub>          | `getPlayableMoves(Set, Location)`, `movePiece(Location, Location)`, `promotePawn(Location, PieceType)` | Standard Board; stage WHITE pawn with `(4,6) -> (4,1)` and BLACK ROOK with `(0,0) -> (5,0)`. From `(4,1)`, use the playable capture `(5,0)`, call `Game.movePiece`, then `promotePawn((5,0), QUEEN)`       | `(4,1)` empty; `(5,0)` WHITE QUEEN; captured rook absent; occupied count decreases by exactly one for capture and stays unchanged for replacement; Game turn remains WHITE | :white_checkmark: |
| PPG27<br><sub>PromotePawn_AfterBlackCapture_ReplaceCapturedSquare</sub>          | `getPlayableMoves(Set, Location)`, `movePiece(Location, Location)`, `promotePawn(Location, PieceType)` | Standard Board; stage BLACK pawn with `(4,1) -> (4,6)` and WHITE ROOK with `(0,7) -> (5,7)`. Set BLACK turn; use playable capture `(4,6) -> (5,7)`, then `promotePawn((5,7), QUEEN)`                       | `(4,6)` empty; `(5,7)` BLACK QUEEN; captured rook absent; occupied count decreases by one for capture only; Game turn remains BLACK                                        | :white_checkmark: |
| PPG28<br><sub>PromotePawn_QueenAttacksKing_CheckDetectedImmediately</sub>        | `promotePawn(Location, PieceType)`, `isInCheck(PieceColor)`                                            | Standard Board; raw setup moves: BLACK king `(4,0) -> (7,0)`; BLACK bishop `(5,0) -> (0,2)`; BLACK knight `(6,0) -> (1,2)`; WHITE pawn `(4,6) -> (4,0)`. Promote `(4,0)` to QUEEN; query BLACK check       | BLACK is not in check before replacement and is in check immediately afterward through empty `(5,0)` and `(6,0)`                                                           | :white_checkmark: |
| PPG29<br><sub>PromotePawn_KnightAttacksKing_CheckDetectedImmediately</sub>       | `promotePawn(Location, PieceType)`, `isInCheck(PieceColor)`                                            | Standard Board; raw setup moves: BLACK king `(4,0) -> (5,2)`; WHITE pawn `(4,6) -> (4,0)`. Promote `(4,0)` to KNIGHT; query BLACK check                                                                    | BLACK is not in check before replacement and is in check afterward from the knight at `(4,0)` attacking `(5,2)`                                                            | :white_checkmark: |
| PPG30<br><sub>PromotePawn_QueenCompletesMate_CheckmateDetected</sub>             | `promotePawn(Location, PieceType)`, `isCheckmate(PieceColor)`                                          | Standard Board; raw setup moves: BLACK king `(4,0) -> (0,0)`; BLACK queen `(3,0) -> (7,2)`; WHITE king `(4,7) -> (2,1)`; WHITE pawn `(0,6) -> (1,0)`. Promote `(1,0)` to QUEEN; query `isCheckmate(BLACK)` | `false` before promotion and `true` afterward: queen checks `(0,0)`; WHITE king `(2,1)` protects `(1,0)`; remaining BLACK pieces cannot remove the adjacent check          | :white_checkmark: |
| PPG31<br><sub>PromotePawn_Knight_UsesKnightMoves</sub>                           | `promotePawn(Location, PieceType)`, `getLegalMoves(Location)`, `movePiece(Location, Location)`         | Standard Board; stage WHITE pawn `(4,6) -> (0,0)` and promote `(0,0)` to KNIGHT. Query moves and relocate that knight to `(1,2)`                                                                           | Occupancy-aware moves from `(0,0)` are `{(1,2),(2,1)}`; after the approved move, `(0,0)` is empty and `(1,2)` contains the WHITE KNIGHT                                    | :white_checkmark: |
| PPG32<br><sub>PromotePawn_ExistingWhiteQueen_AllowAnotherQueen</sub>             | `promotePawn(Location, PieceType)`                                                                     | Standard Board; move BLACK king `(4,0) -> (5,2)` and WHITE pawn `(4,6) -> (4,0)`; the original WHITE queen remains `(3,7)`; promote `(4,0)` to QUEEN                                                       | Both `(3,7)` and `(4,0)` contain WHITE QUEENs; the original queen is unchanged                                                                                             | :white_checkmark: |
| PPG33<br><sub>GetPlayableMoves_PromotionWouldExposeKing_ExcludeDestination</sub> | `getLegalMoves(Location)`, `getPlayableMoves(Set, Location)`                                           | Synthetic position: WHITE king `(0,1)`, WHITE pawn `(3,1)`, BLACK rook `(7,1)`, BLACK king `(7,7)`; query `getPlayableMoves(getLegalMoves((3,1)), (3,1))`                                                  | `getLegalMoves` contains `(3,0)`, but playable moves are `{}` because moving the pawn exposes the WHITE king to the rook                                                   | :white_checkmark: |
| PPG34<br><sub>GetPlayableMoves_PromotionBlocksCheck_IncludeDestination</sub>     | `getLegalMoves(Location)`, `getPlayableMoves(Set, Location)`                                           | Synthetic position: WHITE king `(0,0)`, WHITE pawn `(3,1)`, BLACK rook `(7,0)`, BLACK king `(7,7)`; query playable moves for `(3,1)`                                                                       | WHITE initially is in check; playable moves include exactly `{(3,0)}`, where the pawn can interpose before promotion is completed                                          | :white_checkmark: |

---

## Method under test: `getResult()`

**Purpose / use:** Tells the controller and view whether the game is still being played or how it ended.

**Expected behavior:**

- the player to move is checkmated → the other color wins (`WHITE_WINS` / `BLACK_WINS`);
- the player to move is stalemated → `DRAW_STALEMATE`;
- neither player has enough pieces left to checkmate → `DRAW_DEAD_POSITION`;
- otherwise → `IN_PROGRESS`.

**Inputs:** current state of the board and the current turn

**Output:** `GameResult`

| Test Case ID                                                               | Method(s) under test | State of the System                                                                                                             | Expected Output      | Implemented?       |
|----------------------------------------------------------------------------|----------------------|---------------------------------------------------------------------------------------------------------------------------------|----------------------|--------------------|
| GR1<br><sub>GetResult_NewGame_ReturnInProgress</sub>                       | `getResult()`        | Standard starting board, WHITE to move                                                                                          | `IN_PROGRESS`        | :white_check_mark: |
| GR2<br><sub>GetResult_BlackCheckmatedOnBlackTurn_ReturnWhiteWins</sub>     | `getResult()`        | Position CM1 (black king `(4,0)`, black pawns `(3,1)`, `(4,1)`, `(5,1)`, white rook `(7,0)`, white king `(7,7)`), BLACK to move | `WHITE_WINS`         | :white_check_mark: |
| GR3<br><sub>GetResult_WhiteCheckmatedOnWhiteTurn_ReturnBlackWins</sub>     | `getResult()`        | Mirror of CM1: white king `(4,7)`, white pawns `(3,6)`, `(4,6)`, `(5,6)`, black rook `(7,7)`, black king `(7,0)`, WHITE to move | `BLACK_WINS`         | :white_check_mark: |
| GR4<br><sub>GetResult_BlackStalematedOnBlackTurn_ReturnDrawStalemate</sub> | `getResult()`        | Position ST1 (black king `(0,0)`, white king `(2,1)`, white queen `(1,2)`), BLACK to move                                       | `DRAW_STALEMATE`     | :white_check_mark: |
| GR5<br><sub>GetResult_OnlyKingsLeft_ReturnDrawDeadPosition</sub>           | `getResult()`        | Only white king `(7,7)` and black king `(0,0)`, WHITE to move                                                                   | `DRAW_DEAD_POSITION` | :white_check_mark:                |
| GR6<br><sub>GetResult_SameSquareColorBishops_ReturnDrawDeadPosition</sub> | `getResult()` | Kings plus a white and black bishop on same-colored squares, no other pieces. | `DRAW_DEAD_POSITION` | :white_check_mark: |

---

## En passant (User Story 8 — planned)

Coordinates use `Location(column, row)` with row 0 at BLACK's starting rank. WHITE captures from row 3 into row 2; BLACK captures from row 4 into row 5. The opponent must have advanced a pawn two squares from its starting rank on the immediately preceding move, and the capturing pawn must stand alongside it on an adjacent file. The capturing pawn lands on the empty square the other pawn crossed; `Game` uses `Board.movePiece(...)` to relocate it and the planned `Board.removePiece(...)` to remove the jumped pawn (not `replacePiece(..., null)`).

For these planned cases, use a controlled Board fixture with kings on non-attacked squares and only the stated pieces unless noted; establish a documented "last move" through actual move/history recording, not just by placing adjacent pawns. The current `Game.movePiece(...)` deliberately does not call `switchTurn()`. `getPlayableMoves(...)` and `isCheckmate(...)` must simulate removal of the jumped pawn when evaluating king safety. Ordinary moves and snapshots must not mutate the history.

| Test Case ID                                                        | Method(s) under test                                                 | State of the System                                                                                                                                                                 | Expected Output                                                                                                                                                                       | Implemented?       |
|---------------------------------------------------------------------|----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------|
| GEP1<br><sub>WhiteEnPassant_CapturesLeft</sub>                      | `getLegalMoves`, `getPlayableMoves`, `movePiece`, `getBoardSnapshot` | WHITE pawn e5 (4,3); immediately previous move BLACK PAWN d7 (3,1) to d5 (3,3); WHITE to move.                                                                                      | d6 (3,2) playable; after e5 to d6, WHITE pawn on d6, e5 and d5 empty; the pawn at d5 is removed, not the destination occupant.                                                        | :white_check_mark: |
| GEP2<br><sub>WhiteEnPassant_CapturesRight</sub>                     | `getLegalMoves`, `getPlayableMoves`, `movePiece`, `getBoardSnapshot` | WHITE pawn e5 (4,3); immediately previous move BLACK PAWN f7 (5,1) to f5 (5,3).                                                                                                     | f6 (5,2) playable; WHITE pawn moves to f6, e5 and captured f5 empty.                                                                                                                  | :white_check_mark: |
| GEP3<br><sub>BlackEnPassant_CapturesLeft</sub>                      | `getLegalMoves`, `getPlayableMoves`, `movePiece`, `getBoardSnapshot` | BLACK pawn e4 (4,4); immediately previous move WHITE PAWN d2 (3,6) to d4 (3,4); BLACK to move.                                                                                      | d3 (3,5) playable; BLACK pawn moves to d3, e4 and captured d4 empty.                                                                                                                  | :white_check_mark: |
| GEP4<br><sub>BlackEnPassant_CapturesRight</sub>                     | `getLegalMoves`, `getPlayableMoves`, `movePiece`, `getBoardSnapshot` | BLACK pawn d4 (3,4); immediately previous move WHITE PAWN e2 (4,6) to e4 (4,4).                                                                                                     | e3 (4,5) playable; BLACK pawn moves to e3, d4 and captured e4 empty.                                                                                                                  | :white_check_mark: |
| GEP5<br><sub>WhitePawnAtAFile_CaptureInBounds</sub>                 | `getLegalMoves`, `getPlayableMoves`                                  | WHITE pawn a5 (0,3); last move BLACK PAWN b7 (1,1) to b5 (1,3).                                                                                                                     | b6 (1,2) playable; no move to column -1 or other off-board square.                                                                                                                    | :white_check_mark: |
| GEP6<br><sub>BlackPawnAtHFile_CaptureInBounds</sub>                 | `getLegalMoves`, `getPlayableMoves`                                  | BLACK pawn h4 (7,4); last move WHITE PAWN g2 (6,6) to g4 (6,4).                                                                                                                     | g3 (6,5) playable; no move to column 8 or other off-board square.                                                                                                                     | :white_check_mark: |
| GEP7<br><sub>WhitePawnNotOnFifthRank_NoEnPassant</sub>              | `getLegalMoves`                                                      | WHITE pawn e4 (4,4), BLACK pawn d5 (3,3); last move BLACK PAWN d7 to d5.                                                                                                            | En passant square d6 (3,2) is excluded; ordinary diagonal capture to occupied d5 may still be legal.                                                                                  | :white_check_mark: |
| GEP8<br><sub>BlackPawnNotOnFourthRank_NoEnPassant</sub>             | `getLegalMoves`                                                      | BLACK pawn d5 (3,3), WHITE pawn e4 (4,4); last move WHITE PAWN e2 to e4.                                                                                                            | En passant square e3 (4,5) is excluded; ordinary diagonal capture to occupied e4 may still be legal.                                                                                  | :white_check_mark: |
| GEP9<br><sub>AdjacentPawnOneSquareAdvance_NoEnPassant</sub>         | `getLegalMoves`                                                      | WHITE pawn e5 (4,3); BLACK pawn moved d6 (3,2) to d5 (3,3) in its immediately preceding move.                                                                                       | Empty d6 (3,2) is not an en passant destination because the BLACK pawn advanced only one square.                                                                                      | :white_check_mark: |
| GEP10<br><sub>AdjacentPawnNoMoveHistory_NoEnPassant</sub>           | `getLegalMoves`                                                      | New Game from a prepared Board containing WHITE pawn e5 and BLACK pawn d5; no prior move recorded.                                                                                  | Empty d6 (3,2) is excluded: adjacency by itself does not grant en passant.                                                                                                            | :white_check_mark: |
| GEP11<br><sub>JumpingPawnTwoFilesAway_NoEnPassant</sub>             | `getLegalMoves`                                                      | WHITE pawn e5 (4,3); last move BLACK PAWN c7 (2,1) to c5 (2,3).                                                                                                                     | c6 (2,2) is excluded: the opposing pawn is two files away rather than adjacent.                                                                                                       | :white_check_mark: |
| GEP12<br><sub>OpponentTurnSkipped_EnPassantExpires</sub>            | `getLegalMoves`, `movePiece`, `switchTurn`                           | BLACK d7 to d5 adjacent to WHITE e5; WHITE instead makes another legal move; BLACK then makes a legal reply; WHITE selects e5.                                                      | d6 is not an en passant move on WHITE's next turn; the expired right cannot be revived.                                                                                               | :white_check_mark: |
| GEP13<br><sub>EnPassantIsOptional_NoAutomaticCapture</sub>          | `movePiece`, `getBoardSnapshot`, `switchTurn`                        | WHITE e5 could capture BLACK d5 en passant after BLACK d7 to d5; WHITE chooses a different legal move.                                                                              | BLACK pawn remains on d5; no pawn is automatically captured; opportunity expires after WHITE's move.                                                                                  | :white_check_mark: |
| GEP14<br><sub>TwoWhitePawns_BothCanCaptureSameJump</sub>            | `getLegalMoves`, `getPlayableMoves`                                  | WHITE pawns c5 (2,3) and e5 (4,3); last move BLACK PAWN d7 to d5.                                                                                                                   | Both c5 and e5 can legally move to empty d6 (3,2) en passant; target is not tied to a single capturing pawn.                                                                          | :white_check_mark: |
| GEP15<br><sub>OnlyMostRecentJumpPawnCanBeCaptured</sub>             | `getLegalMoves`, `getBoardSnapshot`                                  | WHITE pawn e5; BLACK pawn d5 was present from earlier; immediately preceding move BLACK PAWN f7 to f5; both d5 and f5 adjacent to e5.                                               | f6 is available for en passant; d6 is not. The pawn at d5 must not be removed when WHITE captures f5.                                                                                 | :white_check_mark: |
| GEP16<br><sub>OrdinaryDiagonalCapture_RemainsAvailable</sub>        | `getLegalMoves`, `getPlayableMoves`, `movePiece`                     | WHITE pawn e5, BLACK piece f6 (5,2); no immediately previous opposing two-square pawn advance; kings safe.                                                                          | Normal capture e5 to occupied f6 stays playable and removes the piece on f6; en passant history is not required.                                                                      | :white_check_mark: |
| GEP17<br><sub>NonPawnOnCrossedSquare_DoesNotCaptureVictim</sub>     | `getLegalMoves`, `movePiece`, `getBoardSnapshot`                     | WHITE BISHOP e5 (4,3) can move to empty d6 (3,2); last move BLACK PAWN d7 to d5 (3,3).                                                                                              | Bishop moves to d6 as an ordinary move; BLACK pawn on d5 remains. En passant removal applies to a capturing pawn only.                                                                | :white_check_mark: |
| GEP18<br><sub>MoveQueries_DoNotConsumeOrMutateHistory</sub>         | `getLegalMoves`, `getPlayableMoves`, `getBoardSnapshot`, `isInCheck` | Eligible WHITE pawn e5 to d6 after BLACK d7 to d5; make several move-generation, king-safety and snapshot queries with no actual move.                                              | d6 remains playable after every query; position, turn, and history are unchanged.                                                                                                     | :white_check_mark: |
| GEP19<br><sub>EnPassantExposesOwnKingToRook_NotPlayable</sub>       | `getLegalMoves`, `getPlayableMoves`                                  | WHITE king h5 (7,3), WHITE pawn g5 (6,3); BLACK rook a5 (0,3), BLACK pawn just advanced f7 to f5 (5,3); BLACK king safe elsewhere, rank 5 otherwise empty.                          | f6 is an en passant candidate from g5 but excluded from playable moves: moving g5 and removing f5 exposes the WHITE king to the rook on a5.                                           | :white_check_mark: |
| GEP20<br><sub>EnPassantRemovesCheckingPawn_Playable</sub>           | `isInCheck`, `getLegalMoves`, `getPlayableMoves`, `movePiece`        | WHITE king e4 (4,4), WHITE pawn e5 (4,3), BLACK pawn just advanced d7 to d5 (3,3), BLACK king h8; other squares empty.                                                              | WHITE is initially in check from BLACK pawn d5; e5 to d6 en passant is playable and removes the check.                                                                                | :white_check_mark: |
| GEP21<br><sub>CheckmateSearch_EnPassantIsOnlyEscape</sub>           | `isInCheck`, `isCheckmate`, `getPlayableMoves`                       | WHITE king e4, WHITE pawn e5, WHITE pawns on d3, d4, e3, f3, f4, f5; BLACK rook d8 guards d5, BLACK king h8; last BLACK move pawn d7 to d5, WHITE to move; all other squares empty. | WHITE is in check from pawn d5; en passant e5 to d6 is a legal escape while all other moves fail to remove check; `isCheckmate(WHITE)` is false.                                      | :white_check_mark: |
| GEP22<br><sub>EnPassantOpensLine_CheckOpponentAfterCapture</sub>    | `movePiece`, `getBoardSnapshot`, `isInCheck`                         | WHITE rook a5 (0,3), WHITE pawn e5 (4,3), WHITE king g1; BLACK king h5 (7,3), BLACK pawn just advanced f7 to f5 (5,3); rank 5 otherwise empty.                                      | After WHITE e5 to f6 en passant, e5 and f5 empty; WHITE rook attacks BLACK king along rank 5, so `isInCheck(BLACK)` is true.                                                          | :white_check_mark: |
| GEP23<br><sub>EnPassantCompletesOnce_TurnAndHistoryConsistent</sub> | `movePiece`, `getBoardSnapshot`, `getCurrentTurn`, `switchTurn`      | WHITE en passant e5 to d6 is eligible; execute the move using `Game.movePiece`, then invoke `switchTurn` once as the current controller does.                                       | Exactly one move/capture occurs; before switch the turn remains WHITE and afterward becomes BLACK; BLACK pawn d5 is removed once, and the previous en passant target is not retained. | :white_check_mark: |
| GEP24<br><sub>BlackEnPassantExposesOwnKingToRook_NotPlayable</sub>  | `getLegalMoves`, `getPlayableMoves`                                  | BLACK king h4 (7,4), BLACK pawn g4 (6,4); WHITE rook a4 (0,4), last move WHITE PAWN f2 to f4 (5,4); WHITE king safe elsewhere, rank 4 otherwise empty.                              | f3 is an en passant candidate from g4 but excluded from playable moves: moving g4 and removing f4 exposes the BLACK king to the rook on a4.                                           | :white_check_mark: |
| GEP25<br><sub>BlackEnPassantRemovesCheckingPawn_Playable</sub>      | `isInCheck`, `getLegalMoves`, `getPlayableMoves`, `movePiece`        | BLACK king e5 (4,3), BLACK pawn e4 (4,4), WHITE pawn just advanced d2 to d4 (3,4), WHITE king a1; other squares empty.                                                              | BLACK is initially in check from WHITE pawn d4; e4 to d3 en passant is playable, captures d4, and removes the check.                                                                  | :white_check_mark: |

---

## Method under test: `isStalemate(PieceColor color)`

**Purpose / use:** Detects a draw where the player to move has no legal move but is not in check.

**Expected behavior:** Returns `true` when `color` is not in check and has no playable move; otherwise `false`.

**Inputs:** current state of the board, color of the player being tested

**Output:** boolean

| Test Case ID | Method(s) under test            | State of the System                                                                      | Expected Output                                                    | Implemented?       |
|--------------|---------------------------------|------------------------------------------------------------------------------------------|--------------------------------------------------------------------|--------------------|
| ST1          | `isStalemate(PieceColor color)` | black king `(0,0)`, white king `(2,1)`, white queen `(1,2)` (same as CM2), color = black | `true`; not in check and no legal move                             | :white_check_mark: |
| ST2          | `isStalemate(PieceColor color)` | Standard starting board, color = white                                                   | `false`; White has legal moves                                     | :white_check_mark: |
| ST3          | `isStalemate(PieceColor color)` | Position CM1, color = black                                                              | `false`; the king is in check, so this is checkmate, not stalemate | :white_check_mark: |

---

## Method under test: `isDeadPosition()`

**Purpose / use:** Detects a draw where neither player has enough pieces left to ever checkmate.

**Expected behavior:** Returns `true` for bare kings, bare kings plus one bishop/knight, or positions where every remaining non-king piece is a bishop confined to the same square color. Otherwise, returns `false`. This is a safe material-based subset of FIDE dead positions, not exhaustive detection of blocked positions.

**Inputs:** current state of the board

**Output:** boolean

| Test Case ID | Method(s) under test | State of the System                                          | Expected Output                        | Implemented?       |
|--------------|----------------------|--------------------------------------------------------------|----------------------------------------|--------------------|
| DP1          | `isDeadPosition()`   | white king `(7,7)`, black king `(0,0)`                       | `true`; king versus king               | :white_check_mark:                |
| DP2          | `isDeadPosition()`   | white king `(7,7)`, black king `(0,0)`, white rook `(3,3)`   | `false`; a rook can checkmate          | :white_check_mark:                |
| DP3          | `isDeadPosition()`   | white king `(7,7)`, black king `(0,0)`, white knight `(3,3)` | `true`; a lone knight cannot checkmate | :white_check_mark:                |
| DP4          | `isDeadPosition()`   | white king `(7,7)`, black king `(0,0)`, white bishop `(3,3)` | `true`; a lone bishop cannot checkmate | :white_check_mark:                |
| DP5 | `isDeadPosition()` | Kings plus one bishop each on the same square color. | `true`; neither side can ever mate. | :white_check_mark: |
| DP6 | `isDeadPosition()` | Kings plus bishops on opposite square colors. | `false`; cooperative checkmate remains possible. | :white_check_mark: |
| DP7 | `isDeadPosition()` | Kings plus three bishops all on the same square color. | `true`, including bishops gained by promotion. | :white_check_mark: |
| DP8 | `isDeadPosition()` | Kings plus a bishop and knight. | `false`; mate is possible. | :white_check_mark: |
| DP9 | `isDeadPosition()` | Kings plus two knights. | `false`; mate is possible even if not forced. | :white_check_mark: |

---

## Fivefold repetition integration — planned (User Story 11)

`GameHistory` will record equivalent positions; `Game` will coordinate recording and return a distinct draw result when the current position appears five times. The result must be recorded **after** a move is fully completed: `movePiece()` and `switchTurn()` are separate in the current project, and promotion may happen between them. The starting position is counted once. The eventual result constant name should be selected during implementation.

| Test Case ID                                             | Method(s) under test                                       | State of the System                                                                                | Expected Output                                                                                                                | Implemented?       |
|----------------------------------------------------------|------------------------------------------------------------|----------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------|--------------------|
| GRF1<br><sub>NewGame_InitialPositionOnce</sub>           | `Game()`, `getResult()` / planned tracking                 | New game, WHITE to move; no completed moves.                                                       | Starting position recorded once; result `IN_PROGRESS`.                                                                         | :white_check_mark: |
| GRF2<br><sub>FourEquivalentPositions_StillPlaying</sub>  | `getResult()` / planned tracking                           | Current nonterminal position has appeared four times, with the same turn and legal rights.         | `IN_PROGRESS`.                                                                                                                 | :white_check_mark: |
| GRF3<br><sub>FifthEquivalentPosition_AutomaticDraw</sub> | `getResult()` / planned tracking                           | A nonterminal position becomes identical to one previously seen four times after a completed move. | Automatic fivefold-repetition draw result, without player claim.                                                               | :white_check_mark: |
| GRF4<br><sub>MoveBeforeSwitchTurn_NotCountedTwice</sub>  | `movePiece`, `switchTurn`, planned `recordPosition`        | Four recorded occurrences of A; perform a move before `switchTurn()`; call result queries.         | No additional turn-complete occurrence until the turn has switched; queries do not record.                                     | :white_check_mark: |
| GRF5<br><sub>PromotionPending_RecordAfterChoice</sub>    | `movePiece`, `promotePawn`, `switchTurn`, planned tracking | Pawn arrives on final rank and awaits promotion selection.                                         | No intermediate pawn-on-last-rank position is counted; promoted piece counted once after the completed turn.                   | :white_check_mark: |
| GRF6<br><sub>EnPassantCapture_RecordsFinalState</sub>    | `movePiece`, `switchTurn`, planned tracking                | Eligible en passant capture is executed.                                                           | Position key includes the capturing pawn at destination, removes captured pawn and expired right, and has next player to move. | :white_check_mark: |
| GRF7<br><sub>CheckmatePriority_ReportsWin</sub>          | `getResult()`                                              | A synthetic terminal state makes both checkmate and fifth-position flags true.                     | Win result takes priority; do not report a draw over checkmate.                                                                | :white_check_mark: |
| GRF8<br><sub>FreshGame_NoPriorRepetitions</sub>          | `Game()`, `getResult()` / planned tracking                 | One completed game had five repetitions; a new `Game` instance begins.                             | No history leaks into the new game; `IN_PROGRESS`.                                                                             | :white_check_mark: |

---

## King of the Hill game mode (User Story 6 — planned)

**Scope:** The existing `GameMode` enum already has `CLASSIC` and `KING_OF_THE_HILL`. King of the Hill adds one victory condition to normal chess: a player wins immediately after a **legal king move** reaches one of the four center squares. The center squares are d5 `(3,3)`, e5 `(4,3)`, d4 `(3,4)`, and e4 `(4,4)`, using `Location(column, row)` and row 0 at the top. Reaching the center with another piece does not win. Normal legal-move and king-safety rules still apply.

**Planned API:** Preserve `Game()` and `Game(Board)` as classic-mode constructors; add a way to select the mode (for example, `Game(GameMode)` and `Game(Board, GameMode)`). `getResult()` should distinguish the new victories from checkmate, using planned results `WHITE_WINS_KING_OF_THE_HILL` and `BLACK_WINS_KING_OF_THE_HILL`, so the existing localized game-over dialog does not incorrectly announce checkmate. No `GameHistory` changes are needed for this feature.

**Fixtures:** Except for the deliberately minimal-material tests, both kings are present in non-attacking locations, and extra material is retained when necessary to avoid an unrelated dead-position draw. For a king-arrival case, begin with the king one legal move away, use `getPlayableMoves(...)` to confirm the destination, then `movePiece(...)` and `switchTurn()`. The result should identify the color of the king that reached the center, not the side whose turn is next. No synthetic move that leaves a king in check counts as a valid arrival.

| Test Case ID | Method(s) under test | State of the System | Expected Output | Implemented? |
|---|---|---|---|---|
| KOH1<br><sub>DefaultGame_RemainsClassic</sub> | `Game()`, `getResult()` | Default game; make an otherwise legal WHITE king move to a center square, with non-dead material on the board. | No King of the Hill victory; classic result rules still apply. | :x: |
| KOH2<br><sub>InjectedBoard_DefaultsClassic</sub> | `Game(Board)`, `getResult()` | Injected board contains a WHITE king on d4 and sufficient additional material to avoid a dead-position draw; no checkmate/stalemate. | No King of the Hill victory; `IN_PROGRESS`. | :x: |
| KOH3<br><sub>ExplicitClassic_NoCenterVictory</sub> | `Game(Board, GameMode)`, `getResult()` (planned) | Explicit `CLASSIC` game; WHITE king has legally reached e4; otherwise nonterminal position. | `IN_PROGRESS`, not a King of the Hill victory. | :x: |
| KOH4<br><sub>KingOfTheHill_StandardStart_InProgress</sub> | `Game(GameMode)`, `getResult()` (planned) | New game in `KING_OF_THE_HILL` mode with the standard initial board. | `IN_PROGRESS`; the game does not end at setup. | :x: |
| KOH5<br><sub>WhiteKing_D4_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; WHITE king legally moves from d3 `(3,5)` to d4 `(3,4)`. | `WHITE_WINS_KING_OF_THE_HILL`; turn has advanced to BLACK. | :x: |
| KOH6<br><sub>WhiteKing_E4_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; WHITE king legally moves from e3 `(4,5)` to e4 `(4,4)`. | `WHITE_WINS_KING_OF_THE_HILL`. | :x: |
| KOH7<br><sub>WhiteKing_D5_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; WHITE king legally moves from c5 `(2,3)` to d5 `(3,3)`. | `WHITE_WINS_KING_OF_THE_HILL`. | :x: |
| KOH8<br><sub>WhiteKing_E5_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; WHITE king legally moves from f5 `(5,3)` to e5 `(4,3)`. | `WHITE_WINS_KING_OF_THE_HILL`. | :x: |
| KOH9<br><sub>BlackKing_D4_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; BLACK to move; BLACK king legally moves from c4 `(2,4)` to d4 `(3,4)`. | `BLACK_WINS_KING_OF_THE_HILL`; turn has advanced to WHITE. | :x: |
| KOH10<br><sub>BlackKing_E4_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; BLACK king legally moves from f4 `(5,4)` to e4 `(4,4)`. | `BLACK_WINS_KING_OF_THE_HILL`. | :x: |
| KOH11<br><sub>BlackKing_D5_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; BLACK king legally moves from d6 `(3,2)` to d5 `(3,3)`. | `BLACK_WINS_KING_OF_THE_HILL`. | :x: |
| KOH12<br><sub>BlackKing_E5_Wins</sub> | `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; BLACK king legally moves from e6 `(4,2)` to e5 `(4,3)`. | `BLACK_WINS_KING_OF_THE_HILL`. | :x: |
| KOH13<br><sub>King_LeftOfCenter_NoWin</sub> | `getResult()` | KOTH mode; a king has legally arrived on c4 `(2,4)`, immediately left of the center columns; nonterminal board. | `IN_PROGRESS`. | :x: |
| KOH14<br><sub>King_RightOfCenter_NoWin</sub> | `getResult()` | KOTH mode; a king has legally arrived on f5 `(5,3)`, immediately right of the center columns; nonterminal board. | `IN_PROGRESS`. | :x: |
| KOH15<br><sub>King_AboveCenter_NoWin</sub> | `getResult()` | KOTH mode; a king has legally arrived on d6 `(3,2)`, immediately above the center rows; nonterminal board. | `IN_PROGRESS`. | :x: |
| KOH16<br><sub>King_BelowCenter_NoWin</sub> | `getResult()` | KOTH mode; a king has legally arrived on e3 `(4,5)`, immediately below the center rows; nonterminal board. | `IN_PROGRESS`. | :x: |
| KOH17<br><sub>NonKingOnCenter_NoWin</sub> | `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; a WHITE knight (or pawn) legally moves to d4; both kings stay outside the center; otherwise nonterminal board. | `IN_PROGRESS`; any piece other than a king occupying the center is insufficient. | :x: |
| KOH18<br><sub>AttackedCenter_IllegalKingMove_NoWin</sub> | `getLegalMoves()`, `getPlayableMoves()`, `getResult()` | KOTH mode; the WHITE king is one square from d4, but a BLACK rook attacks d4. | d4 is absent from playable moves; the attempted move does not result in a KOTH victory. | :x: |
| KOH19<br><sub>OnlyKings_NoCenter_GameContinues</sub> | `getResult()` | KOTH mode; only the two kings remain and neither occupies a center square; a legal route to the center exists. | `IN_PROGRESS`; a center-square victory remains possible even though normal-chess checkmate is impossible. | :x: |
| KOH20<br><sub>OnlyKings_CenterVictory_PrecedesDeadDraw</sub> | `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; only the two kings remain; WHITE makes a legal king move to e4. | `WHITE_WINS_KING_OF_THE_HILL`, not `DRAW_DEAD_POSITION`. | :x: |
| KOH21<br><sub>CheckmateWithoutCenter_StillCheckmate</sub> | `getResult()` | KOTH mode; BLACK is checkmated, with neither king on a center square. | Existing `WHITE_WINS` (checkmate) result; ordinary chess wins remain supported. | :x: |
| KOH22<br><sub>StalemateWithoutCenter_StillDraw</sub> | `getResult()` | KOTH mode; BLACK is stalemated, with neither king on a center square. | Existing `DRAW_STALEMATE` result. | :x: |
| KOH23<br><sub>LegalEscapeFromCheckToCenter_Wins</sub> | `isInCheck()`, `getPlayableMoves()`, `movePiece()`, `switchTurn()`, `getResult()` | KOTH mode; WHITE king is checked on d3; d4 is unattacked and provides a legal escape. | d4 is playable; after the move WHITE wins by King of the Hill. | :x: |
