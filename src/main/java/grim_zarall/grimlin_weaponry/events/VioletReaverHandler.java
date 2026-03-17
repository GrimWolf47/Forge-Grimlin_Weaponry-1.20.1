package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.unique_items.VioletDagger;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VioletReaverHandler {

    @SubscribeEvent
    public static void onVioletReaverCombat(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getSource().getEntity() instanceof Player player))
            return;

        if (VioletDagger.isDualWielding(player)) {
            LivingEntity target = event.getEntity();
            ServerLevel level = (ServerLevel) player.level();
            long currentTime = level.getGameTime();

            if (target.getHealth() / target.getMaxHealth() <= 0.3F) {
                event.setAmount(event.getAmount() * 1.35F);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + 1, target.getZ(), 3, 0.1, 0.1, 0.1, 0.05);
            }

            int stacks = target.getPersistentData().getInt("gw_violet_rent");
            long lastHit = target.getPersistentData().getLong("gw_last_violet_hit");

            if (currentTime - lastHit > 30) stacks = 0;

            if (stacks < 4) {
                target.getPersistentData().putInt("gw_violet_rent", stacks + 1);
                target.getPersistentData().putLong("gw_last_violet_hit", currentTime);
                level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1, target.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
            } else {
                float bonus = 4.0f + (player.getRandom().nextFloat() * 2.0f);
                event.setAmount(event.getAmount() + bonus);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, true, false));
                target.getPersistentData().putInt("gw_violet_rent", 0);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.5F, 2.0F);
                level.sendParticles(ParticleTypes.DRAGON_BREATH, target.getX(), target.getY() + 1, target.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }
}
