package org.goldgomtech.extendedblocks;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.command.ItemInfoCommands;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;
import org.goldgomtech.extendedblocks.generator.DataAndResourcePackGenerator;
import org.goldgomtech.extendedblocks.client.ClientRenderLayerHandler;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.goldgomtech.extendedblocks.generator.DataAndResourcePackGenerator.generateConfigHash;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Extendedblocks.MODID)
public class Extendedblocks {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "extendedblocks";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    
    // 资源包生成状态跟踪
    private static volatile boolean resourcePackGenerationStarted = false;
    private static volatile boolean resourcePackGenerated = false;
    
    // Create a Deferred Register to hold Blocks which will all be registered under the "extendedblocks" namespace
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "extendedblocks" namespace
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "extendedblocks" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a creative tab with the id "extendedblocks:extendedblocks" for the extended blocks
    public static final RegistryObject<CreativeModeTab> EXTENDEDBLOCKS_TAB = CREATIVE_MODE_TABS.register("extendedblocks", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .title(Component.literal("Extended Blocks"))
            .icon(() -> {
                // 使用第一个可用的半砖作为图标，如果没有则使用石头
                var slabItems = DynamicBlockRegistry.getAllSlabItems();
                if (!slabItems.isEmpty()) {
                    return slabItems.values().iterator().next().get().getDefaultInstance();
                }
                return Items.STONE_SLAB.getDefaultInstance();
            })
            .displayItems((parameters, output) -> {
                // 添加所有动态注册的扩展方块到创造模式标签页
                DynamicBlockRegistry.getAllSlabItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllStairItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllWallItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllFenceItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllFenceGateItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllPressurePlateItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllIronBarItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllButtonItems().values().forEach(item -> output.accept(item.get()));
                DynamicBlockRegistry.getAllTrapdoorItems().values().forEach(item -> output.accept(item.get()));
            }).build());

    public Extendedblocks() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册动态方块
        DynamicBlockRegistry.registerBlocks();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
    
    /**
     * 标记资源包生成开始
     */
    public static void markResourcePackGenerationStarted() {
        resourcePackGenerationStarted = true;
        resourcePackGenerated = false;
        LOGGER.info("Resource pack generation started");
    }
    
    /**
     * 标记资源包生成完成
     */
    public static void markResourcePackGenerated() {
        resourcePackGenerated = true;
        LOGGER.info("Resource pack generation completed");
    }
    
    /**
     * 检查资源包是否生成完成
     */
    public static boolean isResourcePackGenerated() {
        return resourcePackGenerated;
    }
    
    /**
     * 检查资源包生成是否已开始
     */
    public static boolean isResourcePackGenerationStarted() {
        return resourcePackGenerationStarted;
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");
        LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
        
        // 调试：检查配置中的方块是否在注册表中
        org.goldgomtech.extendedblocks.config.BlockConfigManager.debugBlockAvailability();
        
        // 在模组设置完成后生成运行时资源包和数据包
        event.enqueueWork(() -> {
            LOGGER.info("Starting to generate runtime resource pack and datapack...");
            markResourcePackGenerationStarted();
            DataAndResourcePackGenerator.generateAllPacks();
        });
        
    }

