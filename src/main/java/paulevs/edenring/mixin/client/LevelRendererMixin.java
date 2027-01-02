package paulevs.edenring.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.items.BalloonMushroomBlockItem;
import paulevs.edenring.registries.EdenBlocks;

@Mixin(LevelExtractor.class)
public abstract class LevelRendererMixin {
    @Inject(method = "extractBlockOutline", at = @At("TAIL"))
    private void edenOutline(Camera camera, LevelRenderState state, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        if (client.player == null || !(client.hitResult instanceof BlockHitResult hit)
                || !(client.player.getMainHandItem().getItem() instanceof BalloonMushroomBlockItem)) return;
        var pos = hit.getBlockPos();
        if (!client.level.getBlockState(pos).canBeReplaced()) return;
        var shape = EdenBlocks.BALLOON_MUSHROOM_BLOCK.defaultBlockState().getShape(client.level, pos,
                CollisionContext.of(camera.entity()));
        state.blockOutlineRenderState = new BlockOutlineRenderState(pos, false, client.options.highContrastBlockOutline().get(),
                shape, state.blockOutlineRenderState == null ? java.util.List.of() : state.blockOutlineRenderState.customRenderers());
    }
}
