package com.smartchef.registry;

import com.smartchef.SmartChef;
import com.smartchef.item.DishData;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, SmartChef.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DishData>> DISH_DATA =
            DATA_COMPONENTS.register("dish_data", () -> DataComponentType.<DishData>builder()
                    .persistent(DishData.CODEC)
                    .networkSynchronized(DishData.STREAM_CODEC)
                    .build());
}
