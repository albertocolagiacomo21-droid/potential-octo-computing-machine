package com.smartchef;

import com.smartchef.recipe.DishTemplateRegistry;
import com.smartchef.recipe.IngredientCategoryRegistry;
import com.smartchef.registry.ModBlockEntities;
import com.smartchef.registry.ModBlocks;
import com.smartchef.registry.ModDataComponents;
import com.smartchef.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SmartChef.MODID)
public class SmartChef {

    public static final String MODID = "smartchef";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public SmartChef(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);

        // Registra i due reload listener sul bus degli eventi di gioco
        // (NeoForge.EVENT_BUS), cosi' si ricaricano con /reload o quando
        // un datapack cambia, non solo all'avvio.
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);

        LOGGER.info("Smart Chef caricata: pronta ad agganciarsi alle stazioni di Farmer's Delight");
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new IngredientCategoryRegistry());
        event.addListener(new DishTemplateRegistry());
    }
}
