package com.smartchef.item;

import com.smartchef.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Un unico Item Java rappresenta TUTTI i piatti scoperti dal giocatore: cio'
 * che li distingue e' il Data Component DishData attaccato ad ogni singolo
 * ItemStack (nome generato, colore, texture base, template di provenienza).
 *
 * E' lo stesso approccio che Minecraft usa per le mappe o i libri scritti:
 * un Item, tanti ItemStack diversi tra loro grazie ai dati.
 */
public class DiscoveredDishItem extends Item {

    public DiscoveredDishItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        DishData data = stack.get(ModDataComponents.DISH_DATA.get());
        if (data != null) {
            return Component.literal(data.generatedName());
        }
        return super.getName(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && !level.isClientSide) {
            // Mantiene il Data Component anche sul contenitore vuoto restituito,
            // nel caso in futuro si voglia dare feedback ("ti e' piaciuto X?").
        }
        return result;
    }
}
