package com.equitice.luxname.mixin;

import com.equitice.luxname.ColorCodeParser;
import com.equitice.luxname.RenameStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getName", at = @At("RETURN"), cancellable = true)
    private void luxname$getCustomName(CallbackInfoReturnable<Text> cir) {
        ItemStack self = (ItemStack)(Object)this;
        String stored = RenameStorage.get(self);
        if (stored != null) cir.setReturnValue(ColorCodeParser.fromLegacy(stored));
    }
}
