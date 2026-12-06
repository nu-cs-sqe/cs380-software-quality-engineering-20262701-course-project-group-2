# Game Over UI Verification Plan

When a move ends the game, a dialog announces the result in the language chosen on the welcome screen. Clicks do not work after.

## Verification cases

| ID   | Scenario                                                                                               | Expected result                                                                          | Status             |
|------|--------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------|--------------------|
| GOV1 | Build the dialog for `WHITE_WINS` in English, White = Alice, Black = Bob.                              | The message is `Checkmate! Alice (White) wins.`                                          | :white_check_mark: |
| GOV2 | Build the dialog for `BLACK_WINS` in English.                                                          | The message is `Checkmate! Bob (Black) wins.`                                            | :white_check_mark: |
| GOV3 | Build the dialog for `WHITE_WINS` in Spanish.                                                          | The message is `¡Jaque mate! Alice (Blanco) gana.`                                       | :white_check_mark: |
| GOV4 | Build the dialog for `BLACK_WINS` in French.                                                           | The message is `Échec et mat ! Bob (Noir) gagne.`                                        | :white_check_mark: |
| GOV5 | Build the dialog for `IN_PROGRESS`.                                                                    | `IllegalArgumentException`; there is nothing to announce.                                | :white_check_mark: |
| GOV6 | Back-rank position; White clicks rook `(0,5)`, then `(0,0)` (checkmate).                               | The game-over callback runs once with `WHITE_WINS`.                                      | :white_check_mark: |
| GOV7 | Same checkmate, then a click on black pawn `(3,1)`.                                                    | The callback is not called again.                                                        | :white_check_mark: |
| GOV8 | Manual: start a game and play Fool's mate: `(5,6)→(5,5)`, `(4,1)→(4,3)`, `(6,6)→(6,4)`, `(3,0)→(7,4)`. | A "Game Over" dialog says Player 2 (Black) wins; after closing it, board ignores clicks. | :white_check_mark: |

## New Game / Exit and locale verification

| ID    | Scenario                                             | Expected result                                                 | Status             |
|-------|------------------------------------------------------|-----------------------------------------------------------------|--------------------|
| GOV9  | Create a checkmate dialog in English.                | New Game and Exit Game options appear.                          | :white_check_mark: |
| GOV10 | Create a checkmate dialog in Spanish.                | Options are `Nueva partida` and `Salir del juego`.              | :white_check_mark: |
| GOV11 | Create a checkmate dialog in French.                 | Options are `Nouvelle partie` and `Quitter le jeu`.             | :white_check_mark: |
| GOV12 | Click the New Game option in the dialog.             | New-game choice is recorded.                                    | :white_check_mark: |
| GOV13 | Click the Exit Game option in the dialog.            | Exit-game choice is recorded.                                   | :white_check_mark: |
| GOV14 | Manual: complete a checkmate, then choose New Game.  | Completed game closes and a fresh Welcome screen opens.         | :x:                |
| GOV15 | Manual: complete a checkmate, then choose Exit Game. | Completed game closes.                                          | :x:                |
| GOV16 | Manual: complete a checkmate in each locale.         | Same purple/white Arial UI style; localized result and buttons. | :x:                |
