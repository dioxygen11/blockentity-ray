package net.overayblock.client.mixin;

import net.minecraft.client.Minecraft;
import net.overayblock.client.BlockENTITYRAYClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftInputLockMixin {
	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void blockInventoryWhileOverlayIsActive(CallbackInfo info) {
		BlockENTITYRAYClient.suppressBlockedKeybinds((Minecraft) (Object) this);
	}
}
