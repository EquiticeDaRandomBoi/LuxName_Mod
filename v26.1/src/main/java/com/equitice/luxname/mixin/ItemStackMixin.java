package com.equitice.luxname.mixin;

import com.equitice.luxname.ColorCodeParser;
import com.equitice.luxname.RenameStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void luxname$getCustomName(CallbackInfoReturnable<Component> cir) {
        ItemStack self = (ItemStack)(Object)this;
        String stored = RenameStorage.get(self);
        if (stored != null) cir.setReturnValue(ColorCodeParser.fromLegacy(stored));
    }
}
