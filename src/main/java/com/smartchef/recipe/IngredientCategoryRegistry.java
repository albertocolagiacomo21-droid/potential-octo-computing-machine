package com.smartchef.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Carica data/smartchef/ingredient_category/<nome>.json, ognuno con la forma:
 * {
 *   "category": "MEAT",
 *   "items": ["minecraft:beef", "farmersdelight:raw_chicken_cuts", ...]
 * }
 *
 * Un item puo' comparire in piu' file (quindi avere piu' categorie).
 * Questo e' un reload listener: si aggiorna automaticamente con /reload
 * o quando un datapack viene (ri)caricato, cosi' chiunque puo' aggiungere
 * compatibilita' con altre mod di cibo senza toccare il codice Java.
 */
public class IngredientCategoryRegistry extends SimpleJsonResourceReloadListener {

    private static final Map<Item, Set<IngredientCategory>> ITEM_CATEGORIES = new HashMap<>();

    public IngredientCategoryRegistry() {
        super(new com.google.gson.Gson(), "smartchef/ingredient_category");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager, ProfilerFiller profiler) {
        ITEM_CATEGORIES.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            try {
                JsonObject obj = entry.getValue().getAsJsonObject();
                IngredientCategory category = IngredientCategory.byName(obj.get("category").getAsString());

                obj.getAsJsonArray("items").forEach(el -> {
                    ResourceLocation itemId = ResourceLocation.parse(el.getAsString());
                    Item item = BuiltInRegistries.ITEM.get(itemId);
                    if (item != null && item != net.minecraft.world.item.Items.AIR) {
                        ITEM_CATEGORIES.computeIfAbsent(item, i -> EnumSet.noneOf(IngredientCategory.class)).add(category);
                    }
                });
            } catch (Exception e) {
                // Un singolo file malformato non deve rompere il caricamento degli altri.
                com.smartchef.SmartChef.LOGGER.warn("Impossibile leggere il file categoria ingredienti {}: {}", entry.getKey(), e.getMessage());
            }
        }

        com.smartchef.SmartChef.LOGGER.info("Smart Chef: caricate categorie per {} ingredienti", ITEM_CATEGORIES.size());
    }

    public static Set<IngredientCategory> categoriesOf(Item item) {
        return ITEM_CATEGORIES.getOrDefault(item, Set.of());
    }
}
