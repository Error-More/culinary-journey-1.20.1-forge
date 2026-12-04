package top.bk.culinaryjourney.mixin.saturation_plus;

import com.kerbe.saturation_plus.network.SaturationOverlay;
import com.llamalad7.mixinextras.sugar.Local;
import fuzs.overflowingbars.client.handler.RowCountRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saturation 易用性扩展 : saturation_plus 提供了超过原版饱食度上限的功能, 但显示多余饱和度的方式<del>太丑了</del>.
 * <p>
 * 通过 Mixin Inject 注入 {@link SaturationOverlay#render(ForgeGui, GuiGraphics, float, int, int)} 的第一次 format, 即渲染<del>有点丑</del>的饱和度数值前.
 */
@Mixin(value = SaturationOverlay.class, remap = false)
public class MixinSaturationOverlay {

    /**
     * Mixin Inject 注入 {@link SaturationOverlay#render(ForgeGui, GuiGraphics, float, int, int)} 替换原本的饱和度显示为饱和条的层数.
     *
     * @see SaturationOverlay#render(ForgeGui, GuiGraphics, float, int, int)
     * @param gui         Forge GUI 实例
     * @param guiGraphics GUI 绘制上下文
     * @param partialTick 部分刻插值
     * @param width       窗口宽度
     * @param height      窗口高度
     * @param ci          注入回调, 成功执行则 {@code cancel()} 跳过原实现
     * @param x           窗口中点 x
     * @param y           窗口底部 y
     * @param saturation  饱和度
     */
    @Inject(method = "render",
            at = @At(value = "INVOKE",
                    target = "Ljava/text/DecimalFormat;format(D)Ljava/lang/String;"),
            cancellable = true)
    private static void render(ForgeGui gui, GuiGraphics guiGraphics,
                               float partialTick, int width, int height, CallbackInfo ci,
                               @Local(name = "x") int x,
                               @Local(name = "y") int y,
                               @Local(name = "saturation") float saturation) {
        // 确保前置 MOD 加载
        if (!ModList.get().isLoaded("overflowingbars")
                || !ModList.get().isLoaded("appleskin")) return;

        RowCountRenderer.drawBarRowCount(guiGraphics, x + 92, y - 38, (int) saturation, false, Minecraft.getInstance().font);
        ci.cancel();

    }

}
