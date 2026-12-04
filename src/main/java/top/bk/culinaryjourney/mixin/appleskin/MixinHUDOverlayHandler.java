package top.bk.culinaryjourney.mixin.appleskin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squeek.appleskin.client.HUDOverlayHandler;

/**
 * Saturation 易用性扩展 : saturation_plus 提供了超过原版饱食度上限的功能, 但显示多余饱和度的方式<del>太丑了</del>.
 * <p>
 * 通过 Mixin ModifyVariable 修改 {@link HUDOverlayHandler#drawSaturationOverlay(float, float, Minecraft, GuiGraphics, int, int, float)} 中的局部变量 {@code modifiedSaturation} 为饱和度显示最大值取余, 实现循环显示饱和度.
 */
@Mixin(value = HUDOverlayHandler.class, remap = false)
public class MixinHUDOverlayHandler {

    /**
     * Mixin ModifyVariable 修改 {@link HUDOverlayHandler#drawSaturationOverlay(float, float, Minecraft, GuiGraphics, int, int, float)} 中的局部变量 {@code modifiedSaturation}.
     *
     * @param original         原赋值值
     * @param saturationGained 增加的饱和度
     * @param saturationLevel  饱和度
     */
    @ModifyVariable(method =
            "drawSaturationOverlay(FFLnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "STORE"),
            name = "modifiedSaturation")
    private static float modifiedSaturation(float original, float saturationGained, float saturationLevel) {
        // 确保前置 MOD 加载
        if (!ModList.get().isLoaded("overflowingbars")
                || !ModList.get().isLoaded("saturation_plus")) return original;

        if (saturationLevel + saturationGained <= 0.0F) return 0.0F;
        float saturation = (saturationLevel + saturationGained) % 20.0F;
        return Math.max(0.0F, Math.min(saturation <= 0.0F ? 20.0F : saturation, 20.0F));
    }

}
