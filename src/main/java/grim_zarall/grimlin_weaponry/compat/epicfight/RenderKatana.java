package grim_zarall.grimlin_weaponry.compat.epicfight;

import com.google.gson.JsonElement;
import com.mojang.blaze3d.vertex.PoseStack;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class RenderKatana extends RenderItemBase {

    private static final Map<Item, ItemStack> SHEATH_CACHE = new HashMap<>();

    public RenderKatana(JsonElement jsonElement) {
        super(jsonElement);
    }

    private ItemStack getSheathForSword(ItemStack swordStack) {
        Item sword = swordStack.getItem();

        if (SHEATH_CACHE.containsKey(sword)) {
            return SHEATH_CACHE.get(sword);
        }

        ItemStack sheath;

        // Exclusively referencing GWItems
        if (sword == GWItems.STONE_KATANA.get()) {
            sheath = new ItemStack(GWItems.STONE_SHEATH.get());
        } else if (sword == GWItems.IRON_KATANA.get()) {
            sheath = new ItemStack(GWItems.IRON_SHEATH.get());
        } else if (sword == GWItems.GOLD_KATANA.get()) {
            sheath = new ItemStack(GWItems.GOLD_SHEATH.get());
        } else if (sword == GWItems.DIAMOND_KATANA.get()) {
            sheath = new ItemStack(GWItems.DIAMOND_SHEATH.get());
        } else if (sword == GWItems.NETHERITE_KATANA.get()) {
            sheath = new ItemStack(GWItems.NETHERITE_SHEATH.get());
        } else if (sword == GWItems.SANGUINITE_KATANA.get()) {
            sheath = new ItemStack(GWItems.SANGUINITE_SHEATH.get());
        } else if (sword == GWItems.VOID_ACRITE_KATANA.get()) {
            sheath = new ItemStack(GWItems.VOID_ACRITE_SHEATH.get());
        } else {
            sheath = new ItemStack(GWItems.UMBRAL_SHEATH.get());
        }

        SHEATH_CACHE.put(sword, sheath);
        return sheath;
    }

    @Override
    public void renderItemInHand(ItemStack stack, LivingEntityPatch<?> entitypatch, InteractionHand hand, OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack, int packedLight, float partialTicks) {

        OpenMatrix4f modelMatrix = this.getCorrectionMatrix(entitypatch, InteractionHand.MAIN_HAND, poses);
        poseStack.pushPose();
        MathUtils.mulStack(poseStack, modelMatrix);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, (Level)null, 0);
        poseStack.popPose();

        ItemStack sheathStack = getSheathForSword(stack);

        modelMatrix = this.getCorrectionMatrix(entitypatch, InteractionHand.OFF_HAND, poses);
        poseStack.pushPose();
        MathUtils.mulStack(poseStack, modelMatrix);
        Minecraft.getInstance().getItemRenderer().renderStatic(sheathStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, (Level)null, 0);
        poseStack.popPose();
    }
}