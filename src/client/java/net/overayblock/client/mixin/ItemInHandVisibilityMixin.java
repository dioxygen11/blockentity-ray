package net.overayblock.client.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.overayblock.client.BlockENTITYRAYClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandVisibilityMixin {
	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack useEmptyMainHandAsOverlayTarget(LocalPlayer player) {
		return BlockENTITYRAYClient.isOverlayEnabled() ? ItemStack.EMPTY : player.getMainHandItem();
	}

	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack useEmptyOffHandAsOverlayTarget(LocalPlayer player) {
		return BlockENTITYRAYClient.isOverlayEnabled() ? ItemStack.EMPTY : player.getOffhandItem();
	}
}
