package nexus.mixin;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import nexus.Nexus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 1.21.11 builds the per-frame EntityRenderState once per entity in
 * EntityRenderer#updateRenderState(entity, state, tickProgress), and the world renderer later
 * reads state.outlineColor / state.hasOutline() straight off that object to decide whether (and
 * in what colour) to draw that entity through terrain. There's no isGlowing()/getTeamColorValue()
 * hook to patch anymore (that was the old pre-render-state technique) - we inject right after
 * vanilla's own outlineColor assignment and overwrite it when one of our ESP modules wants this
 * entity outlined.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityEspMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "updateRenderState", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/render/entity/state/EntityRenderState;outlineColor:I",
            shift = At.Shift.AFTER))
    private void nexus$esp(T entity, S state, float tickProgress, CallbackInfo ci) {
        if (Nexus.shouldOutline(entity)) state.outlineColor = Nexus.outlineColor(entity);
    }
}
