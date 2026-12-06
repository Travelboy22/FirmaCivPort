package dev.travelboy.firmacivport.common.item;

import dev.travelboy.firmacivport.common.entity.FirmacivEntities;
import com.alekiponi.alekiships.common.entity.CannonEntity;
import com.alekiponi.alekiships.common.item.CannonItem;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Cannon item. Extends alekiships {@link CannonItem} and only swaps the spawned entity for this mod's
 * {@code FIRMACIV_CANNON_ENTITY} type; placement logic stays in alekiships.
 */
public class FirmacivCannonItem extends CannonItem {

    public FirmacivCannonItem(Properties pProperties) {
        super(pProperties);
    }

    @Nullable
    @Override
    protected CannonEntity getCannon(Level level) {
        return FirmacivEntities.FIRMACIV_CANNON_ENTITY.get().create(level);
    }

}

