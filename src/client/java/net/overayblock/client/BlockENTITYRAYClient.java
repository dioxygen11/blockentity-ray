package net.overayblock.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.overayblock.BlockENTITYRAY;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class BlockENTITYRAYClient implements ClientModInitializer {
	private static final int FILL_COLOR = 0x6633D17A;
	private static final int OUTLINE_COLOR = 0xCC33D17A;
	private static final VoxelShape FULL_BLOCK_SHAPE = Shapes.block();
	private static final String CATEGORY = "key.categories." + BlockENTITYRAY.MOD_ID;
	private static KeyMapping toggleOverlayKey;
	private static boolean overlayEnabled;

	@Override
	public void onInitializeClient() {
		toggleOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.blockentity-ray.toggle_overlay",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_F12,
				CATEGORY
		));

		ClientTickEvents.START_CLIENT_TICK.register(BlockENTITYRAYClient::handleToggleKey);
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> overlayEnabled ? InteractionResult.FAIL : InteractionResult.PASS);
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> overlayEnabled ? InteractionResult.FAIL : InteractionResult.PASS);
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> overlayEnabled ? InteractionResult.FAIL : InteractionResult.PASS);
		HudRenderCallback.EVENT.register((graphics, tickCounter) -> renderEntityDebugScreen(graphics));
		WorldRenderEvents.BEFORE_DEBUG_RENDER.register(BlockENTITYRAYClient::renderPlacementOverlay);
	}

	public static boolean isOverlayEnabled() {
		return overlayEnabled;
	}

	public static void renderEntityDebugScreen(GuiGraphics graphics) {
		if (!overlayEnabled) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		List<String> lines = buildEntityDebugLines(minecraft);
		int width = 0;

		for (String line : lines) {
			width = Math.max(width, minecraft.font.width(line));
		}

		int x = 4;
		int lineHeight = 10;
		int totalHeight = lines.size() * lineHeight + 6;
		int y = Math.max(4, graphics.guiHeight() - totalHeight - 4);
		graphics.fill(x - 2, y - 2, x + width + 6, y + totalHeight - 2, 0xA0000000);

		for (int i = 0; i < lines.size(); i++) {
			int color = i == 0 ? 0xFF55FF99 : 0xFFFFFFFF;
			graphics.drawString(minecraft.font, lines.get(i), x, y + i * lineHeight, color, true);
		}
	}

	public static void suppressBlockedKeybinds(Minecraft minecraft) {
		if (!overlayEnabled || minecraft.options == null) {
			return;
		}

		while (minecraft.options.keyInventory.consumeClick()) {
			// Drain only inventory clicks while the placement overlay is active.
		}
		minecraft.options.keyInventory.setDown(false);

		if (minecraft.gameMode != null && minecraft.gameMode.isDestroying()) {
			minecraft.gameMode.stopDestroyBlock();
		}
	}

	private static void handleToggleKey(Minecraft minecraft) {
		while (toggleOverlayKey.consumeClick()) {
			overlayEnabled = !overlayEnabled;

			if (minecraft.player != null) {
				minecraft.gui.setOverlayMessage(
						Component.literal("Entity Overlay: ")
								.withStyle(ChatFormatting.YELLOW)
								.append(
										Component.literal(overlayEnabled ? "Enabled" : "Disabled")
												.withStyle(
														overlayEnabled
																? ChatFormatting.GREEN
																: ChatFormatting.RED
												)
								)
						,
						false
                );
			}
		}
	}

	private static void renderPlacementOverlay(WorldRenderContext context) {
		if (!overlayEnabled || context.matrixStack() == null) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Optional<PlacementPreview> preview = findPlacementPreview(minecraft);

		if (preview.isEmpty() || context.consumers() == null) {
			return;
		}

		PlacementPreview placementPreview = preview.get();
		Vec3 cameraPos = context.camera().getPosition();

		double x = placementPreview.pos().getX() - cameraPos.x;
		double y = placementPreview.pos().getY() - cameraPos.y;
		double z = placementPreview.pos().getZ() - cameraPos.z;

		// --- ส่วนที่ปรับปรุงใหม่ให้เล็กลงนิดเดียว ---
		double margin = 0.002;          // ระยะบีบเข้า (นิดเดียวจริงๆ)
		float scale = 0.996F;           // คำนวณจาก 1.0 - (margin * 2)

		context.matrixStack().pushPose();

		// ขยับเข้าไปนิดเดียว และย่อสเกลให้เกือบเต็ม 1.0
		context.matrixStack().translate(x + margin, y + margin, z + margin);
		context.matrixStack().scale(scale, scale, scale);

		VertexConsumer fillConsumer = context.consumers().getBuffer(RenderType.debugQuads());
		renderFilledCube(context.matrixStack(), fillConsumer, 0, 0, 0, FILL_COLOR);

		VertexConsumer lineConsumer = context.consumers().getBuffer(RenderType.lines());
		LevelRenderer.renderVoxelShape(
				context.matrixStack(),
				lineConsumer,
				placementPreview.shape(),
				0,
				0,
				0,
				colorRed(OUTLINE_COLOR),
				colorGreen(OUTLINE_COLOR),
				colorBlue(OUTLINE_COLOR),
				colorAlpha(OUTLINE_COLOR),
				true
		);

		context.matrixStack().popPose();
		// ---------------------------------------
	}

	private static List<String> buildEntityDebugLines(Minecraft minecraft) {
		Optional<PlacementPreview> preview = findPlacementPreview(minecraft);

		if (minecraft.level == null || preview.isEmpty()) {
			return List.of("Block Entity Ray: ", "No target block");
		}

		AABB scanBox = preview.get().scanBox();
		List<Entity> entities = minecraft.level.getEntities(EntityTypeTest.forClass(Entity.class), scanBox, entity -> entity.getBoundingBox().intersects(scanBox));
		Map<String, Integer> counts = new TreeMap<>();

		for (Entity entity : entities) {
			String name = entity.getType().getDescription().getString();
			counts.merge(name, 1, Integer::sum);
		}

		List<String> lines = new ArrayList<>();
		lines.add("Block Entity Ray: " + entities.size() + " entities");
		lines.add("Box: " + preview.get().pos().getX() + " " + preview.get().pos().getY() + " " + preview.get().pos().getZ());

		if (counts.isEmpty()) {
			lines.add("empty");
			return lines;
		}

		for (Map.Entry<String, Integer> entry : counts.entrySet()) {
			lines.add(entry.getKey() + " x" + entry.getValue());
		}

		return lines;
	}

	private static Optional<PlacementPreview> findPlacementPreview(Minecraft minecraft) {
		if (minecraft.level == null || minecraft.player == null) {
			return Optional.empty();
		}

		double pickRange = minecraft.gameMode == null ? 4.5D : minecraft.gameMode.getPickRange();
		HitResult raycastResult = minecraft.player.pick(pickRange, 1.0F, false);

		if (!(raycastResult instanceof BlockHitResult hitResult) || hitResult.getType() != HitResult.Type.BLOCK) {
			return Optional.empty();
		}

		BlockPos hitPos = hitResult.getBlockPos();
		BlockState hitState = minecraft.level.getBlockState(hitPos);
		Direction hitDirection = hitResult.getDirection();
		BlockPos previewPos = hitState.canBeReplaced() ? hitPos : hitPos.relative(hitDirection);

		if (!minecraft.level.isInWorldBounds(previewPos)) {
			return Optional.empty();
		}

		// ส่งค่า Vec3.ZERO กลับไปแทน เพื่อไม่ให้มีการยกตัว (Offset)
		return Optional.of(new PlacementPreview(previewPos, FULL_BLOCK_SHAPE, Vec3.ZERO));
	}

	private static void renderFilledCube(PoseStack poseStack, VertexConsumer vertexConsumer, double x, double y, double z, int color) {
		float minX = (float) x;
		float minY = (float) y;
		float minZ = (float) z;
		float maxX = minX + 1.0F;
		float maxY = minY + 1.0F;
		float maxZ = minZ + 1.0F;
		PoseStack.Pose pose = poseStack.last();

		quad(pose, vertexConsumer, minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ, color);
		quad(pose, vertexConsumer, maxX, minY, maxZ, minX, minY, maxZ, minX, maxY, maxZ, maxX, maxY, maxZ, color);
		quad(pose, vertexConsumer, minX, minY, maxZ, minX, minY, minZ, minX, maxY, minZ, minX, maxY, maxZ, color);
		quad(pose, vertexConsumer, maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, color);
		quad(pose, vertexConsumer, minX, maxY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, minX, maxY, maxZ, color);
		quad(pose, vertexConsumer, minX, minY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, minX, minY, minZ, color);
	}

	private static AABB scanBox(BlockPos pos) {
		return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D);
	}

	private static void quad(PoseStack.Pose pose, VertexConsumer vertexConsumer, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int color) {
		vertexConsumer.vertex(pose.pose(), x1, y1, z1).color(color).endVertex();
		vertexConsumer.vertex(pose.pose(), x2, y2, z2).color(color).endVertex();
		vertexConsumer.vertex(pose.pose(), x3, y3, z3).color(color).endVertex();
		vertexConsumer.vertex(pose.pose(), x4, y4, z4).color(color).endVertex();
	}

	private static float colorAlpha(int color) {
		return ((color >>> 24) & 0xFF) / 255.0F;
	}

	private static float colorRed(int color) {
		return ((color >>> 16) & 0xFF) / 255.0F;
	}

	private static float colorGreen(int color) {
		return ((color >>> 8) & 0xFF) / 255.0F;
	}

	private static float colorBlue(int color) {
		return (color & 0xFF) / 255.0F;
	}

	private record PlacementPreview(BlockPos pos, VoxelShape shape, Vec3 offset) {
		private AABB scanBox() {
			return BlockENTITYRAYClient.scanBox(pos);
		}
	}
}
