# BVA Analysis: `GameStatus`

The package-private result evaluator is exercised through `Game` and existing BVA cases in [`Game.md`](Game.md) and [`GameHistory.md`](GameHistory.md).

| Method(s) under test | Existing BVA cases | Expected behavior | Implemented? |
|----------------------|--------------------|-------------------|--------------|
| `isCheckmate(...)` | CM1–CM5 | Checked player with no playable escape is checkmated. | :white_check_mark: |
| `isStalemate(...)` | ST1–ST3 | Player has no playable moves and is not in check. | :white_check_mark: |
| `isDeadPosition(...)`, `onlySameSquareColorBishops(...)` | DP1–DP13 | Recognize supported material-based dead positions. | :white_check_mark: |
| `getResult(...)` | GR1–GR7, GRF1–GRF8 | Resolve checkmate and automatic draw outcomes, with checkmate taking precedence. | :white_check_mark: |
