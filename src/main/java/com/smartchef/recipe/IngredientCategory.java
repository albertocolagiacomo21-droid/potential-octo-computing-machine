package com.smartchef.recipe;

/**
 * Categorie larghe in cui vengono classificati gli ingredienti (sia vanilla
 * che di Farmer's Delight) tramite i file datapack in
 * data/smartchef/ingredient_category/*.json
 *
 * Un ingrediente puo' appartenere a piu' categorie (es. il pollo crudo e'
 * sia MEAT che RAW).
 */
public enum IngredientCategory {
    MEAT,
    FISH,
    VEGETABLE,
    FRUIT,
    GRAIN,
    DAIRY,
    EGG,
    SPICE,
    SWEET,
    RAW,
    COOKED,
    LIQUID;

    public static IngredientCategory byName(String name) {
        for (IngredientCategory c : values()) {
            if (c.name().equalsIgnoreCase(name)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Categoria ingrediente sconosciuta: " + name);
    }
}