    // Add the extended blocks to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            // 将所有动态注册的扩展方块添加到建筑方块标签页
            DynamicBlockRegistry.getAllSlabItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllStairItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllWallItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllFenceItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllFenceGateItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllPressurePlateItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllIronBarItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllButtonItems().values().forEach(item -> event.accept(item.get()));
            DynamicBlockRegistry.getAllTrapdoorItems().values().forEach(item -> event.accept(item.get()));
        }
    }
    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
    
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        // Register our custom commands
        ItemInfoCommands.register(event.getDispatcher());
        LOGGER.info("Registered ExtendedBlocks commands");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
            
            // 设置扩展方块的渲染层
            event.enqueueWork(() -> {
                // 延迟设置渲染层，确保所有方块都已注册
                new Thread(() -> {
                    try {
                        Thread.sleep(1000); // 等待1秒确保方块注册完成
                        ClientRenderLayerHandler.setupRenderLayers();
                    } catch (Exception e) {
                        LOGGER.error("Failed to setup render layers", e);
                    }
                }).start();
            });
            
            // 客户端设置完成，资源包版本检查和应用将在玩家加入世界后进行
            LOGGER.info("Client setup completed, resource pack version check will be performed after world loading");
        }
        
        /**
         * 自动启用生成的资源包
         */
        private static void enableGeneratedResourcePack() {
            try {
                // 检查是否存在自动启用标记文件
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                if (!Files.exists(enableFlagFile)) {
                    LOGGER.info("No auto-enable flag file found, skipping resource pack activation");
                    return; // 没有标记文件，不需要启用
                }
                
                // 验证资源包文件是否真正存在
                Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                if (!Files.exists(packMetaFile)) {
                    LOGGER.warn("Resource pack pack.mcmeta not found, resource pack may not be complete");
                    return;
                }
                
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.getResourcePackRepository() != null) {
                    // 重新扫描资源包
                    minecraft.getResourcePackRepository().reload();
                    
                    String packId = "file/ExtendedBlocks_Generated";
                    
                    // 检查资源包是否存在
                    if (minecraft.getResourcePackRepository().getPack(packId) != null) {
                        // 获取当前启用的资源包列表
                        java.util.List<String> selectedPacks = new java.util.ArrayList<>(minecraft.options.resourcePacks);
                        
                        // 如果资源包还没有被启用，则添加它
                        if (!selectedPacks.contains(packId)) {
                            selectedPacks.add(packId);
                            minecraft.options.resourcePacks = selectedPacks;
                            minecraft.options.save();
                            
                            LOGGER.info("Auto-enabled Extended Blocks resource pack: {}", packId);
                            
                            // 删除标记文件，避免重复启用
                            Files.deleteIfExists(enableFlagFile);
                            
                            // 重新加载资源包
                            minecraft.reloadResourcePacks();
                        } else {
                            // 如果已经启用，删除标记文件
                            Files.deleteIfExists(enableFlagFile);
                            LOGGER.info("Resource pack already enabled: {}", packId);
                        }
                    } else {
                        LOGGER.warn("Generated resource pack not found: {}, may need to restart the game", packId);
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Error occurred while auto-enabling resource pack", e);
            }
        }
        
        /**
         * 检查资源包是否需要更新并重新加载
         */
        private static void checkAndReloadResourcePackIfNeeded() {
            try {
                Path packDir = Paths.get("resourcepacks/ExtendedBlocks_Generated");
                Path versionFile = packDir.resolve(".version");
                Path packMetaFile = packDir.resolve("pack.mcmeta");
                
                // 如果资源包目录不存在，跳过检查
                if (!Files.exists(packDir) || !Files.exists(packMetaFile)) {
                    LOGGER.info("Generated resource pack not found, skipping version check");
                    return;
                }
                
                // 生成当前配置的版本哈希
                String currentConfigHash = generateConfigHash();
                
                // 读取已保存的版本
                String savedVersion = "";
                if (Files.exists(versionFile)) {
                    savedVersion = Files.readString(versionFile).trim();
                }
                
                LOGGER.info("Current config hash: {}, Saved version: {}", currentConfigHash, savedVersion);
                
                // 如果版本不匹配，需要重新生成和加载资源包
                if (!currentConfigHash.equals(savedVersion)) {
                    LOGGER.info("Resource pack configuration changed, reloading...");
                    
                    // 触发资源包重新生成
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000); // 等待1秒确保游戏完全加载
                            LOGGER.info("Regenerating resource pack due to configuration changes...");
                            markResourcePackGenerationStarted();
                            DataAndResourcePackGenerator.generateAllPacks();
                            
                            // 等待生成完成后重新加载
                            waitForResourcePackGenerationAndReload();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                } else {
                    LOGGER.info("Resource pack is up to date, no reload needed");
                    
                    // 检查资源包是否已启用，如果没有则启用
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.getResourcePackRepository() != null) {
                        minecraft.getResourcePackRepository().reload();
                        String packId = "file/ExtendedBlocks_Generated";
                        
                        if (minecraft.getResourcePackRepository().getPack(packId) != null) {
                            java.util.List<String> selectedPacks = new java.util.ArrayList<>(minecraft.options.resourcePacks);
                            if (!selectedPacks.contains(packId)) {
                                selectedPacks.add(packId);
                                minecraft.options.resourcePacks = selectedPacks;
                                minecraft.options.save();
                                minecraft.reloadResourcePacks();
                                LOGGER.info("Re-enabled existing resource pack: {}", packId);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Error occurred while checking resource pack version", e);
            }
        }
        
        /**
         * 生成配置哈希值用于版本比较
         */
        private static String generateConfigHash() {
            try {
                StringBuilder configData = new StringBuilder();
                
                // 添加所有配置数据
                configData.append("slabs:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getSlabBlocks().toString());
                configData.append("stairs:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getStairBlocks().toString());
                configData.append("walls:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getWallBlocks().toString());
                configData.append("fences:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getFenceBlocks().toString());
                configData.append("fence_gates:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getFenceGateBlocks().toString());
                configData.append("pressure_plates:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getPressurePlateBlocks().toString());
                configData.append("iron_bars:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getIronBarBlocks().toString());
                configData.append("buttons:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getButtonBlocks().toString());
                configData.append("trapdoors:").append(org.goldgomtech.extendedblocks.config.BlockConfigManager.getTrapdoorBlocks().toString());
                
                // 添加配置选项
                configData.append("auto_enable:").append(Config.autoEnableResourcePack);
                configData.append("auto_copy_datapack:").append(Config.autoCopyDatapackToWorlds);
                
                // 计算哈希值
                String data = configData.toString();
                return String.valueOf(data.hashCode());
            } catch (Exception e) {
                LOGGER.error("Error generating config hash", e);
                return "error";
            }
        }
        
        /**
         * 等待资源包生成完成然后重新加载
         */
        private static void waitForResourcePackGenerationAndReload() {
            // 等待资源包生成完成
            for (int i = 0; i < 300; i++) { // 最多等待30秒
                try {
                    Thread.sleep(100);
                    if (isResourcePackGenerated()) {
                        LOGGER.info("Resource pack regeneration completed, reloading...");
                        
                        // 重新加载资源包
                        Minecraft minecraft = Minecraft.getInstance();
                        if (minecraft.getResourcePackRepository() != null) {
                            minecraft.getResourcePackRepository().reload();
                            String packId = "file/ExtendedBlocks_Generated";
                            
                            if (minecraft.getResourcePackRepository().getPack(packId) != null) {
                                java.util.List<String> selectedPacks = new java.util.ArrayList<>(minecraft.options.resourcePacks);
                                if (!selectedPacks.contains(packId)) {
                                    selectedPacks.add(packId);
                                }
                                minecraft.options.resourcePacks = selectedPacks;
                                minecraft.options.save();
                                minecraft.reloadResourcePacks();
                                LOGGER.info("Resource pack reloaded successfully after regeneration");
                            }
                        }
                        return;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            LOGGER.warn("Timeout waiting for resource pack regeneration to complete");
        }
        
        /**
         * 等待资源包生成完成，然后启用
         */
        private static void waitForResourcePackAndEnable() {
            // 如果资源包生成还没开始，等待一段时间
            if (!isResourcePackGenerationStarted()) {
                LOGGER.info("Waiting for resource pack generation to start...");
                // 等待最多5秒让资源包生成开始
                for (int i = 0; i < 50; i++) {
                    try {
                        Thread.sleep(100);
                        if (isResourcePackGenerationStarted()) {
                            break;
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            
            // 等待资源包生成完成
            if (isResourcePackGenerationStarted()) {
                LOGGER.info("Waiting for resource pack generation to complete...");
                // 等待最多30秒让资源包生成完成
                for (int i = 0; i < 300; i++) {
                    try {
                        Thread.sleep(100);
                        if (isResourcePackGenerated()) {
                            LOGGER.info("Resource pack generation completed, attempting to enable...");
                            enableGeneratedResourcePack();
                            return;
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                LOGGER.warn("Timeout waiting for resource pack generation to complete");
            } else {
                LOGGER.warn("Resource pack generation never started");
            }
        }
    }

    // 客户端游戏事件监听器 - 处理游戏加载完成后的资源包应用
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientGameEvents {
        
        private static boolean resourcePackApplied = false;
        
        @SubscribeEvent
        public static void onPlayerJoinWorld(ClientPlayerNetworkEvent.LoggingIn event) {
            // 在玩家加入世界时检查资源包版本并应用资源包（游戏完全加载后）
            if (!resourcePackApplied) {
                LOGGER.info("Player joined world, checking resource pack version and applying...");
                // 延迟一点时间确保游戏完全加载
                new Thread(() -> {
                    try {
                        Thread.sleep(2000); // 等待2秒确保游戏完全加载
                        
                        // 首先检查资源包版本
                        checkAndReloadResourcePackIfNeededOnWorldLoad();
                        
                        // 然后等待并应用资源包
                        waitForResourcePackAndApplyOnGameLoad();
                        resourcePackApplied = true;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        }
        
        /**
         * 在世界加载后检查资源包是否需要更新并重新加载
         */
        private static void checkAndReloadResourcePackIfNeededOnWorldLoad() {
            try {
                Path packDir = Paths.get("resourcepacks/ExtendedBlocks_Generated");
                Path versionFile = packDir.resolve(".version");
                Path packMetaFile = packDir.resolve("pack.mcmeta");
                
                // 如果资源包目录不存在，跳过检查
                if (!Files.exists(packDir) || !Files.exists(packMetaFile)) {
                    LOGGER.info("Generated resource pack not found, will be created during normal generation");
                    return;
                }
                
                // 生成当前配置的版本哈希
                String currentConfigHash = generateConfigHash();
                
                // 读取已保存的版本
                String savedVersion = "";
                if (Files.exists(versionFile)) {
                    savedVersion = Files.readString(versionFile).trim();
                }
                
                LOGGER.info("Current config hash: {}, Saved version: {}", currentConfigHash, savedVersion);
                
                // 如果版本不匹配，需要重新生成和加载资源包
                if (!currentConfigHash.equals(savedVersion)) {
                    LOGGER.info("Resource pack configuration changed, will regenerate with proper translations...");
                    
                    // 触发资源包重新生成（在世界加载后，翻译系统可用）
                    LOGGER.info("Regenerating resource pack with full client context...");
                    markResourcePackGenerationStarted();
                    DataAndResourcePackGenerator.generateAllPacks();
                } else {
                    LOGGER.info("Resource pack is up to date, no regeneration needed");
                }
            } catch (Exception e) {
                LOGGER.error("Error occurred while checking resource pack version on world load", e);
            }
        }
        
        /**
         * 在游戏加载完成后等待资源包生成完成，然后应用
         */
        private static void waitForResourcePackAndApplyOnGameLoad() {
            // 如果资源包生成还没开始，等待一段时间
            if (!isResourcePackGenerationStarted()) {
                LOGGER.info("Waiting for resource pack generation to start...");
                // 等待最多10秒让资源包生成开始
                for (int i = 0; i < 100; i++) {
                    try {
                        Thread.sleep(100);
                        if (isResourcePackGenerationStarted()) {
                            break;
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            
            // 等待资源包生成完成
            if (isResourcePackGenerationStarted()) {
                LOGGER.info("Waiting for resource pack generation to complete...");
                // 等待最多60秒让资源包生成完成
                for (int i = 0; i < 600; i++) {
                    try {
                        Thread.sleep(100);
                        if (isResourcePackGenerated()) {
                            LOGGER.info("Resource pack generation completed, applying and reloading...");
                            applyResourcePackAndReload();
                            return;
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                LOGGER.warn("Timeout waiting for resource pack generation to complete");
            } else {
                LOGGER.warn("Resource pack generation never started");
            }
        }
        
        /**
         * 应用生成的资源包并重新加载资源
         */
        private static void applyResourcePackAndReload() {
            try {
                // 检查是否存在自动启用标记文件
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                if (!Files.exists(enableFlagFile)) {
                    LOGGER.info("No auto-enable flag file found, skipping resource pack activation");
                    return; // 没有标记文件，不需要启用
                }
                
                // 验证资源包文件是否真正存在
                Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                if (!Files.exists(packMetaFile)) {
                    LOGGER.warn("Resource pack pack.mcmeta not found, resource pack may not be complete");
                    return;
                }
                
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.getResourcePackRepository() != null) {
                    // 重新扫描资源包
                    minecraft.getResourcePackRepository().reload();
                    
                    String packId = "file/ExtendedBlocks_Generated";
                    
                    // 检查资源包是否存在
                    if (minecraft.getResourcePackRepository().getPack(packId) != null) {
                        // 获取当前启用的资源包列表
                        java.util.List<String> selectedPacks = new java.util.ArrayList<>(minecraft.options.resourcePacks);
                        
                        // 如果资源包还没有被启用，则添加它
                        if (!selectedPacks.contains(packId)) {
                            selectedPacks.add(packId);
                            minecraft.options.resourcePacks = selectedPacks;
                            minecraft.options.save();
                            
                            LOGGER.info("Auto-enabled Extended Blocks resource pack: {}", packId);
                            
                            // 删除标记文件，避免重复启用
                            Files.deleteIfExists(enableFlagFile);
                            
                            // 重新加载资源包
                            minecraft.reloadResourcePacks();
                            LOGGER.info("Resource pack reloaded successfully");
                        } else {
                            // 如果已经启用，删除标记文件
                            Files.deleteIfExists(enableFlagFile);
                            LOGGER.info("Resource pack already enabled: {}", packId);
                        }
                    } else {
                        LOGGER.warn("Generated resource pack not found: {}, may need to restart the game", packId);
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Error occurred while applying resource pack and reloading", e);
            }
        }
    }
}
