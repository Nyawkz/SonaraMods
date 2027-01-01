package dev.sonara.startrack;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.util.*;

@Mod(Startrack.MOD_ID)
public final class Startrack {
    public static final String MOD_ID = "startrack";
    public Startrack() {}
}

enum Category { PVP, VISUALS, BUILD, PLAYER, WORLD, MISC }

enum ModuleId {
    XRAY("Xray", Category.VISUALS, GLFW.GLFW_KEY_X),
    ESP("ESP", Category.VISUALS, GLFW.GLFW_KEY_J),
    TRAJECTORY("Trajectory", Category.VISUALS, GLFW.GLFW_KEY_G),
    FREECAM("FreeCam", Category.VISUALS, GLFW.GLFW_KEY_V),
    FULLBRIGHT("FullBright", Category.VISUALS, GLFW.GLFW_KEY_B),
    KILL_LEGIT("KillLegit", Category.PVP, GLFW.GLFW_KEY_R),
    AUTO_CLICK("AutoClick", Category.COMBAT, GLFW.GLFW_KEY_C),
    DRAG_CLICK("DragClick", Category.BUILD, GLFW.GLFW_KEY_UNKNOWN),
    BEDROCK_BUILD("BedrockBuild", Category.BUILD, GLFW.GLFW_KEY_UNKNOWN),
    AIR_PLACE("AirPlace", Category.BUILD, GLFW.GLFW_KEY_UNKNOWN),
    SORT_FEATURES("SortFeatures", Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN),
    PANIC("Panic", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);

    final String title;
    final Category category;
    final int defaultKey;
    boolean enabled;
    int key;
    ModuleId(String title, Category category, int key) {
        this.title = title; this.category = category; this.defaultKey = key; this.key = key;
    }
}

final class StartrackState {
    static final Minecraft MC = Minecraft.getInstance();
    static final EnumMap<ModuleId, KeyMapping> BINDS = new EnumMap<>(ModuleId.class);
    static boolean menuOpen;
    static int clickDelay;
    static boolean autoClickWasActive;
    static int dragClickDelay;
    static int placeDelay;
    static final ArrayDeque<Integer> TRANSFER_QUEUE = new ArrayDeque<>();
    static int transferMenuId = -1;
    static ArmorStand freeCam;
    static double savedGamma = -1;
    static boolean panic;
    static boolean loaded;
    static int xrayOpacity = 0;
    static String xrayWhitelistText = "minecraft:coal_ore,minecraft:deepslate_coal_ore,minecraft:copper_ore,minecraft:deepslate_copper_ore,minecraft:iron_ore,minecraft:deepslate_iron_ore,minecraft:gold_ore,minecraft:deepslate_gold_ore,minecraft:diamond_ore,minecraft:deepslate_diamond_ore,minecraft:nether_gold_ore,minecraft:nether_quartz_ore,minecraft:ancient_debris,minecraft:chest,minecraft:trapped_chest,minecraft:spawner,minecraft:mossy_cobblestone,minecraft:stone_bricks,minecraft:mossy_stone_bricks";
    static final Set<String> XRAY_WHITELIST = new HashSet<>();
    static final ThreadLocal<BlockState> XRAY_CURRENT_STATE = new ThreadLocal<>();
    static int selectedCategory;
    static final Category[] CATEGORIES = Category.values();
    static final Path CONFIG = FMLPaths.CONFIGDIR.get().resolve("startrack").resolve("modules.properties");

    private StartrackState() {}

