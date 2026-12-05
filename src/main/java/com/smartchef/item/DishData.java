package com.smartchef.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Dati "scoperti" salvati direttamente sull'ItemStack del piatto generato,
 * tramite il Data Component system di Minecraft 1.20.5+ (niente piu' NBT
 * grezzo). Questo e' cio' che rende ogni piatto scoperto visivamente e
 * testualmente diverso pur essendo tutti istanze dello stesso Item Java.
 */
public record DishData(
        String generatedName,
        int tintColor,
        ResourceLocation baseTextureId,
        ResourceLocation sourceTemplateId
) {
    public static final Codec<DishData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(DishData::generatedName),
            Codec.INT.fieldOf("color").forGetter(DishData::tintColor),
            ResourceLocation.CODEC.fieldOf("base_texture").forGetter(DishData::baseTextureId),
            ResourceLocation.CODEC.fieldOf("template").forGetter(DishData::sourceTemplateId)
    ).apply(instance, DishData::new));

    public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, DishData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DishData::generatedName,
            ByteBufCodecs.INT, DishData::tintColor,
            ResourceLocation.STREAM_CODEC, DishData::baseTextureId,
            ResourceLocation.STREAM_CODEC, DishData::sourceTemplateId,
            DishData::new
    );
}
