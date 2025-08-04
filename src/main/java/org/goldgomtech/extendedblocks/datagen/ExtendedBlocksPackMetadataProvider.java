package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;

/**
 * 生成资源包的 pack.mcmeta 文件
 */
public class ExtendedBlocksPackMetadataProvider extends PackMetadataGenerator {
    
    public ExtendedBlocksPackMetadataProvider(PackOutput output) {
        super(output);
    }
    

    protected void generate() {
        add(PackMetadataSection.TYPE, new PackMetadataSection(
            Component.literal("Extended Blocks Generated Resources\nAutomatically generated assets for extended blocks mod"),
            15 // pack format for 1.20.1
        ));
    }
}
