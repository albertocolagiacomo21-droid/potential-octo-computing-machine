package com.smartchef.data;

import com.smartchef.item.DishData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Questo e' il "ricettario" richiesto dalla mod: non e' una ricetta vanilla
 * craftabile (il RecipeManager di Minecraft e' pensato per essere immutabile
 * a runtime, modificarlo in modo affidabile e' molto piu' rischioso), ma
 * ricorda, per ogni combinazione ESATTA di ingredienti gia' scoperta
 * (identificata da un seed numerico calcolato in
 * NameGenerator.seedFromIngredients), quale DishData e' stato generato la
 * prima volta.
 *
 * Effetto pratico per il giocatore: la PRIMA volta che mette una certa
 * combinazione nella stazione, la stazione di analisi "inventa" un piatto
 * nuovo (nome + colore, vedi RecipeMatcher e NameGenerator). Tutte le volte
 * successive, la STESSA combinazione da' istantaneamente lo stesso piatto
 * con lo stesso nome: questa e' la "ricetta salvata" richiesta, per poterla
 * rifare in futuro senza che il risultato cambi a caso.
 *
 * NOTA SULLA COMPATIBILITA': l'API di SavedData e' cambiata leggermente tra
 * le versioni 1.20.x/1.21.x di Minecraft. Questa classe usa il pattern
 * "classico" basato su CompoundTag (save/load), che e' quello corretto per
 * 1.21.1. Se aggiorni la mod a una versione di Minecraft piu' recente e il
 * compilatore si lamenta di questa classe, cerca "SavedData" nelle note di
 * aggiornamento di NeoForge per quella versione.
 */
public class DiscoveredDishesSavedData extends SavedData {

    private static final String DATA_NAME = "smartchef_discovered_dishes";

    private final Map<Long, DishData> discovered = new HashMap<>();

    public static DiscoveredDishesSavedData get(ServerLevel level) {
        // In un mondo con piu' dimensioni vogliamo che il ricettario sia
        // condiviso tra tutte, quindi lo recuperiamo sempre dall'overworld.
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        DiscoveredDishesSavedData::new,
                        DiscoveredDishesSavedData::load,
                        null
                ),
                DATA_NAME
        );
    }

    public Optional<DishData> find(long seed) {
        return Optional.ofNullable(discovered.get(seed));
    }

    public void remember(long seed, DishData data) {
        discovered.put(seed, data);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        for (Map.Entry<Long, DishData> entry : discovered.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putLong("seed", entry.getKey());
            entryTag.putString("name", entry.getValue().generatedName());
            entryTag.putInt("color", entry.getValue().tintColor());
            entryTag.putString("base_texture", entry.getValue().baseTextureId().toString());
            entryTag.putString("template", entry.getValue().sourceTemplateId().toString());
            entries.add(entryTag);
        }
        tag.put("entries", entries);
        return tag;
    }

    private static DiscoveredDishesSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        DiscoveredDishesSavedData data = new DiscoveredDishesSavedData();
        ListTag entries = tag.getList("entries", 10); // 10 = CompoundTag type id
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entryTag = entries.getCompound(i);
            long seed = entryTag.getLong("seed");
            DishData dish = new DishData(
                    entryTag.getString("name"),
                    entryTag.getInt("color"),
                    ResourceLocation.parse(entryTag.getString("base_texture")),
                    ResourceLocation.parse(entryTag.getString("template"))
            );
            data.discovered.put(seed, dish);
        }
        return data;
    }
}
