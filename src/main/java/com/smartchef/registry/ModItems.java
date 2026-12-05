package com.smartchef.registry;

import net.minecraft.world.item.BlockItem;
import com.smartchef.SmartChef;
import com.smartchef.item.DiscoveredDishItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SmartChef.MODID);

    public static final DeferredItem<BlockItem> ANALYSIS_TABLE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.ANALYSIS_TABLE);

    public static final DeferredItem<DiscoveredDishItem> DISCOVERED_DISH = ITEMS.register(
            "discovered_dish",
            () -> new DiscoveredDishItem(new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.6f)
                            .build()))
    );
}
