# Smart Chef — mod NeoForge 1.21.1 per Farmer's Delight

Mod che osserva gli ingredienti messi nelle stazioni di Farmer's Delight
(Cooking Pot, Cutting Board, Skillet/Stove), cerca il "piatto" più simile tra
una lista di archetipi definiti via datapack, genera un nome e un colore
unici per quella combinazione, e **ricorda** la scoperta: la stessa
combinazione di ingredienti darà sempre lo stesso piatto in futuro.

## COSA NON HO POTUTO FARE QUI

Questo ambiente sandbox **non ha accesso** ai server Maven di Minecraft,
NeoForge o Modrinth (rete bloccata verso quei domini), quindi **non ho
potuto compilare né testare in-game questo codice**. L'ho scritto verificando
su GitHub i nomi reali delle classi di Farmer's Delight 1.21.1
(`vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity`,
`CuttingBoardBlockEntity`, ecc. — confermati da issue pubbliche del repository
ufficiale), ma la prima compilazione la devi fare tu nel tuo IDE.

## Come compilare

1. Installa **JDK 21** (es. Eclipse Temurin 21).
2. Apri la cartella del progetto in **IntelliJ IDEA** (consigliato) o
   **VS Code con estensione Java**.
3. Lascia che Gradle scarichi le dipendenze (richiede connessione internet):
   `./gradlew build` da terminale, oppure tramite il pannello Gradle dell'IDE.
4. Per testare in-game: `./gradlew runClient`

Se la build fallisce nel risolvere `maven.modrinth:farmers-delight:...`,
controlla su https://modrinth.com/mod/farmers-delight/versions qual è la
stringa di versione esatta più recente per 1.21.1 e aggiorna `build.gradle`.

## Punti da verificare/aggiustare (segnati anche nei commenti nel codice)

1. **`DiscoveredDishesSavedData`** — l'API di `SavedData` di Minecraft cambia
   leggermente tra versioni minori. È scritta con il pattern classico
   (CompoundTag + `SavedData.Factory`), corretto per 1.21.1, ma se l'IDE
   segnala errori qui è il primo posto da controllare.
2. **`SkilletBlockEntity.getInventory()`** in `AnalysisTableBlockEntity` — ho
   confermato `getInventory()` per `CookingPotBlockEntity` e
   `CuttingBoardBlockEntity` da issue pubbliche su GitHub, ma non ho trovato
   conferma diretta della firma esatta per la Skillet. Se il metodo si chiama
   diversamente, il tuo IDE te lo segnalerà subito in quel singolo blocco
   `else if`.
3. **Texture generata** — non è pixel art creata da zero (irrealizzabile e
   inaffidabile in Java puro), ma un **tint runtime**: una texture base in
   scala di grigi (`dish_base_bowl.png`, generata come placeholder — sentiti
   libero di sostituirla con un disegno vero) viene colorata con un colore
   calcolato in modo deterministico dalla combinazione di ingredienti
   (`DishColorSampler`). Stessa combinazione = sempre stesso colore.
4. **Un solo modello item per tutti i piatti** — per ora tutti i "Piatti
   Scoperti" condividono lo stesso Item Java e lo stesso file texture base
   (bowl), differenziati solo da nome e colore via Data Component. I template
   hanno già un campo `base_texture` pensato per differenziare forma del
   piatto (ciotola/piatto) in futuro: per farlo davvero serve un
   `ItemModel` custom con selezione in base al Data Component, che non ho
   incluso per restare in uno scope gestibile al primo giro.

## Come estendere

- **Nuovi ingredienti**: aggiungi l'item id al file categoria giusto in
  `src/main/resources/data/smartchef/ingredient_category/*.json` (niente
  codice Java).
- **Nuovi piatti**: aggiungi un file in
  `src/main/resources/data/smartchef/dish_template/*.json`.
- **Texture vere**: sostituisci `assets/smartchef/textures/item/dish_base_*.png`
  con disegni fatti a mano (16x16, in scala di grigi se vuoi mantenere il
  tint automatico).

## Come si usa in gioco

1. Piazza ingredienti in una Cooking Pot, Cutting Board o Skillet/Stove di
   Farmer's Delight.
2. Piazza il blocco **Tavolo di Analisi** (`smartchef:analysis_table`) entro
   2 blocchi da quella stazione.
3. Click destro sul Tavolo di Analisi: se la combinazione è riconosciuta,
   ricevi il piatto generato nell'inventario. Se è la prima volta, viene
   generato un nome nuovo; le volte successive con la stessa combinazione
   riceverai lo stesso piatto scoperto in precedenza.
