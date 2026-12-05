package com.smartchef.registry;

import com.smartchef.SmartChef;
import com.smartchef.block.entity.AnalysisTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, SmartChef.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnalysisTableBlockEntity>> ANALYSIS_TABLE = BLOCK_ENTITIES.register(
            "analysis_table",
            () -> BlockEntityType.Builder.of(
                    AnalysisTableBlockEntity::new,
                    ModBlocks.ANALYSIS_TABLE.get()
            ).build(null)
    );
}
