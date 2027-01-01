package nexus.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import nexus.Nexus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nexus$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Float> cir) {
        if (changing && Nexus.zooming()) cir.setReturnValue((float) (cir.getReturnValue() / Nexus.config.zoom));
    }
}
