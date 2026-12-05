package com.smartchef.client;

import com.smartchef.SmartChef;
import com.smartchef.item.DishData;
import com.smartchef.registry.ModDataComponents;
import com.smartchef.registry.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * Qui avviene la parte "texture generata" visibile al giocatore: il modello
 * dell'item (vedi models/item/discovered_dish.json) ha una sola texture
 * grigia con tintindex 0. Questo ItemColor legge il colore calcolato in
 * DishColorSampler (salvato nel Data Component DishData) e lo applica alla
 * texture ogni volta che l'item viene disegnato: stesso file PNG, colori
 * diversi per ogni piatto scoperto.
 */
@EventBusSubscriber(modid = SmartChef.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) {
                return 0xFFFFFF;
            }
            DishData data = stack.get(ModDataComponents.DISH_DATA.get());
            return data != null ? data.tintColor() : 0xFFFFFF;
        }, ModItems.DISCOVERED_DISH.get());
    }
}
