package com.smartchef.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Calcola un colore "tinta" per il piatto scoperto in modo deterministico e
 * SICURO ANCHE SU SERVER DEDICATO (niente classi client come NativeImage o
 * TextureAtlasSprite, che su un server dedicato non esistono proprio).
 *
 * L'idea: invece di leggere i pixel veri della texture (che richiederebbe
 * codice solo-client e complicherebbe tutto), deriviamo un colore stabile
 * dall'hash degli id degli ingredienti usati, in uno spazio HSV scelto per
 * dare sempre risultati "appetitosi" (saturazione e luminosita' fissate in
 * una fascia gradevole, solo la tonalita' cambia in base agli ingredienti).
 *
 * Stessa combinazione di ingredienti = sempre lo stesso colore.
 * Combinazioni diverse = colori diversi. Questo e' cio' che conta per dare
 * l'impressione di una "texture generata" diversa per ogni piatto.
 */
public class DishColorSampler {

    public static int colorFromIngredients(List<ItemStack> ingredients) {
        List<String> ids = ingredients.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString())
                .sorted()
                .toList();

        if (ids.isEmpty()) {
            return 0xFFFFFF;
        }

        int hash = String.join("|", ids).hashCode();

        // Tonalita' derivata dall'hash (0-360), saturazione e luminosita'
        // fissate in una fascia che su quasi tutte le texture base da'
        // risultati che sembrano "cibo" e non colori acidi o troppo scuri.
        float hue = Math.floorMod(hash, 360) / 360f;
        float saturation = 0.55f;
        float brightness = 0.92f;

        return java.awt.Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
    }
}