    static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
        for (ModuleId m : ModuleId.values()) {
            KeyMapping mapping = new KeyMapping("key.startrack." + m.name().toLowerCase(Locale.ROOT),
                    InputConstants.Type.KEYSYM, m.defaultKey, "key.categories.startrack");
            BINDS.put(m, mapping);
            event.register(mapping);
        }
    }

    static final KeyMapping OPEN = new KeyMapping("key.startrack.open", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.startrack");

    static void load() {
        parseWhitelist();
        try {
            Files.createDirectories(CONFIG.getParent());
            if (!Files.exists(CONFIG)) return;
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG)) { p.load(in); }
            xrayOpacity = Integer.parseInt(p.getProperty("xray.opacity", "0"));
            xrayWhitelistText = p.getProperty("xray.whitelist", xrayWhitelistText);
            parseWhitelist();
            for (ModuleId m : ModuleId.values()) {
                m.enabled = Boolean.parseBoolean(p.getProperty(m.name() + ".enabled", "false"));
                m.key = Integer.parseInt(p.getProperty(m.name() + ".key", Integer.toString(m.defaultKey)));
                KeyMapping k = BINDS.get(m);
                if (k != null)
                    k.setKey(InputConstants.Type.KEYSYM.getOrCreate(m.key));
            }
        } catch (Exception ignored) {}
    }

    static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Properties p = new Properties();
            p.setProperty("xray.opacity", Integer.toString(xrayOpacity));
            p.setProperty("xray.whitelist", xrayWhitelistText);
            for (ModuleId m : ModuleId.values()) {
                p.setProperty(m.name() + ".enabled", Boolean.toString(m.enabled));
                p.setProperty(m.name() + ".key", Integer.toString(m.key));
            }
            try (OutputStream out = Files.newOutputStream(CONFIG)) { p.store(out, "Startrack module settings"); }
            MC.options.save();
        } catch (IOException ignored) {}
    }

    static void parseWhitelist() {
        XRAY_WHITELIST.clear();
        for (String id : xrayWhitelistText.split(",")) {
            String normalized = id.trim().toLowerCase(Locale.ROOT);
            if (!normalized.isEmpty()) XRAY_WHITELIST.add(normalized.contains(":") ? normalized : "minecraft:" + normalized);
        }
    }

    static boolean isXrayActive() { return ModuleId.XRAY.enabled; }
    static void setXrayCurrentState(BlockState state) { XRAY_CURRENT_STATE.set(state); }
    static BlockState currentXrayState() { return XRAY_CURRENT_STATE.get(); }
    static int xrayOpacity() { return Math.max(0, Math.min(100, xrayOpacity)); }

    static boolean isXrayWhitelisted(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return XRAY_WHITELIST.contains(id);
    }

    static void rebuildChunks() {
        if (MC.levelRenderer != null) MC.levelRenderer.allChanged();
    }

    static void toggle(ModuleId m) {
        if (m == ModuleId.PANIC) { panic(); return; }
        m.enabled = !m.enabled;
        if (m == ModuleId.FULLBRIGHT) updateGamma();
        if (m == ModuleId.XRAY) rebuildChunks();
        if (m == ModuleId.FREECAM) syncFreecam();
        save();
    }

    static void panic() {
        for (ModuleId m : ModuleId.values()) {
            m.enabled = false;
            m.key = GLFW.GLFW_KEY_UNKNOWN;
            KeyMapping mapping = BINDS.get(m);
            if (mapping != null) mapping.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_UNKNOWN));
        }
        OPEN.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_UNKNOWN));
        syncFreecam();
        menuOpen = false;
        panic = true;
        updateGamma();
        save();
        MC.options.save();
        if (MC.screen != null) MC.setScreen(null);
    }

    static void updateGamma() {
        if (MC.options == null) return;
        if (ModuleId.FULLBRIGHT.enabled) {
            if (savedGamma < 0) savedGamma = MC.options.gamma().get();
            MC.options.gamma().set(16.0);
        } else if (savedGamma >= 0) {
            MC.options.gamma().set(savedGamma);
            savedGamma = -1;
        }
    }

    static void tick() {
        if (!loaded) { load(); loaded = true; }
        if (MC.player == null || MC.level == null) return;
        while (OPEN.consumeClick()) {
            if (MC.screen == null) MC.setScreen(new StartrackScreen());
            else if (MC.screen instanceof StartrackScreen) MC.setScreen(null);
        }
        for (ModuleId m : ModuleId.values()) {
            KeyMapping key = BINDS.get(m);
            if (key != null) while (key.consumeClick()) toggle(m);
        }
        processTransferQueue();
        tickFreecam();
        if (MC.options.keyUse.isDown() && (ModuleId.AIR_PLACE.enabled || ModuleId.BEDROCK_BUILD.enabled || ModuleId.DRAG_CLICK.enabled)) {
            if (++placeDelay >= 3) {
                placeDelay = 0;
                if (ModuleId.AIR_PLACE.enabled) {
                    BlockPos target = BlockPos.containing(MC.player.getEyePosition().add(MC.player.getLookAngle().scale(4.5)));
                    BlockHitResult airHit = new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false);
                    MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, airHit);
                } else if (ModuleId.BEDROCK_BUILD.enabled) {
                    Direction face = Direction.fromYRot(MC.player.getYRot());
                    BlockPos support = MC.player.getOnPos();
                    Vec3 hitPoint = Vec3.atCenterOf(support).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
                    BlockHitResult sideHit = new BlockHitResult(hitPoint, face, support, false);
                    MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, sideHit);
                } else if (MC.hitResult instanceof BlockHitResult blockHit) {
                    MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, blockHit);
                }
            }
        } else placeDelay = 0;

        if (ModuleId.AUTO_CLICK.enabled) {
            MC.options.keyAttack.setDown(true);
            autoClickWasActive = true;
        } else if (autoClickWasActive) {
            MC.options.keyAttack.setDown(false);
            autoClickWasActive = false;
        }

        if (ModuleId.KILL_LEGIT.enabled) runKillLegit();
        updateGamma();
    }

    static boolean isFreecamActive() { return ModuleId.FREECAM.enabled; }
    static ArmorStand freeCamEntity() { return freeCam; }

    static void syncFreecam() {
        if (MC.player == null || MC.level == null) { freeCam = null; return; }
        if (ModuleId.FREECAM.enabled) {
            if (freeCam == null) {
                freeCam = new ArmorStand(MC.level, MC.player.getX(), MC.player.getY(), MC.player.getZ());
                freeCam.setInvisible(true);
                freeCam.setNoGravity(true);
                freeCam.setYRot(MC.player.getYRot());
                freeCam.setXRot(MC.player.getXRot());
            }
            MC.setCameraEntity(freeCam);
        } else if (freeCam != null) {
            MC.setCameraEntity(MC.player);
            freeCam = null;
        }
    }

    static void tickFreecam() {
        if (!ModuleId.FREECAM.enabled || MC.player == null || MC.level == null) {
            if (freeCam != null) syncFreecam();
            return;
        }
        if (freeCam == null) syncFreecam();
        if (freeCam == null) return;
        Vec3 look = freeCam.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0, look.z);
        if (forward.lengthSqr() > 0) forward = forward.normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 movement = Vec3.ZERO;
        if (MC.options.keyUp.isDown()) movement = movement.add(forward);
        if (MC.options.keyDown.isDown()) movement = movement.subtract(forward);
        if (MC.options.keyRight.isDown()) movement = movement.add(right);
        if (MC.options.keyLeft.isDown()) movement = movement.subtract(right);
        if (MC.options.keyJump.isDown()) movement = movement.add(0, 1, 0);
        if (MC.options.keyShift.isDown()) movement = movement.add(0, -1, 0);
        if (movement.lengthSqr() > 0) {
            double speed = MC.options.keySprint.isDown() ? 0.9 : 0.35;
            freeCam.setPos(freeCam.position().add(movement.normalize().scale(speed)));
        }
    }

    static void queueTransfer(AbstractContainerScreen<?> screen, boolean dumpToContainer) {
        var menu = screen.getMenu();
        int containerSlots = menu.slots.size() - 36;
        if (containerSlots <= 0) return;
        TRANSFER_QUEUE.clear();
        transferMenuId = menu.containerId;
        if (dumpToContainer) {
            for (int i = containerSlots; i < menu.slots.size(); i++) TRANSFER_QUEUE.add(i);
        } else {
            for (int i = 0; i < containerSlots; i++) TRANSFER_QUEUE.add(i);
        }
    }

    static void processTransferQueue() {
        if (TRANSFER_QUEUE.isEmpty() || MC.player == null || MC.gameMode == null || MC.screen == null) return;
        if (!(MC.screen instanceof AbstractContainerScreen<?> screen) || screen.getMenu().containerId != transferMenuId) {
            TRANSFER_QUEUE.clear();
            transferMenuId = -1;
            return;
        }
        int slot = TRANSFER_QUEUE.removeFirst();
        if (slot >= 0 && slot < screen.getMenu().slots.size()
                && !screen.getMenu().slots.get(slot).getItem().isEmpty()) {
            MC.gameMode.handleInventoryMouseClick(transferMenuId, slot, 0, ClickType.QUICK_MOVE, MC.player);
        }
    }

    private static void runKillLegit() {
        Player player = MC.player;
        LivingEntity target = null;
        double best = 4.5 * 4.5;
        for (var entity : MC.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == player || !living.isAlive() || living.isInvisible()) continue;
            if (living instanceof Player) continue;
            double distance = player.distanceToSqr(living);
            if (distance < best && player.hasLineOfSight(living)) { best = distance; target = living; }
        }
        if (target == null) return;
        double dx = target.getX() - player.getX();
        double dz = target.getZ() - player.getZ();
        double dy = target.getEyeY() - player.getEyeY();
        float wantedYaw = (float)(Mth.atan2(dz, dx) * (180F / Math.PI)) - 90F;
        float wantedPitch = (float)(-(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * (180F / Math.PI)));
        player.setYRot(player.getYRot() + Mth.clamp(Mth.wrapDegrees(wantedYaw - player.getYRot()), -7.0F, 7.0F));
        player.setXRot(player.getXRot() + Mth.clamp(wantedPitch - player.getXRot(), -5.0F, 5.0F));
        player.setYHeadRot(player.getYRot());
        if (player.getAttackStrengthScale(0.0F) >= 1.0F && best < 3.2 * 3.2)
            MC.gameMode.attack(player, target);
    }
}

