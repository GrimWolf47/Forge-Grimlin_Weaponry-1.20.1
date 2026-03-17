package grim_zarall.grimlin_weaponry.loot;

import com.mojang.serialization.Codec;
import grim_zarall.grimlin_weaponry.GW;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, GW.MOD_ID);

    // Serializer for standard item drops (Templates, Strips, etc.)
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_ITEM =
            LOOT_MODIFIER_SERIALIZERS.register("add_item", AddItemModifier.CODEC);

    // Serializer for weapons found in chests (adds that random durability/damage)
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_DAMAGED_WEAPON =
            LOOT_MODIFIER_SERIALIZERS.register("add_damaged_weapon", AddDamagedWeaponModifier.CODEC);


    public static void register(IEventBus eventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}