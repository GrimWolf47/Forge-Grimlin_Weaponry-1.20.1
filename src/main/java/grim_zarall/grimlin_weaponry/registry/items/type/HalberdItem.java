package grim_zarall.grimlin_weaponry.registry.items.type;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class HalberdItem extends SwordItem {

    public HalberdItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    // We keep the class clean and handle the complex physics/logic in the EventHandler
}