@EventBusSubscriber(modid = Startrack.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class StartrackModEvents {
    private StartrackModEvents() {}
    @SubscribeEvent static void keys(RegisterKeyMappingsEvent event) { StartrackState.registerKeys(event); }
}

@EventBusSubscriber(modid = Startrack.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class StartrackClientEvents {
    private StartrackClientEvents() {}
    @SubscribeEvent static void tick(ClientTickEvent.Post event) { StartrackState.tick(); }
    @SubscribeEvent static void containerButtons(ScreenEvent.Init.Post event) {
        if (!ModuleId.SORT_FEATURES.enabled) return;
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        if (screen.getMenu().slots.size() < 45) return;
        int x = screen.getGuiLeft() + screen.getXSize() - 92;
        int y = Math.max(2, screen.getGuiTop() - 22);
        event.addListener(net.minecraft.client.gui.components.Button.builder(Component.literal("Dump"),
                b -> StartrackState.queueTransfer(screen, true)).bounds(x, y, 42, 18).build());
        event.addListener(net.minecraft.client.gui.components.Button.builder(Component.literal("Load"),
                b -> StartrackState.queueTransfer(screen, false)).bounds(x + 45, y, 42, 18).build());
    }

    @SubscribeEvent static void worldEsp(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || (!ModuleId.ESP.enabled && !ModuleId.TRAJECTORY.enabled && !ModuleId.AIR_PLACE.enabled)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || event.getPoseStack() == null) return;
        var pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        if (ModuleId.AIR_PLACE.enabled && mc.player != null) {
            BlockPos target = BlockPos.containing(mc.player.getEyePosition().add(mc.player.getLookAngle().scale(4.5)));
            LevelRenderer.renderLineBox(pose, lines, new AABB(target).inflate(0.002), 1.0F, 0.12F, 0.12F, 1.0F);
        }
        if (ModuleId.TRAJECTORY.enabled) {
            var held = mc.player.getMainHandItem();
            boolean arrowLike = held.is(Items.BOW) || held.is(Items.CROSSBOW) || held.is(Items.TRIDENT);
            double speed = arrowLike ? 3.0 : 1.5;
            double gravity = arrowLike ? 0.05 : 0.03;
            Vec3 point = mc.player.getEyePosition();
            Vec3 velocity = mc.player.getLookAngle().scale(speed);
            for (int step = 0; step < 100; step++) {
                Vec3 next = point.add(velocity);
                BlockHitResult collision = mc.level.clip(new ClipContext(point, next,
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
                if (collision.getType() != HitResult.Type.MISS) next = collision.getLocation();
                var matrix = pose.last().pose();
                lines.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z).setColor(255, 220, 40, 255).setNormal(0, 1, 0);
                lines.addVertex(matrix, (float)next.x, (float)next.y, (float)next.z).setColor(255, 220, 40, 255).setNormal(0, 1, 0);
                if (collision.getType() != HitResult.Type.MISS) break;
                point = next;
                velocity = velocity.add(0, -gravity, 0).scale(0.99);
            }
        }
        if (ModuleId.ESP.enabled) for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player || !living.isAlive()) continue;
            double distance = mc.player.distanceTo(living);
            if (distance > 64.0) continue;
            float red, green, blue;
            if (living.isInvisible()) {
                red = 0.9F; green = 0.25F; blue = 1.0F;
            } else if (living instanceof Player) {
                if (distance < 8) { red = 1.0F; green = 0.12F; blue = 0.12F; }
                else if (distance < 24) { red = 1.0F; green = 0.82F; blue = 0.08F; }
                else { red = 0.12F; green = 1.0F; blue = 0.28F; }
            } else {
                red = 0.2F; green = 0.72F; blue = 1.0F;
            }
            LevelRenderer.renderLineBox(pose, lines, living.getBoundingBox().inflate(0.025), red, green, blue, 1.0F);
        }
        if (ModuleId.ESP.enabled) {
            int chunkX = mc.player.chunkPosition().x;
            int chunkZ = mc.player.chunkPosition().z;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    LevelChunk chunk = mc.level.getChunkSource().getChunk(chunkX + dx, chunkZ + dz, false);
                    if (chunk == null) continue;
                    for (var blockEntity : chunk.getBlockEntities().values()) {
                        if (!(blockEntity instanceof ChestBlockEntity || blockEntity instanceof SpawnerBlockEntity
                                || blockEntity instanceof ShulkerBoxBlockEntity)) continue;
                        BlockPos pos = blockEntity.getBlockPos();
                        if (mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64 * 64) continue;
                        float red = blockEntity instanceof SpawnerBlockEntity ? 1.0F : 0.85F;
                        float green = blockEntity instanceof SpawnerBlockEntity ? 0.15F : 0.55F;
                        float blue = blockEntity instanceof SpawnerBlockEntity ? 0.15F : 1.0F;
                        LevelRenderer.renderLineBox(pose, lines, new AABB(pos).inflate(0.015), red, green, blue, 1.0F);
                    }
                }
            }
        }
        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    @SubscribeEvent static void hud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || StartrackState.panic) return;
        GuiGraphics g = event.getGuiGraphics();
        int y = 8;
        for (ModuleId m : ModuleId.values()) {
            if (m.enabled && m != ModuleId.PANIC && m != ModuleId.SORT_FEATURES) {
                String line = "§b" + m.title;
                g.drawString(mc.font, line, 8, y, 0xFFFFFF, true);
                y += 11;
            }
        }
        if (ModuleId.ESP.enabled) {
            int count = 0;
            for (var entity : mc.level.entitiesForRendering()) {
                if (entity instanceof LivingEntity living && living != mc.player && living.isAlive()
                        && mc.player.distanceToSqr(living) < 48 * 48 && count < 8) {
                    String name = living.hasCustomName() ? living.getCustomName().getString() : living.getType().getDescription().getString();
                    int distance = (int) mc.player.distanceTo(living);
                    int color = living.isInvisible() ? 0xFFAA55 : distance < 8 ? 0xFF5555 : distance < 24 ? 0xFFFF55 : 0x55FF77;
                    g.drawString(mc.font, name + "  " + distance + "m", 8, y, color, true);
                    y += 10; count++;
                }
            }
        }
    }
}

