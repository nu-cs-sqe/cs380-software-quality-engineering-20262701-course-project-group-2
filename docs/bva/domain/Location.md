# BVA Analysis: `Location`

`Location` stores integer coordinates. It does not enforce the chess-board range; callers such as BoardController decide whether a coordinate is in `[0,7]`.

## Methods under test: `getColumn()`, `getRow()`

**Expected behavior:** Return the coordinates supplied to the constructor, without clamping or board-range validation.

| Test Case ID                                                               | Method(s) under test      | State of the System  | Expected Output     | Implemented? |
|----------------------------------------------------------------------------|---------------------------|----------------------|---------------------|--------------|
| L8<br><sub>GetColumnAndRow_ZeroColumnLastRow_ReturnStoredCoordinates</sub> | `getColumn()`, `getRow()` | `new Location(0, 7)` | Column `0`; row `7` | :white_check_mark:          |
| L9<br><sub>GetColumnAndRow_LastColumnZeroRow_ReturnStoredCoordinates</sub> | `getColumn()`, `getRow()` | `new Location(7, 0)` | Column `7`; row `0` | :white_check_mark:          |

## Method under test: `equals(Object other)`

| Test Case ID                                                      | Method(s) under test | State of the System                          | Expected Output | Implemented?       |
|-------------------------------------------------------------------|----------------------|----------------------------------------------|-----------------|--------------------|
| L1<br><sub>equals_SameInstance_ReturnTrue</sub>                   | `equals(Object)`     | Compare a Location to itself                 | `true`          | :white_check_mark: |
| L2<br><sub>equals_Null_ReturnFalse</sub>                          | `equals(Object)`     | Compare a Location to `null`                 | `false`         | :white_check_mark: |
| L3<br><sub>equals_DistinctObjectsSameCoordinates_ReturnTrue</sub> | `equals(Object)`     | `(3,4)` compared with a distinct `(3,4)`     | `true`          | :white_check_mark:                |
| L4<br><sub>equals_DifferentColumn_ReturnFalse</sub>               | `equals(Object)`     | `(3,4)` compared with `(2,4)`                | `false`         | :white_check_mark:                |
| L5<br><sub>equals_DifferentRow_ReturnFalse</sub>                  | `equals(Object)`     | `(3,4)` compared with `(3,5)`                | `false`         | :white_check_mark:                |
| L6<br><sub>equals_NonLocation_ReturnFalse</sub>                   | `equals(Object)`     | `(3,4)` compared with a String or other type | `false`         | :white_check_mark:                |

## Method under test: `hashCode()`

The required contract is consistency with `equals`; the exact numeric formula is an implementation detail.

| Test Case ID                                                  | Method(s) under test | State of the System                              | Expected Output  | Implemented? |
|---------------------------------------------------------------|----------------------|--------------------------------------------------|------------------|--------------|
| L7<br><sub>hashCode_EqualLocations_ReturnEqualHashCodes</sub> | `hashCode()`         | Two distinct Locations with the same coordinates | Equal hash codes | :white_check_mark:          |
| L10<br><sub>hashCode_KnownCoordinates_ReturnHashValue</sub>   | `hashCode()`         | `new Location(2, 5)`                             | `31 * 2 + 5` = `67`| :white_check_mark: |
