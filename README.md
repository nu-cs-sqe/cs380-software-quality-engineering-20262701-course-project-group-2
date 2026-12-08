[![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/main.yml/badge.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/main.yml)

[![Missed Complexity](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/raw/badges/complexity.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/quality-badges.yml)

[![Mutation Score](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/raw/badges/mutation.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/quality-badges.yml)

[![Checkstyle](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/raw/badges/checkstyle.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/quality-badges.yml)

[![SpotBugs](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/raw/badges/spotbugs.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/actions/workflows/quality-badges.yml)

# 2D CHESS GAME

## Contributors
- Annie Liu
- Ian Song
- Andres Arencibia

## Dependencies
- JDK 11
- JUnit 5.10
- Gradle 8.10

## Quality Tools
- Checkstyle
- SpotBugs Gradle Plugin 6.0.25
- JaCoCo
- PIT Gradle Plugin 1.15.0

## Exceptions

### Code Coverage

The JaCoCo coverage report and missed-complexity badge exclude the following classes:

- `view/**`
- `Main.class`
- `domain/GameMode.class`, `domain/piece/PieceColor.class`, and `domain/piece/PieceType.class`

These exclusions affect the coverage/complexity calculations, not whether the excluded code compiles or is checked by Checkstyle and SpotBugs.

### Mutation Testing

View classes and Main.java are excluded from mutation testing because they are responsible for the graphical interface and application startup rather than chess rules or domain logic. View mutations do not need to be killed. The mutation score and mutation badge therefore measure controller.* and domain.* classes.

The following mutants were reviewed and determined to be equivalent:

- `King#getValidMoves`: Changing column addition to subtraction produces the same set because `DIRECTIONS` contains every mirrored direction.
- `King#getValidMoves`: Changing row addition to subtraction produces the same set for the same reason.
- `Knight#getValidMoves`: Changing column addition to subtraction produces the same set because `JUMP_OFFSETS` contains mirrored jumps.
- `Knight#getValidMoves`: Changing row addition to subtraction produces the same set for the same reason.
- `Pawn#getValidMoves`: Replacing the newly created empty set with another empty set does not change the specified collection contents.
- `Game#getLegalMoves`: Changing `isCastleCandidate` to `true` has no effect because `canCastle` still validates and rejects the additional squares; `isCastleCandidate` is only an optimization that avoids unnecessary checks.
- `Game#positionKey`: Checking `{target.getColumn() - 1, target.getColumn() + 1}` in the opposite order yields the same result.
- `Pawn#getCaptureMoves`:  `from.getColumn() + columnOffset` is equivalent to `from.getColumn() - columnOffset` b/c `columnOffset` takes both `-1` and `1`, this only reverses the order in which the two adjacent columns are checked
- `MoveGenerator#canCaptureEnPassant`:  `target.getColumn() + offset` is equivalent to `target.getColumn() - offset` for the same rason as above.

These equivalent mutants are documented exceptions, **not automatically removed** from PIT's calculation by the README.

### Others

Dead-position detection intentionally covers bare kings, a single bishop or knight versus a king, and bishop-only positions where all bishops occupy the same square color. It does not exhaustively detect rare blocked positions where no legal sequence could lead to checkmate.

The project implements automatic draws only; player-claimed threefold repetition, the 50-move rule, and draw by agreement are outside the agreed scope. 

View classes remain subject to Checkstyle and SpotBugs.

https://github.com/nu-cs-sqe