package net.eclipseverse.entityhighlighter;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class EntityHighlighterClient implements ClientModInitializer {
    private Entity currentTarget = null;
    private boolean modEnabled = true;

    private KeyBinding toggleModKey;
    private KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        // Load config
        EntityHighlighterConfig.load();

        // Register keybinding to toggle mod (default: H key)
        toggleModKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.entityhighlighter.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.entityhighlighter"
        ));

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.entityhighlighter.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "category.entityhighlighter"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.world != null) {
                handleKeyPress(client);
                if (modEnabled) {
                    checkForTarget(client);
                } else {
                    currentTarget = null;
                }
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(this::renderEntityOverlay);
    }

    private void handleKeyPress(MinecraftClient client) {
        // Toggle mod on/off
        while (toggleModKey.wasPressed()) {
            modEnabled = !modEnabled;

            if (client.player != null) {
                String status = modEnabled ? "§aEnabled" : "§cDisabled";
                client.player.sendMessage(
                        Text.literal("§7Entity Highlighter: " + status),
                        true
                );
            }

            if (!modEnabled) {
                currentTarget = null;
            }
        }

        // Open config screen (NEW)
        while (openConfigKey.wasPressed()) {
            client.setScreen(new EntityHighlighterConfigScreen(client.currentScreen));
        }
    }

    private void checkForTarget(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;

        if (hit == null || hit.getType() != HitResult.Type.ENTITY) {
            currentTarget = null;
            return;
        }

        EntityHitResult entityHit = (EntityHitResult) hit;
        Entity target = entityHit.getEntity();

        if (target == client.player) {
            currentTarget = null;
            return;
        }

        // Filter out mobs if disabled
        if (!EntityHighlighterConfig.allowMobs && target instanceof net.minecraft.entity.mob.MobEntity) {
            currentTarget = null;
            return;
        }

        // Filter out armor stands if disabled
        if (!EntityHighlighterConfig.allowArmorStands && target instanceof net.minecraft.entity.decoration.ArmorStandEntity) {
            currentTarget = null;
            return;
        }

        currentTarget = target;
    }

    private void renderEntityOverlay(WorldRenderContext context) {
        if (!modEnabled || currentTarget == null || currentTarget.isRemoved()) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        Vec3d camera = context.camera().getPos();

        matrices.push();

        double x = currentTarget.getX() - camera.x;
        double y = currentTarget.getY() - camera.y;
        double z = currentTarget.getZ() - camera.z;
        matrices.translate(x, y, z);

        Box box = currentTarget.getBoundingBox()
                .offset(-currentTarget.getX(), -currentTarget.getY(), -currentTarget.getZ());

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        Tessellator tessellator = Tessellator.getInstance();

        // Get color from config
        float red = EntityHighlighterConfig.red;
        float green = EntityHighlighterConfig.green;
        float blue = EntityHighlighterConfig.blue;
        float alpha = EntityHighlighterConfig.alpha;

        drawBox(matrices, tessellator, box);

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();

        matrices.pop();
    }

    private void drawBox(MatrixStack matrices, Tessellator tessellator, Box box) {
        BufferBuilder builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Use the current config color
        float r = EntityHighlighterConfig.red;
        float g = EntityHighlighterConfig.green;
        float b = EntityHighlighterConfig.blue;
        float a = EntityHighlighterConfig.alpha;

        // Bottom
        builder.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        // Top
        builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        builder.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        // North
        builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        // South
        builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        // West
        builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        builder.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        // East
        builder = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        builder.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }
}