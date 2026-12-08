# Week 3 (10/12/2026-10/18/2026)
**Planning and Progress Tracking**:
1. [done] Annie: made team group, set up the repo (no PR links; committed directly to main, since we were [unable to establish branch protection rules anyways](https://edstem.org/us/courses/106417/discussion/8406575?answer=19512752))
2. [done] Andres, Annie, Ian: set up communication avenue (iMessage), got to know each other, decided on project (2-D chess), talked about goals for the course, set up a meeting with Professor Yiji, wrote week 3 report

# Week 4 (10/19/2026-10/25/2026)
**Planning and Progress Tracking**:
1. [done] Andres, Annie, Ian: Create plans for our MVC design
2. [done] Andres, Annie, Ian: Decided on Swing for GUI library
3. [done] Annie: Import and merge starter code into the repo, so that game is setup
4. [done] Andres, Annie, Ian: Create user stories

# Week 5 (10/26/2026-11/01/2026)
**Planning and Progress Tracking**:
1. [done] Annie: BVA for getValidMoves for each piece, getValidMovesByPiece, drawHighlightedSquares, Board.movePiece, Game.movePiece, Game.switchTurn, BoardController.handleSquareClick
   2. PR LINK: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/11
2. [done] Andres: reformatted BVA for consistency
3. [done] Andres: updated design documents with new methods
4. [done] Andres: finalized board setup, refactored code based on model view controller architecture, BVA/TDD for setup portion
   5. PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/9
   6. PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/8
4. [done] Annie & Andres: discuss and align on system design and ideas for the piece move feature
5. [20% done] Ian, Andres, Annie: begin implementing getValidMoves for each piece

# Week 6 (11/01/2026-11/08/2026)
**Planning and Progress Tracking**:
1. [done] Andres: refactoring welcome view code from project feedback
   2. https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/16
3. [95% done] Annie, Ian: new BVA for each piece with getValidMoves. Finished implementing valid moves for queen, rook, bishop, pawn, and king.
   4. https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/11
4. [30% done] Annie: updating boardview to render highlighted squares (no PR yet)
5. [In progress] Andres: validation methods for legal moves in Game class

# Week 7 (11/09/2026-11/15/2026)
**Planning and Progress Tracking**:
1. [done] Ian: final pawn tests and knight implementation for getValidMoves
> PR:https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/11
2. [done] Andres: set up quality tools (checkstyle, pitest, spotbugs, jacoco, ...) and respective badges
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/20
4. [80% done] Annie: implementation for getLegalMoves (adding captures, blocking pieces to getValidMoves)
> PR (just the getLegalMoves implementation): https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/21
5. [in progress] Ian: handleSquareClick method implementation in board controller


# Week 8 (11/16/2026-11/22/2026)
**Planning and Progress Tracking**:
1. [done] Andres: added i8n / locale support
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/25/commits
2. [done] Andres: complete move piece execution implementation
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/24
2. [done] Ian: completed implementing handle square click
>PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/23/commits
4. [20% done] Annie: design and implementation for getPlayableMoves and check safety (ischeck, ischeckmate) 

# Week 9 (11/23/2026-11/30/2026)
we didn't lock in this week sorry (thanksgiving got away from us)
1. [done] Annie: finished implementing getPlayableMoves and check safety (ischeck, ischeckmate)
>PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/30

# Week 10 (12/1/2026-12/7/2026)
1. [done] Annie, Andres: discussion + design to support new game draw user stories, gamehistory class
2. [done] Andres: create new user stories 7-12 for draws + special moves
3. [done] Andres: implemented pawn promotion
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/31
4. [done] Andres: implemented en passant
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/38
5. [done] Ian: implemented ending the game, end game dialog 
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/40
6. [done] Ian: implemented stalemate, draw dialog
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/42
7. [done] Andres: implemented fivefold repetition calculation
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/43
8. [done] Ian: implemented dead position calculation
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/44
9. [done] Annie: implemented castling
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/45
10. [done] Andres: implemented king of the hill mode
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/46
11. [done] Annie, Andres: fixed mutation coverage
> PR 1: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/47
> PR 2: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/49
12. [done] Ian: added 75-move rule
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/52
13. [done] Andres: fix mutation badge (added retry attempts)
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/50
14. [done] Annie: refactoring game class, validating uncle bob's clean code standards on final repo
> PR: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-2/pull/51

# One section per week until the last week of class (the week before the Finals week)


# Week X (XX/XX/2026-XX/XX/2026) TEMPLATE (You can change the format to whatever the team likes better)
**Planning and Progress Tracking**:
1. [done] Person: Task (Links to PR)
2. [not started] Person: Task (Links to PR)
3. [80% done] Person: Task (Links to PR)
