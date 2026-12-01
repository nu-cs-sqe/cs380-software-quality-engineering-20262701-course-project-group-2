# Instructor Code Review Feedback

**Contact**: Dr. Yiji Zhang (yiji.zhang@northwestern.edu)

**Purpose of This Document**:
The instructor will perform code review with respect to software design, error handling, format and style on the main branch every week starting Week 6 using the letter grade A standards.
The following chapters of the textbook are considered: Chapter 1, 2, 3, 4, 5, 6, 7, 9, and 10. The corresponding lectures are considered, too.

Please note that this feedback does not include evaluation of your progress, the proper use of linters, the quality of your test cases, or your compliance of TDD/BDD workflow.  
You can find the weekly feedback from your dedicated PM/TA for that.


## Week 10 Code Review
1. `GameStatsView` constructor: should have one more private method for the code in between line 43 and 59.
2. `WelcomeView#validatePlayerNames`: should be broken into many private methods, each having a method name that indicate the check that it is doing.
3. `Piece#getDirectionalMoves`: remove null check. (Uncle Bob argues that if you are not writing an API, then we shouldn't pollute the code with null checks and instead we should make sure to never pass null around.)

## Week 7 Code Review
I have read every line of production code currently in the main branch. It looks like you have addressed the last feedback, and your new code doesn't introduce any new issues. I will do one more code review next week.

## Week 6 Code Review
I have read every line of production code currently in the main branch. The only issue I identified is that the WelcomeView#createWelcomeScreenUI method is too big and should be broken into smaller methods. The code seems to be from the starter code I gave, which is totally fine. But make sure to refactor it according to the Clean Code principles and standards. 
