package dev.travelboy.firmacivport.common.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Sextant: a {@link AbstractNavItem} that reports latitude when used. The spyglass use animation methods are kept
 * from the original mod, but {@code use} never starts using the item, so they have no visible effect.
 */
public class SextantItem extends AbstractNavItem {
    public SextantItem(Properties pProperties) {
        super(pProperties);
    }

    /** How long the spyglass-style sighting can be held (the reading itself is given when use starts). */
    @Override
    public int getUseDuration(ItemStack pStack, LivingEntity pEntity) {
        return 1200;
    }

    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.SPYGLASS;
    }


    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) {
        this.stopUsing(pLivingEntity);
    }

    private void stopUsing(LivingEntity pUser) {
        pUser.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {

        pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.SPYGLASS_USE,
                SoundSource.NEUTRAL, 1F, 1);

        return super.use(pLevel, pPlayer, pHand, NavType.LAT);
    }

}
