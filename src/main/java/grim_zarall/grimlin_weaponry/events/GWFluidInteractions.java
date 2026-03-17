package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID)
public class GWFluidInteractions {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Level world = event.getLevel();
        Player player = event.getEntity();
        ItemStack itemstack = event.getItemStack();
        InteractionHand hand = event.getHand();

        if (itemstack.is(Items.GLASS_BOTTLE)) {
            BlockHitResult hitResult = (BlockHitResult) player.pick(5.0D, 1.0F, true);

            if (hitResult.getType() == HitResult.Type.BLOCK) {
                FluidState fluidState = world.getFluidState(hitResult.getBlockPos());

                if (fluidState.getType().isSame(GCFluids.SOURCE_ABYSSAL_ICHOR.get())) {

                    if (!world.isClientSide) {
                        if (world.random.nextFloat() < 0.005F) {
                            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);

                            itemstack.shrink(1);

                            player.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 200, 1));
                        } else {
                            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);

                            ItemStack filledBottle = new ItemStack(GCItems.ABYSSAL_ICHOR_BOTTLE.get());
                            player.setItemInHand(hand, ItemUtils.createFilledResult(itemstack, player, filledBottle));
                        }
                    }

                    event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(world.isClientSide));
                    event.setCanceled(true);
                }
            }
        }
    }
}