package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlagueMaceHandler {

    @SubscribeEvent
    public static void onPlagueMaceKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (player.getMainHandItem().is(GWItems.PLAGUE_MACE.get())) {
                LivingEntity victim = event.getEntity();
                boolean hasRats = ModList.get().isLoaded("rats");
                var ratsPlague = hasRats ? ForgeRegistries.MOB_EFFECTS.getValue(ResourceLocation.fromNamespaceAndPath("rats", "plague")) : null;

                if (victim.hasEffect(MobEffects.POISON) || (ratsPlague != null && victim.hasEffect(ratsPlague))) {
                    player.getFoodData().eat(2, 0.2F);
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.5f, 1.5f);
                    ((ServerLevel) player.level()).sendParticles(ParticleTypes.COMPOSTER, player.getX(), player.getY() + 1, player.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSummonedRatCombat(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof Player player && event.getEntity().getTags().contains("gw_summoned_rat")) {
            if (player.getMainHandItem().is(GWItems.PLAGUE_MACE.get())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onSummonedRatTargeting(LivingChangeTargetEvent event) {
        if (event.getEntity().getTags().contains("gw_summoned_rat") && event.getNewTarget() != null) {
            if (event.getNewTarget().getTags().contains("gw_summoned_rat")) {
                event.setCanceled(true);
            }
        }
    }
}
