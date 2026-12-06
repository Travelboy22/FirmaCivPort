package dev.travelboy.firmacivport.util;

import com.alekiponi.alekiships.wind.*;
import com.alekiponi.alekiships.common.AlekiShipsRegistries;
import com.mojang.serialization.MapCodec;
import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * alekiships {@link WindModel} backed by TFC's climate wind, so sails respond to TFC weather. Registered in
 * alekiships' wind model serializer registry as {@code firmacivport:tfc} and assigned as the
 * {@code windModel} of the port's rowboat, sloop and paddled boat entities.
 */
public enum TFCWindModel implements WindModel {
    INSTANCE;
    public static final DeferredRegister<WindModelSerializer<?>> SERIALIZERS = DeferredRegister.create(AlekiShipsRegistries.WIND_MODEL_SERIALIZERS, "firmacivport");
    public static final DeferredHolder<WindModelSerializer<?>, WindModelSerializer<TFCWindModel>> TYPE = SERIALIZERS.register("tfc", () -> new WindModelSerializer<>() {
        public MapCodec<TFCWindModel> codec() { return MapCodec.unit(INSTANCE); }
        public StreamCodec<RegistryFriendlyByteBuf, TFCWindModel> streamCodec() { return StreamCodec.unit(INSTANCE); }
    });
    @Override public WindModelSerializer<?> getSerializer() { return TYPE.get(); }
    @Override public Wind getWind(Level level, double x, double y, double z) {
        // TFC returns a Vec2 whose x and y fields are the world x and z wind components.
        // Note: the angle here is atan2(z, x), while Wind.fromComponents in alekiships uses atan2(x, z).
        var wind = Climate.get(level).getWind(level, BlockPos.containing(x, y, z));
        // TFC's wind is a vector (x, z). Nifty Ships treats Wind.angle as a yaw, blowing toward (-sin a, cos a),
        // so the matching angle is atan2(-x, z).
        return Wind.of((float) Math.hypot(wind.x, wind.y), (float) Math.toDegrees(Math.atan2(-wind.x, wind.y)));
    }
}