final class StartrackScreen extends Screen {
    private int tab;
    private ModuleId listening;
    private static int panelOffsetX;
    private static int panelOffsetY;
    private boolean dragging;
    private double dragGrabX;
    private double dragGrabY;
    private final Map<ModuleId, Integer> scrollRows = new EnumMap<>(ModuleId.class);

    StartrackScreen() { super(Component.literal("Startrack")); }

    private int panelX() { return Math.max(0, Math.min(width - 420, width / 2 - 230 + panelOffsetX)); }
    private int panelY() { return Math.max(0, Math.min(height - 292, height / 2 - 145 + panelOffsetY)); }

    @Override protected void init() {
        int left = panelX();
        int top = panelY();
        int index = 0;
        for (Category category : Category.values()) {
            final int id = index++;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal(category.name()), b -> { tab = id; clearWidgets(); init(); })
                    .bounds(left + 8, top + 32 + id * 31, 92, 25).build());
        }
        int row = 0;
        for (ModuleId module : ModuleId.values()) {
            if (module.category != Category.values()[tab]) continue;
            final ModuleId selected = module;
            int y = top + 36 + row++ * 35;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal((module.enabled ? "§a● " : "§7○ ") + module.title),
                    b -> { StartrackState.toggle(selected); clearWidgets(); init(); })
                    .bounds(left + 116, y, 176, 26).build());
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Bind: " + keyName(module.key)),
                    b -> { listening = selected; b.setMessage(Component.literal("Press a key...")); })
                    .bounds(left + 300, y, 104, 26).build());
        }
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Panic"),
                b -> StartrackState.panic()).bounds(left + 8, top + 257, 92, 25).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Xray settings"),
                b -> Minecraft.getInstance().setScreen(new XrayConfigScreen(this))).bounds(left + 116, top + 257, 150, 25).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Close"),
                b -> onClose()).bounds(left + 338, top + 257, 66, 25).build());
    }

    private String keyName(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return "None";
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            listening.key = keyCode == GLFW.GLFW_KEY_ESCAPE ? GLFW.GLFW_KEY_UNKNOWN : keyCode;
            KeyMapping mapping = StartrackState.BINDS.get(listening);
            if (mapping != null) mapping.setKey(InputConstants.Type.KEYSYM.getOrCreate(listening.key));
            listening = null;
            StartrackState.save();
            clearWidgets(); init();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        int x = panelX(), y = panelY();
        g.fill(x, y, x + 420, y + 292, 0xF0181C26);
        g.fill(x, y, x + 420, y + 26, 0xFF26364A);
        g.drawString(font, "STARTRACK  /  CLIENT", x + 10, y + 9, 0xFFFFFFFF, false);
        g.drawString(font, "Right Shift  •  Minecraft 1.21.1", x + 244, y + 9, 0xFFB7C7D8, false);
        g.drawString(font, "Modules", x + 116, y + 29, 0xFF9BAFC3, false);
        if (listening != null) g.drawCenteredString(font, "Press any key to bind " + listening.title, width / 2, y + 238, 0xFFFFFF55);
        super.render(g, mx, my, partial);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= panelX() && mouseX <= panelX() + 420
                && mouseY >= panelY() && mouseY <= panelY() + 26) {
            dragging = true;
            dragGrabX = mouseX - panelX();
            dragGrabY = mouseY - panelY();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            panelOffsetX = (int)Math.round(mouseX - dragGrabX - (width / 2.0 - 230));
            panelOffsetY = (int)Math.round(mouseY - dragGrabY - (height / 2.0 - 145));
            clearWidgets();
            init();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public void onClose() { StartrackState.menuOpen = false; super.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}


final class XrayConfigScreen extends Screen {
    private final Screen parent;
    private net.minecraft.client.gui.components.EditBox whitelist;
    private int opacity;
    XrayConfigScreen(Screen parent) { super(Component.literal("Startrack • Xray")); this.parent = parent; opacity = StartrackState.xrayOpacity; }

    @Override protected void init() {
        int cx = width / 2;
        whitelist = new net.minecraft.client.gui.components.EditBox(font, cx - 180, height / 2 - 30, 360, 22, Component.literal("Whitelist"));
        whitelist.setMaxLength(4096);
        whitelist.setValue(StartrackState.xrayWhitelistText);
        addRenderableWidget(whitelist);
        addRenderableWidget(new net.minecraft.client.gui.components.AbstractSliderButton(cx - 180, height / 2 + 5, 360, 22,
                Component.empty(), opacity / 100.0) {
            @Override protected void updateMessage() { opacity = (int)Math.round(value * 100); setMessage(Component.literal("Opacity of other blocks: " + opacity + "%")); }
            @Override protected void applyValue() { opacity = (int)Math.round(value * 100); }
        });
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Save"),
                b -> { StartrackState.xrayOpacity = opacity; StartrackState.xrayWhitelistText = whitelist.getValue(); StartrackState.parseWhitelist(); StartrackState.save(); StartrackState.rebuildChunks(); Minecraft.getInstance().setScreen(parent); })
                .bounds(cx - 90, height / 2 + 48, 85, 22).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Cancel"),
                b -> Minecraft.getInstance().setScreen(parent)).bounds(cx + 5, height / 2 + 48, 85, 22).build());
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        g.drawCenteredString(font, "Xray settings", width / 2, height / 2 - 78, 0xFFFFFFFF);
        g.drawString(font, "Comma-separated block IDs (minecraft:...)", width / 2 - 180, height / 2 - 47, 0xFFB7C7D8);
        g.drawString(font, "0% hides non-whitelisted blocks; 100% keeps them opaque.", width / 2 - 180, height / 2 + 34, 0xFFB7C7D8);
        super.render(g, mx, my, partial);
    }
    @Override public boolean isPauseScreen() { return false; }
}
