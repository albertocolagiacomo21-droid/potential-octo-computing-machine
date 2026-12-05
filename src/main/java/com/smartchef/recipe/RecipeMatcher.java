package com.smartchef.recipe;

import net.minecraft.world.item.ItemStack;

import java.util.*;

public class RecipeMatcher {

    /** Risultato del matching: quale template ha vinto e con che margine. */
    public record MatchResult(DishTemplate template, double score, Map<IngredientCategory, Integer> categoryCounts) {
    }

    /**
     * Analizza la lista di ItemStack osservati in una stazione e trova il
     * DishTemplate che corrisponde meglio. Ritorna Optional.empty() se
     * nessun template arriva a un punteggio minimo accettabile (es. ciotola
     * vuota, o solo ingredienti senza categoria nota).
     */
    public static Optional<MatchResult> findBestMatch(List<ItemStack> ingredients) {
        List<ItemStack> nonEmpty = ingredients.stream().filter(s -> !s.isEmpty()).toList();
        if (nonEmpty.isEmpty()) {
            return Optional.empty();
        }

        Map<IngredientCategory, Integer> counts = new EnumMap<>(IngredientCategory.class);
        int total = 0;
        for (ItemStack stack : nonEmpty) {
            Set<IngredientCategory> categories = IngredientCategoryRegistry.categoriesOf(stack.getItem());
            for (IngredientCategory category : categories) {
                counts.merge(category, stack.getCount(), Integer::sum);
            }
            total += stack.getCount();
        }

        DishTemplate best = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (DishTemplate template : DishTemplateRegistry.all()) {
            double score = template.score(counts, total);
            if (score > bestScore) {
                bestScore = score;
                best = template;
            }
        }

        // Soglia minima: sotto questo punteggio il risultato sarebbe troppo
        // arbitrario, meglio dire "non riconosco questa combinazione".
        if (best == null || bestScore < 5.0) {
            return Optional.empty();
        }

        return Optional.of(new MatchResult(best, bestScore, counts));
    }
}
