# BVA Analysis: `GameHelpers`

The package-private utility methods are exercised through the existing BVA cases in [`Game.md`](Game.md) and [`GameHistory.md`](GameHistory.md).

| Method(s) under test | Existing BVA cases | Expected behavior | Implemented? |
|----------------------|--------------------|-------------------|--------------|
| `boardPositionKey(...)` | GRF1–GRF5, GHR14–GHR19 | Encode piece positions and side to move for repetition identity. | :white_check_mark: |
| `isCenterSquare(...)` | KOH5–KOH16 | Recognize only d4, e4, d5 and e5. | :white_check_mark: |
