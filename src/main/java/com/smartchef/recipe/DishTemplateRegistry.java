package com.smartchef.recipe;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DishTemplateRegistry extends SimpleJsonResourceReloadListener {

    private static final List<DishTemplate> TEMPLATES = new ArrayList<>();

    public DishTemplateRegistry() {
        super(new Gson(), "smartchef/dish_template");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager, ProfilerFiller profiler) {
        TEMPLATES.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            try {
                JsonObject obj = entry.getValue().getAsJsonObject();

                List<IngredientCategory> required = new ArrayList<>();
                obj.getAsJsonArray("required_categories").forEach(e -> required.add(IngredientCategory.byName(e.getAsString())));

                List<IngredientCategory> bonus = new ArrayList<>();
                if (obj.has("bonus_categories")) {
                    obj.getAsJsonArray("bonus_categories").forEach(e -> bonus.add(IngredientCategory.byName(e.getAsString())));
                }

                List<String> dishNames = new ArrayList<>();
                obj.getAsJsonArray("dish_type_names").forEach(e -> dishNames.add(e.getAsString()));

                DishTemplate template = new DishTemplate(
                        entry.getKey(),
                        required,
                        bonus,
                        obj.has("min_ingredients") ? obj.get("min_ingredients").getAsInt() : 1,
                        obj.has("max_ingredients") ? obj.get("max_ingredients").getAsInt() : 6,
                        ResourceLocation.parse(obj.get("base_texture").getAsString()),
                        obj.has("base_nutrition") ? obj.get("base_nutrition").getAsInt() : 4,
                        obj.has("base_saturation") ? obj.get("base_saturation").getAsFloat() : 0.6f,
                        dishNames
                );

                TEMPLATES.add(template);
            } catch (Exception e) {
                com.smartchef.SmartChef.LOGGER.warn("Impossibile leggere il dish template {}: {}", entry.getKey(), e.getMessage());
            }
        }

        com.smartchef.SmartChef.LOGGER.info("Smart Chef: caricati {} template di piatti", TEMPLATES.size());
    }

    public static List<DishTemplate> all() {
        return List.copyOf(TEMPLATES);
    }
}
