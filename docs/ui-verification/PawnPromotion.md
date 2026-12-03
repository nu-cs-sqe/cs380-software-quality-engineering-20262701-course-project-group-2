# Pawn Promotion UI Verification Plan

The player must choose Queen, Rook, Bishop, or Knight before play can continue.
The chooser has no Cancel action and cannot be dismissed with its close control or Escape.

## Planned verification cases

| ID    | Scenario                                                                                                                 | Expected result                                                                                            | Status             |
|-------|--------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|--------------------|
| PPV1  | Load the promotion messages for English with the JVM default controlled as English; restore the prior default afterward. | The title, prompt, and four piece labels equal the documented English values.                              | :white_checkmark:  |
| PPV2  | Load the promotion messages for locale es.                                                                               | All six values are Spanish; none silently uses the English fallback.                                       | :white_checkmark:  |
| PPV3  | Load the promotion messages for locale fr.                                                                               | All six values are French; none silently uses the English fallback.                                        | :white_checkmark:  |
| PPV4  | Open the chooser for an existing pending promotion.                                                                      | Exactly QUEEN, ROOK, BISHOP, and KNIGHT are selectable, with localized display labels.                     | :x:                |
| PPV5  | A legal White promotion is pending; the injected chooser returns QUEEN.                                                  | The returned QUEEN is forwarded and the pawn is replaced by a White Queen.                                 | :x:                |
| PPV6  | A legal promotion is pending; the injected chooser returns ROOK.                                                         | The pawn is replaced by a Rook of the mover's color.                                                       | :x:                |
| PPV7  | A legal promotion is pending; the injected chooser returns BISHOP.                                                       | The pawn is replaced by a Bishop of the mover's color.                                                     | :x:                |
| PPV8  | A legal promotion is pending; the injected chooser returns KNIGHT.                                                       | The pawn is replaced by a Knight of the mover's color.                                                     | :x:                |
| PPV9  | White has just reached the promotion rank and the chooser has not yet returned a piece.                                  | The turn remains WHITE and the indicator still names the White player.                                     | :x:                |
| PPV10 | A pending White promotion is completed with a valid choice.                                                              | The indicator changes to the Black player exactly once after completion.                                   | :x:                |
| PPV11 | The required promotion chooser is open; the player presses its window close control.                                     | The chooser remains open until a valid choice is made; no automatic piece selection or turn change occurs. | :white_check_mark: |
| PPV12 | The required promotion chooser is open; the player presses Escape.                                                       | No dismissal, automatic selection, or turn change occurs until a valid piece is chosen.                    | :x:                |
| PPV13 | A White pawn promotes on row 0 to the selected Queen.                                                                    | The source is empty and the destination shows the White Queen image.                                       | :x:                |
| PPV14 | A Black pawn promotes on row 7 to the selected Knight.                                                                   | The source is empty and the destination shows the Black Knight image.                                      | :x:                |
| PPV15 | A White pawn moves diagonally onto row 0, captures an opponent piece, and promotes.                                      | The captured piece is absent; the destination displays only the selected White piece.                      | :x:                |
| PPV16 | A White pawn makes its ordinary first one-square move.                                                                   | The move completes normally, the turn changes once, and no promotion prompt is requested.                  | :x:                |
| PPV17 | The game was started with locale fr; the promotion chooser is opened.                                                    | The chooser displays the French title, prompt, and choices; Cavalier selects KNIGHT.                       | :x:                |
| PPV18 | A promotion chooser is open and the player attempts another board interaction.                                           | The board cannot accept another selection or move before promotion is completed.                           | :x:                |
| PPV19 | The game explicitly requests English while the JVM default locale is French.                                             | All six promotion messages are English; the default locale is restored after the test.                     | :x:                |
| PPV20 | The promotion chooser displays the corresponding images for a white pawn.                                                | Shows white Queen, Rook, Knight, and Bishop                                                                | :white_checkmark:  |
| PPV21 | The promotion chooser displays the corresponding images for a black pawn.                                                | Shows black Queen, Rook, Knight, and Bishop                                                                | :white_checkmark:  |


## Planned resource keys

| Key | `labels.properties` (English) | `labels_es.properties` | `labels_fr.properties` |
|-----|-------------------------------|------------------------|------------------------|
| `promotionTitle` | Pawn Promotion | Promoción de peón | Promotion du pion |
| `promotionPrompt` | Choose a piece for your pawn. | Elige una pieza para tu peón. | Choisissez une pièce pour votre pion. |
| `promotionQueen` | Queen | Dama | Dame |
| `promotionRook` | Rook | Torre | Tour |
| `promotionBishop` | Bishop | Alfil | Fou |
| `promotionKnight` | Knight | Caballo | Cavalier |
