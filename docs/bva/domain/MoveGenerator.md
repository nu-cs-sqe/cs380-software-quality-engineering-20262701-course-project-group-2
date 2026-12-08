# BVA Analysis: `MoveGenerator`

The package-private move generator is exercised through the public `Game` methods and existing BVA cases in [`Game.md`](Game.md).

| Method(s) under test | Existing BVA cases | Expected behavior | Implemented? |
|----------------------|--------------------|-------------------|--------------|
| `getLegalMovesWithSpecialMovesConsidered(...)` | M3–M5, CAS1–CAS4, GEP1–GEP4, PM8 | Apply occupancy and special-move rules without allowing king capture. | :white_check_mark: |
| `getPlayableMoves(...)`, `simulateMove(...)` | PM1–PM8, GEP19, GEP25 | Reject king-exposing moves and king capture; simulate en passant correctly. | :white_check_mark: |
| `isInCheck(...)` | IC1–IC7 | Recognize attacks on the king. | :white_check_mark: |
| `isCastleMove(...)`, `castleRookLocation(...)` | CAS1–CAS23, KR1–KR4, KR8 | Validate castling and locate the involved rook. | :white_check_mark: |
| `isEnPassantMove(...)`, `canCaptureEnPassant(...)` | GEP1–GEP26 | Enforce the immediate capture window, board boundaries and king safety. | :white_check_mark: |
