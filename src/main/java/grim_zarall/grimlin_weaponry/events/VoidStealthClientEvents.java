package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.TieredBowItem;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class VoidStealthClientEvents {

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        LivingEntity entity = event.getEntity();

        // Use synced potion effect and held item for 100% accuracy
        if (entity.hasEffect(MobEffects.INVISIBILITY)) {
            if (entity.getMainHandItem().getItem() instanceof TieredBowItem bow && bow.getTier() == GWTiers.VOID_ACRITE) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Player player = net.minecraft.client.Minecraft.getInstance().player;

        if (player != null && player.hasEffect(MobEffects.INVISIBILITY)) {
            if (player.getMainHandItem().getItem() instanceof TieredBowItem bow && bow.getTier() == GWTiers.VOID_ACRITE) {
                event.setCanceled(true);
            }
        }
    }
}