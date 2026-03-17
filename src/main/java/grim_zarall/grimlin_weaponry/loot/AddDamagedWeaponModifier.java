package grim_zarall.grimlin_weaponry.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AddDamagedWeaponModifier extends LootModifier {

    public static final Supplier<Codec<AddDamagedWeaponModifier>> CODEC = Suppliers.memoize(()
            -> RecordCodecBuilder.create(inst -> codecStart(inst).and(
            ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(m -> m.item)
    ).apply(inst, AddDamagedWeaponModifier::new)));

    private final Item item;

    public AddDamagedWeaponModifier(LootItemCondition[] conditionsIn, Item item) {
        super(conditionsIn);
        this.item = item;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // Forge already checked the conditions! Skip straight to logic.
        ItemStack weaponStack = new ItemStack(this.item);

        if (weaponStack.isDamageableItem()) {
            int maxDamage = weaponStack.getMaxDamage();
            float damagePercent = 0.10f + (context.getRandom().nextFloat() * 0.75f);
            weaponStack.setDamageValue((int) (maxDamage * damagePercent));
        }

        generatedLoot.add(weaponStack);
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}