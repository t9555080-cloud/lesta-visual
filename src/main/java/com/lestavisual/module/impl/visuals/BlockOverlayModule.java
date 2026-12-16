package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.WorldRenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class BlockOverlayModule extends Module {
    public BlockOverlayModule() {
        super("BlockOverlay", "Неоновая подсветка выбранного блока", Category.VISUALS, true);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = ((BlockHitResult) mc.crosshairTarget).getBlockPos();
        Theme theme = ThemeManager.getCurrent();
        int col = RenderUtil.withAlpha(RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0), 235);
        WorldRenderUtil.drawBoxOutline3D(context,
                pos.getX() - 0.002, pos.getY() - 0.002, pos.getZ() - 0.002,
                pos.getX() + 1.002, pos.getY() + 1.002, pos.getZ() + 1.002, col);
    }
}
