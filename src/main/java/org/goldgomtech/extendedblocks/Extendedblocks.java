package org.goldgomtech.extendedblocks;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraftforge.event.level.LevelEvent;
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
        LOGGER.info("Resource pack generation started and status reset");
    }
    
    /**
     * 标记资源包生成完成
     */
    public static void markResourcePackGenerated() {
        resourcePackGenerated = true;
        LOGGER.info("Resource pack generation completed and marked as finished");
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
    
    /**
     * 启用并重新加载生成的资源包
     */
    public static void enableAndReloadResourcePack() {
        try {
            // 验证资源包文件是否存在
            Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
            if (!Files.exists(packMetaFile)) {
                LOGGER.warn("Resource pack pack.mcmeta not found, resource pack may not be complete");
                return;
            }
            
            LOGGER.info("Checking if resource pack needs to be enabled and reloaded...");
            
            // 获取Minecraft实例
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null) {
                LOGGER.warn("Minecraft instance not available, cannot enable resource pack automatically");
                // 如果Minecraft实例不可用，创建标记文件供客户端事件处理
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                Files.createDirectories(enableFlagFile.getParent());
                Files.writeString(enableFlagFile, "auto-enable\n");
                LOGGER.info("Created auto-enable flag file for later processing");
                return;
            }
            
            // 检查资源包仓库是否可用
            if (minecraft.getResourcePackRepository() == null) {
                LOGGER.warn("Resource pack repository not available, creating flag file for later processing");
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                Files.createDirectories(enableFlagFile.getParent());
                Files.writeString(enableFlagFile, "auto-enable\n");
                return;
            }
            
            // 检查资源包版本是否发生变化
            Path packDir = Paths.get("resourcepacks/ExtendedBlocks_Generated");
            Path versionFile = packDir.resolve(".version");
            String currentConfigHash = generateConfigHash();
            
            boolean needsReload = false;
            String savedVersion = "";
            
            if (Files.exists(versionFile)) {
                savedVersion = Files.readString(versionFile).trim();
            }
            
            // 如果版本不匹配，说明资源包有改动，需要重新加载
            if (!currentConfigHash.equals(savedVersion)) {
                LOGGER.info("Resource pack has changes (current: {}, saved: {}), reload needed", currentConfigHash, savedVersion);
                needsReload = true;
            } else {
                LOGGER.info("Resource pack version unchanged, checking if it's already enabled...");
            }
            
            // 重新扫描资源包目录
            minecraft.getResourcePackRepository().reload();
            
            String packId = "file/ExtendedBlocks_Generated";
            
            // 检查资源包是否被识别
            if (minecraft.getResourcePackRepository().getPack(packId) == null) {
                LOGGER.warn("Generated resource pack not found in repository: {}", packId);
                // 创建标记文件供后续处理
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                Files.createDirectories(enableFlagFile.getParent());
                Files.writeString(enableFlagFile, "auto-enable\n");
                return;
            }
            
            // 获取当前启用的资源包列表
            java.util.List<String> selectedPacks = new java.util.ArrayList<>(minecraft.options.resourcePacks);
            
            // 检查资源包是否已启用
            boolean isEnabled = selectedPacks.contains(packId);
            
            // 如果资源包还没有被启用，则添加它
            if (!isEnabled) {
                selectedPacks.add(packId);
                minecraft.options.resourcePacks = selectedPacks;
                minecraft.options.save();
                needsReload = true; // 新启用资源包时需要重新加载
                LOGGER.info("Successfully enabled Extended Blocks resource pack: {}", packId);
            } else {
                LOGGER.info("Resource pack already enabled: {}", packId);
            }
            
            // 只有在需要时才重新加载资源包
            if (needsReload) {
                LOGGER.info("Reloading resource pack due to changes or new enablement...");
                // 使用延迟确保资源包配置已经保存并被识别
                new Thread(() -> {
                    try {
                        Thread.sleep(1000); // 增加等待时间确保配置完全保存
                        
                        // 再次验证资源包是否在仓库中被识别
                        Minecraft mc = Minecraft.getInstance();
                        if (mc != null && mc.getResourcePackRepository() != null) {
                            // 强制重新扫描资源包仓库
                            mc.getResourcePackRepository().reload();
                            Thread.sleep(500); // 等待扫描完成
                            
                            // 记录可用的资源包
                            LOGGER.info("Available resource packs in repository: {}", 
                                mc.getResourcePackRepository().getAvailablePacks().stream()
                                    .map(pack -> pack.getId()).toList());
                            
                            if (mc.getResourcePackRepository().getPack(packId) != null) {
                                // 验证资源包确实在启用列表中
                                java.util.List<String> currentPacks = new java.util.ArrayList<>(mc.options.resourcePacks);
                                if (currentPacks.contains(packId)) {
                                    LOGGER.info("Resource pack verified in enabled list, proceeding with reload...");
                                    LOGGER.info("Current enabled packs: {}", currentPacks);
                                    
                                    // 直接重新构建资源包并应用，而不是使用 reloadResourcePacks()
                                    try {
                                        // 获取所有可用的资源包
                                        var availablePacks = mc.getResourcePackRepository().getAvailablePacks();
                                        var packSelection = new java.util.ArrayList<net.minecraft.server.packs.repository.Pack>();
                                        
                                        // 添加启用的资源包到选中列表
                                        for (String enabledPackId : currentPacks) {
                                            var pack = mc.getResourcePackRepository().getPack(enabledPackId);
                                            if (pack != null) {
                                                packSelection.add(pack);
                                                LOGGER.info("Added pack to selection: {}", enabledPackId);
                                            } else {
                                                LOGGER.warn("Enabled pack not found in repository: {}", enabledPackId);
                                            }
                                        }
                                        
                                        // 直接设置选中的资源包
                                        mc.getResourcePackRepository().setSelected(packSelection.stream().map(pack -> pack.getId()).toList());
                                        
                                        // 选中完成后立即重新加载资源包
                                        mc.reloadResourcePacks();
                                        
                                        LOGGER.info("Resource pack directly loaded and applied successfully");
                                    } catch (Exception directLoadError) {
                                        LOGGER.warn("Direct resource pack loading failed, falling back to reloadResourcePacks()", directLoadError);
                                        mc.reloadResourcePacks();
                                    }
                                } else {
                                    LOGGER.warn("Resource pack not found in enabled list after configuration save");
                                }
                            } else {
                                LOGGER.warn("Resource pack not found in repository after reload");
                            }
                        }
                    } catch (Exception e) {
                        LOGGER.error("Error during delayed resource pack reload", e);
                    }
                }).start();
            } else {
                LOGGER.info("No reload needed - resource pack is up to date and enabled");
            }
            
        } catch (Exception e) {
            LOGGER.error("Error occurred while enabling and reloading resource pack", e);
            // 发生错误时，创建标记文件供后续处理
            try {
                Path enableFlagFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/.auto_enable");
                Files.createDirectories(enableFlagFile.getParent());
                Files.writeString(enableFlagFile, "auto-enable\n");
                LOGGER.info("Created fallback auto-enable flag file due to error");
            } catch (Exception flagError) {
                LOGGER.error("Failed to create fallback flag file", flagError);
            }
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Some common setup code
        //LOGGER.info("HELLO FROM COMMON SETUP");
        LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
        
        // 调试：检查配置中的方块是否在注册表中
        org.goldgomtech.extendedblocks.config.BlockConfigManager.debugBlockAvailability();
        
        // 在模组设置完成后生成运行时资源包和数据包
        event.enqueueWork(() -> {
            // 检查是否启用了自动生成功能
            if (!Config.autoGenerateResourcePack) {
                LOGGER.info("Automatic resource pack generation is disabled in config, skipping generation");
                return;
            }
            
            LOGGER.info("Starting to generate runtime resource pack and datapack...");
            markResourcePackGenerationStarted();
            DataAndResourcePackGenerator.generateAllPacks();
            
            // 启动后台线程等待资源包生成完成并启用
            new Thread(() -> {
                try {
                    LOGGER.info("Waiting for resource pack generation to complete...");
                    // 等待资源包生成完成
                    for (int i = 0; i < 300; i++) { // 最多等待30秒
                        Thread.sleep(100);
                        if (isResourcePackGenerated()) {
                            LOGGER.info("Resource pack generation completed, waiting additional time for file I/O...");
                            // 额外等待确保所有文件都已写入磁盘
                            Thread.sleep(1000);
                            
                            // 验证关键文件是否真正存在
                            Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                            if (Files.exists(packMetaFile)) {
                                LOGGER.info("Resource pack files verified, enabling and reloading...");
                                enableAndReloadResourcePack();
                            } else {
                                LOGGER.warn("Resource pack generation marked complete but files not found, retrying...");
                                continue; // 继续等待
                            }
                            break;
                        }
                    }
                    if (!isResourcePackGenerated()) {
                        LOGGER.warn("Timeout waiting for resource pack generation to complete");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    LOGGER.error("Resource pack enabling thread was interrupted", e);
                } catch (Exception e) {
                    LOGGER.error("Error occurred while waiting for resource pack generation", e);
                }
            }).start();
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

    @SubscribeEvent
    public void onLevelLoad(LevelEvent.Load event) {
        // 当世界加载时，检查是否需要复制数据包
        // 同时支持客户端和服务端
        var level = event.getLevel();
        
        if (level.isClientSide()) {
            // 客户端逻辑：处理单人游戏世界
            if (level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel) {
                // 延迟处理，确保世界完全加载
                new Thread(() -> {
                    try {
                        Thread.sleep(2000); // 等待世界完全加载
                        checkAndCopyDatapackToCurrentWorld();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, "ExtendedBlocks-DatapackCopy-Client").start();
            }
        } else {
            // 服务端逻辑：处理专用服务器世界
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                // 延迟处理，确保世界完全加载
                new Thread(() -> {
                    try {
                        Thread.sleep(2000); // 等待世界完全加载
                        checkAndCopyDatapackToServerWorld(serverLevel);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, "ExtendedBlocks-DatapackCopy-Server").start();
            }
        }
    }
    
    /**
     * 检查并将数据包复制到当前世界（如果需要的话）
     */
    private void checkAndCopyDatapackToCurrentWorld() {
        try {
            // 获取当前单人游戏的世界目录
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.getSingleplayerServer() == null) {
                return; // 不是单人游戏
            }
            
            var server = minecraft.getSingleplayerServer();
            if (server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT) != null) {
                Path worldPath = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
                String worldName = worldPath.getFileName().toString();
                
                // 检查这个世界的datapacks目录中是否已经有我们的数据包
                Path datapacksDir = worldPath.resolve("datapacks");
                Path targetDatapack = datapacksDir.resolve("ExtendedBlocks_Generated");
                
                if (!Files.exists(targetDatapack)) {
                    LOGGER.info("ExtendedBlocks datapack not found in world {}, copying...", worldName);
                    DataAndResourcePackGenerator.copyDataPackToWorld(worldName);
                } else {
                    // 检查版本是否匹配
                    Path versionFile = targetDatapack.resolve(".version");
                    String currentConfigHash = generateConfigHash();
                    
                    if (Files.exists(versionFile)) {
                        String savedVersion = Files.readString(versionFile).trim();
                        if (!currentConfigHash.equals(savedVersion)) {
                            LOGGER.info("ExtendedBlocks datapack version mismatch in world {}, updating...", worldName);
                            DataAndResourcePackGenerator.copyDataPackToWorld(worldName);
                        } else {
                            LOGGER.debug("ExtendedBlocks datapack is up to date in world {}", worldName);
                        }
                    } else {
                        // 没有版本文件，重新复制
                        LOGGER.info("ExtendedBlocks datapack has no version info in world {}, updating...", worldName);
                        DataAndResourcePackGenerator.copyDataPackToWorld(worldName);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error checking/copying datapack to current world", e);
        }
    }
    
    /**
     * 检查并将数据包复制到服务端世界（如果需要的话）
     */
    private void checkAndCopyDatapackToServerWorld(net.minecraft.server.level.ServerLevel serverLevel) {
        try {
            // 获取服务端的世界目录
            var server = serverLevel.getServer();
            if (server == null) {
                LOGGER.warn("Cannot get server instance for world: {}", serverLevel.dimension().location());
                return;
            }
            
            // 获取主世界的根目录（所有维度共享数据包）
            Path worldPath = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
            String worldName = worldPath.getFileName().toString();
            
            LOGGER.info("Checking datapack for server world: {}", worldName);
            
            // 检查这个世界的datapacks目录中是否已经有我们的数据包
            Path datapacksDir = worldPath.resolve("datapacks");
            Path targetDatapack = datapacksDir.resolve("ExtendedBlocks_Generated");
            
            if (!Files.exists(targetDatapack)) {
                LOGGER.info("ExtendedBlocks datapack not found in server world {}, copying...", worldName);
                DataAndResourcePackGenerator.copyDataPackToWorldPath(worldPath, worldName);
            } else {
                // 检查版本是否匹配
                Path versionFile = targetDatapack.resolve(".version");
                String currentConfigHash = generateConfigHash();
                
                if (Files.exists(versionFile)) {
                    String savedVersion = Files.readString(versionFile).trim();
                    if (!currentConfigHash.equals(savedVersion)) {
                        LOGGER.info("ExtendedBlocks datapack version mismatch in server world {}, updating...", worldName);
                        DataAndResourcePackGenerator.copyDataPackToWorldPath(worldPath, worldName);
                    } else {
                        LOGGER.debug("ExtendedBlocks datapack is up to date in server world {}", worldName);
                    }
                } else {
                    // 没有版本文件，重新复制
                    LOGGER.info("ExtendedBlocks datapack has no version info in server world {}, updating...", worldName);
                    DataAndResourcePackGenerator.copyDataPackToWorldPath(worldPath, worldName);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error checking/copying datapack to server world", e);
        }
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
                            
                            // 延迟重新加载资源包以确保配置生效
                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000); // 增加等待时间确保配置完全保存
                                    
                                    // 再次验证资源包配置
                                    Minecraft mc = Minecraft.getInstance();
                                    if (mc != null && mc.getResourcePackRepository() != null) {
                                        mc.getResourcePackRepository().reload();
                                        Thread.sleep(500);
                                        
                                        if (mc.getResourcePackRepository().getPack(packId) != null) {
                                            java.util.List<String> currentPacks = new java.util.ArrayList<>(mc.options.resourcePacks);
                                            if (currentPacks.contains(packId)) {
                                                LOGGER.info("Auto-enabled resource pack verified, reloading...");
                                                
                                                // 尝试直接加载资源包
                                                try {
                                                    var availablePacks = mc.getResourcePackRepository().getAvailablePacks();
                                                    var packSelection = new java.util.ArrayList<net.minecraft.server.packs.repository.Pack>();
                                                    
                                                    for (String enabledPackId : currentPacks) {
                                                        var pack = mc.getResourcePackRepository().getPack(enabledPackId);
                                                        if (pack != null) {
                                                            packSelection.add(pack);
                                                        }
                                                    }
                                                    
                                                    mc.getResourcePackRepository().setSelected(packSelection.stream().map(pack -> pack.getId()).toList());
                                                    
                                                    // 选中完成后立即重新加载资源包
                                                    mc.reloadResourcePacks();
                                                    
                                                    LOGGER.info("Resource pack directly applied after auto-enable");
                                                } catch (Exception e) {
                                                    LOGGER.warn("Direct loading failed, using reloadResourcePacks()", e);
                                                    mc.reloadResourcePacks();
                                                }
                                                LOGGER.info("Resource pack reloaded successfully after auto-enable");
                                            } else {
                                                LOGGER.warn("Auto-enabled resource pack not in enabled list");
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    LOGGER.error("Error during delayed resource pack reload in auto-enable", e);
                                }
                            }).start();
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
                    
                    // 检查是否启用了自动生成功能
                    if (!Config.autoGenerateResourcePack) {
                        LOGGER.info("Automatic resource pack generation is disabled in config, skipping regeneration");
                        return;
                    }
                    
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
                                // 延迟重新加载以确保配置生效
                                new Thread(() -> {
                                    try {
                                        Thread.sleep(1000);
                                        Minecraft mc = Minecraft.getInstance();
                                        if (mc != null && mc.getResourcePackRepository() != null) {
                                            mc.getResourcePackRepository().reload();
                                            Thread.sleep(500);
                                            
                                            if (mc.getResourcePackRepository().getPack(packId) != null) {
                                                java.util.List<String> currentPacks = new java.util.ArrayList<>(mc.options.resourcePacks);
                                                if (currentPacks.contains(packId)) {
                                                    mc.reloadResourcePacks();
                                                    LOGGER.info("Re-enabled existing resource pack with delayed reload: {}", packId);
                                                }
                                            }
                                        }
                                    } catch (Exception e) {
                                        LOGGER.error("Error during delayed reload for existing pack", e);
                                    }
                                }).start();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Error occurred while checking resource pack version", e);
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
                        LOGGER.info("Resource pack regeneration completed, waiting for file I/O...");
                        
                        // 额外等待确保所有文件都已写入磁盘
                        Thread.sleep(1000);
                        
                        // 验证关键文件是否真正存在
                        Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                        if (!Files.exists(packMetaFile)) {
                            LOGGER.warn("Resource pack files not yet written, continuing to wait...");
                            continue; // 继续等待
                        }
                        
                        LOGGER.info("Resource pack files verified, reloading...");
                        
                        // 重新加载资源包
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
                                }
                                // 无论是否新启用，都要重新加载资源包以应用更改
                                new Thread(() -> {
                                    try {
                                        Thread.sleep(1000); // 增加等待时间确保配置完全保存
                                        
                                        // 验证资源包配置后再重新加载
                                        Minecraft mc = Minecraft.getInstance();
                                        if (mc != null && mc.getResourcePackRepository() != null) {
                                            mc.getResourcePackRepository().reload();
                                            Thread.sleep(500);
                                            
                                            if (mc.getResourcePackRepository().getPack(packId) != null) {
                                                java.util.List<String> currentPacks = new java.util.ArrayList<>(mc.options.resourcePacks);
                                                if (currentPacks.contains(packId)) {
                                                    LOGGER.info("Resource pack verified after regeneration, reloading...");
                                                    
                                                    // 尝试直接加载资源包
                                                    try {
                                                        var packSelection = new java.util.ArrayList<net.minecraft.server.packs.repository.Pack>();
                                                        for (String enabledPackId : currentPacks) {
                                                            var pack = mc.getResourcePackRepository().getPack(enabledPackId);
                                                            if (pack != null) {
                                                                packSelection.add(pack);
                                                            }
                                                        }
                                                        mc.getResourcePackRepository().setSelected(packSelection.stream().map(pack -> pack.getId()).toList());
                                                        
                                                        // 选中完成后立即重新加载资源包
                                                        mc.reloadResourcePacks();
                                                        
                                                        LOGGER.info("Resource pack directly applied after regeneration");
                                                    } catch (Exception e) {
                                                        LOGGER.warn("Direct loading failed, using reloadResourcePacks()", e);
                                                        mc.reloadResourcePacks();
                                                    }
                                                    LOGGER.info("Resource pack reloaded successfully after regeneration with delay");
                                                } else {
                                                    LOGGER.warn("Resource pack not in enabled list after regeneration");
                                                }
                                            } else {
                                                LOGGER.warn("Resource pack not found in repository after regeneration");
                                            }
                                        }
                                    } catch (Exception e) {
                                        LOGGER.error("Error during delayed reload after regeneration", e);
                                    }
                                }).start();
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
                            LOGGER.info("Resource pack generation completed, verifying files...");
                            
                            // 额外等待确保所有文件都已写入磁盘
                            Thread.sleep(1000);
                            
                            // 验证关键文件是否真正存在
                            Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                            if (Files.exists(packMetaFile)) {
                                LOGGER.info("Resource pack files verified, attempting to enable...");
                                enableGeneratedResourcePack();
                            } else {
                                LOGGER.warn("Resource pack files not yet written, continuing to wait...");
                                continue; // 继续等待
                            }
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
                    
                    // 检查是否启用了自动生成功能
                    if (!Config.autoGenerateResourcePack) {
                        LOGGER.info("Automatic resource pack generation is disabled in config, skipping regeneration");
                        return;
                    }
                    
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
                            LOGGER.info("Resource pack generation completed, verifying files before applying...");
                            
                            // 额外等待确保所有文件都已写入磁盘
                            Thread.sleep(1000);
                            
                            // 验证关键文件是否真正存在
                            Path packMetaFile = Paths.get("resourcepacks/ExtendedBlocks_Generated/pack.mcmeta");
                            if (Files.exists(packMetaFile)) {
                                LOGGER.info("Resource pack files verified, applying and reloading...");
                                applyResourcePackAndReload();
                            } else {
                                LOGGER.warn("Resource pack files not yet written, continuing to wait...");
                                continue; // 继续等待
                            }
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
                            
                            // 延迟重新加载资源包以确保配置生效
                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000); // 增加等待时间确保配置完全保存
                                    
                                    // 验证资源包配置后再重新加载
                                    Minecraft mc = Minecraft.getInstance();
                                    if (mc != null && mc.getResourcePackRepository() != null) {
                                        mc.getResourcePackRepository().reload();
                                        Thread.sleep(500);
                                        
                                        if (mc.getResourcePackRepository().getPack(packId) != null) {
                                            java.util.List<String> currentPacks = new java.util.ArrayList<>(mc.options.resourcePacks);
                                            if (currentPacks.contains(packId)) {
                                                LOGGER.info("Resource pack verified after game load, reloading...");
                                                
                                                // 尝试直接加载资源包
                                                try {
                                                    var packSelection = new java.util.ArrayList<net.minecraft.server.packs.repository.Pack>();
                                                    for (String enabledPackId : currentPacks) {
                                                        var pack = mc.getResourcePackRepository().getPack(enabledPackId);
                                                        if (pack != null) {
                                                            packSelection.add(pack);
                                                        }
                                                    }
                                                    mc.getResourcePackRepository().setSelected(packSelection.stream().map(pack -> pack.getId()).toList());
                                                    
                                                    // 选中完成后立即重新加载资源包
                                                    mc.reloadResourcePacks();
                                                    
                                                    LOGGER.info("Resource pack directly applied after game load");
                                                } catch (Exception e) {
                                                    LOGGER.warn("Direct loading failed, using reloadResourcePacks()", e);
                                                    mc.reloadResourcePacks();
                                                }
                                                LOGGER.info("Resource pack reloaded successfully after game load");
                                            } else {
                                                LOGGER.warn("Resource pack not in enabled list after game load");
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    LOGGER.error("Error during delayed reload after game load", e);
                                }
                            }).start();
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
