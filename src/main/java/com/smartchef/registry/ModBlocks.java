package com.smartchef.registry;

import com.smartchef.SmartChef;
import com.smartchef.block.AnalysisTableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SmartChef.MODID);

    public static final DeferredBlock<AnalysisTableBlock> ANALYSIS_TABLE = BLOCKS.register(
            "analysis_table",
            () -> new AnalysisTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5f)
                    .sound(SoundType.WOOD)
                    .noOcclusion())
    );
}
