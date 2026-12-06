package dev.travelboy.firmacivport.client;

import com.alekiponi.alekiships.AlekiShips;

import com.alekiponi.alekiships.common.entity.compartment.EmptyCompartmentEntity;
import dev.travelboy.firmacivport.Firmaciv;
import dev.travelboy.firmacivport.client.screen.BarrelCompartmentScreen;
import dev.travelboy.firmacivport.client.screen.LargeVesselCompartmentScreen;
import dev.travelboy.firmacivport.common.item.AbstractNavItem;
import dev.travelboy.firmacivport.common.item.FirmacivItems;
import dev.travelboy.firmacivport.common.menu.FirmacivMenus;
import dev.travelboy.firmacivport.util.TFCWood;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;


import javax.annotation.Nullable;

/**
 * Client only mod bus setup, called from {@link Firmaciv} when running on the physical client.
 * Registers the screens for the barrel and large vessel compartment menus and the item model
 * properties that drive the barometer, compass and navigator's clock textures.
 */
public final class FirmacivClientEvents {

    public static void init(IEventBus bus) {

        bus.addListener(FirmacivClientEvents::clientSetup);
        bus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> {
            event.register(FirmacivMenus.BARREL_COMPARTMENT_MENU.get(), BarrelCompartmentScreen::new);
            event.register(FirmacivMenus.LARGE_VESSEL_COMPARTMENT_MENU.get(), LargeVesselCompartmentScreen::new);
        });
    }

    private static void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {

            ItemProperties.register(FirmacivItems.BAROMETER.get(), ResourceLocation.fromNamespaceAndPath(Firmaciv.MOD_ID, "altitude"),
                    new ClampedItemPropertyFunction() {

                        public float unclampedCall(ItemStack pStack, @Nullable ClientLevel pLevel,
                                @Nullable LivingEntity livingEntity, int p_174668_) {

                            Entity entity = livingEntity != null ? livingEntity : pStack.getEntityRepresentation();
                            if (entity == null) {
                                return 0.0F;
                            } else {
                                if (pLevel == null && entity.level() instanceof ClientLevel) {
                                    pLevel = (ClientLevel) entity.level();
                                }

                                if (pLevel == null) {
                                    return 0.0F;
                                } else {
                                    double height;
                                    // Height above the world bottom (y = -64) as a 0..1 fraction of the
                                    // level height. Non natural dimensions get a random needle.
                                    if (pLevel.dimensionType().natural()) {
                                        assert livingEntity != null;
                                        height = (entity.getY() + 64) / (pLevel.getHeight());
                                    } else {
                                        height = Math.random();
                                    }

                                    return (float) height;
                                }
                            }
                        }
                    });


            ItemProperties.register(FirmacivItems.FIRMACIV_COMPASS.get(),
                    ResourceLocation.fromNamespaceAndPath(Firmaciv.MOD_ID, "firmaciv_compass_direction"),
                    new ClampedItemPropertyFunction() {

                        public float unclampedCall(ItemStack pStack, @Nullable ClientLevel pLevel,
                                @Nullable LivingEntity livingEntity, int p_174668_) {


                            float rotation = 0;

                            Entity entity = livingEntity != null ? livingEntity : pStack.getEntityRepresentation();
                            if (entity == null) {
                                return 0.0F;
                            } else {
                                if (pLevel == null && entity.level() instanceof ClientLevel) {
                                    pLevel = (ClientLevel) entity.level();
                                }

                                if (pLevel == null) {
                                    return 0.0F;
                                } else {
                                    double direction;
                                    if (pLevel.dimensionType().natural()) {
                                        assert livingEntity != null;
                                        // When seated in an alekiships compartment, use the camera's yaw,
                                        // since the player's own rotation is tied to the seat.
                                        if (livingEntity instanceof Player && pLevel.isClientSide() && livingEntity.getVehicle() instanceof EmptyCompartmentEntity) {
                                            rotation = Minecraft.getInstance().getCameraEntity().getYRot();
                                        } else {
                                            rotation = entity.getYRot();
                                        }
                                        direction = ((Mth.wrapDegrees(-rotation) + 180) % 360) / 360;
                                    } else {
                                        direction = Math.random();
                                    }

                                    return (float) direction; //(2*3.1415926535f)
                                }
                            }
                        }
                    });


            ItemProperties.register(FirmacivItems.NAV_CLOCK.get(), ResourceLocation.fromNamespaceAndPath(Firmaciv.MOD_ID, "pm_time"),
                    new ClampedItemPropertyFunction() {
                        private double rotation;
                        private double rota;
                        private long lastUpdateTick;

                        public float unclampedCall(ItemStack stack, @Nullable ClientLevel clientLevel,
                                @Nullable LivingEntity livingEntity, int p_174668_) {
                            net.minecraft.world.entity.Entity entity = livingEntity != null ? livingEntity : stack.getEntityRepresentation();
                            if (entity == null) {
                                return 0.0F;
                            } else {
                                if (clientLevel == null && entity.level() instanceof ClientLevel) {
                                    clientLevel = (ClientLevel) entity.level();
                                }

                                // Local time offset: longitude (degrees, wrapped to 180) as a fraction of a day.
                                double longitude = Math.abs((AbstractNavItem.getNavLocation(
                                        entity.getEyePosition())[AbstractNavItem.NavSelection.LONGITUDE.ordinal()] % 180) / 180);

                                if (clientLevel == null) {
                                    return 0.0F;
                                } else {
                                    double time;
                                    if (clientLevel.dimensionType().natural()) {
                                        time = clientLevel.getTimeOfDay(1.0F);
                                        time += longitude;
                                        time %= 1.0F;
                                    } else {
                                        time = Math.random();
                                    }

                                    time = this.wobble(clientLevel, time);
                                    return (float) time;
                                }
                            }
                        }


                        // Same damped needle wobble as the vanilla clock item property.
                        private double wobble(Level level, double p_117905_) {
                            if (level.getGameTime() != this.lastUpdateTick) {
                                this.lastUpdateTick = level.getGameTime();
                                double d0 = p_117905_ - this.rotation;
                                d0 = Mth.positiveModulo(d0 + 0.5D, 1.0D) - 0.5D;
                                this.rota += d0 * 0.1D;
                                this.rota *= 0.9D;
                                this.rotation = Mth.positiveModulo(this.rotation + this.rota, 1.0D);
                            }

                            return this.rotation;
                        }
                    });
        });
    }

}
