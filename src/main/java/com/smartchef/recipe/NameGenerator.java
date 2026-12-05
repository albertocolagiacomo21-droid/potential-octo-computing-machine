package com.smartchef.recipe;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Random;

/**
 * Genera un nome in italiano per il piatto scoperto, nella forma
 * "[Aggettivo] [TipoPiatto] di [IngredientePrincipale]"
 * es. "Rustico Stufato di Manzo", "Delicata Zuppa di Carota".
 *
 * Il nome e' deterministico rispetto al seme passato (tipicamente derivato
 * dalla combinazione esatta di ingredienti), cosi' la stessa combinazione
 * da' sempre lo stesso nome anche su partite diverse, e due giocatori che
 * scoprono lo stesso piatto per caso lo chiamano allo stesso modo.
 */
public class NameGenerator {

    private static final List<String> ADJECTIVES = List.of(
            "Rustico", "Delicato", "Robusto", "Casereccio", "Contadino",
            "Saporito", "Semplice", "Abbondante", "Fumante", "Dorato"
    );

    public static String generate(DishTemplate template, ItemStack dominantIngredient, long seed) {
        Random random = new Random(seed);

        String adjective = ADJECTIVES.get(random.nextInt(ADJECTIVES.size()));
        String dishType = template.dishTypeNames().isEmpty()
                ? "Piatto"
                : template.dishTypeNames().get(random.nextInt(template.dishTypeNames().size()));

        String ingredientName = dominantIngredient.getHoverName().getString();

        return adjective + " " + dishType + " di " + ingredientName;
    }

    /**
     * Seme stabile calcolato dalla combinazione esatta di ingredienti
     * (ordinata, cosi' l'ordine in cui li metti nella stazione non cambia
     * il risultato). Usato sia per il nome che per il colore della texture.
     */
    public static long seedFromIngredients(List<ItemStack> ingredients) {
        List<String> sorted = ingredients.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString() + "x" + s.getCount())
                .sorted()
                .toList();
        return String.join("|", sorted).hashCode();
    }
}
