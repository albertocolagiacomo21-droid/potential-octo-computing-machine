package com.smartchef.recipe;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * Un "archetipo di piatto": non e' una ricetta esatta, ma una descrizione
 * di che tipo di combinazione di categorie produce che tipo di risultato.
 * Esempio: "stufato" vuole MEAT + VEGETABLE (+ facoltativo LIQUID), da' da
 * mangiare molto, e usa la texture base "stew".
 *
 * requiredCategories: categorie che DEVONO essere presenti almeno una volta.
 * bonusCategories: categorie che aumentano il punteggio ma non sono obbligatorie.
 * minIngredients / maxIngredients: filtro sul numero di ingredienti usati.
 * baseTextureId: quale texture base (in scala di grigi) usare per il risultato.
 * nutrition / saturation: valori base del cibo generato (poi scalati in base
 * al numero di ingredienti).
 * nameWords: parole candidate per il generatore di nomi (vedi NameGenerator).
 */
public record DishTemplate(
        ResourceLocation id,
        List<IngredientCategory> requiredCategories,
        List<IngredientCategory> bonusCategories,
        int minIngredients,
        int maxIngredients,
        ResourceLocation baseTextureId,
        int baseNutrition,
        float baseSaturation,
        List<String> dishTypeNames
) {

    /**
     * Punteggio di quanto bene questo template si adatta a un insieme di
     * categorie osservate (con conteggio). Ritorna -1 se un requisito
     * obbligatorio manca del tutto, altrimenti un punteggio >= 0 dove
     * piu' alto = corrispondenza migliore.
     */
    public double score(Map<IngredientCategory, Integer> observedCounts, int totalIngredients) {
        if (totalIngredients < minIngredients || totalIngredients > maxIngredients) {
            return -1;
        }

        for (IngredientCategory required : requiredCategories) {
            if (observedCounts.getOrDefault(required, 0) == 0) {
                return -1;
            }
        }

        double score = requiredCategories.size() * 10.0;

        for (IngredientCategory bonus : bonusCategories) {
            int count = observedCounts.getOrDefault(bonus, 0);
            score += Math.min(count, 3) * 2.0;
        }

        // Penalizza leggermente le categorie osservate che il template non
        // menziona affatto: un piatto che "ignora" meta' degli ingredienti
        // messi dal giocatore e' una corrispondenza peggiore.
        for (Map.Entry<IngredientCategory, Integer> entry : observedCounts.entrySet()) {
            boolean mentioned = requiredCategories.contains(entry.getKey()) || bonusCategories.contains(entry.getKey());
            if (!mentioned) {
                score -= entry.getValue() * 1.5;
            }
        }

        return score;
    }
}
