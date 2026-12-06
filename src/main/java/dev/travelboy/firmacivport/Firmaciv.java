package dev.travelboy.firmacivport;



import dev.travelboy.firmacivport.client.FirmacivClientEvents;
import dev.travelboy.firmacivport.common.block.FirmacivBlocks;
import dev.travelboy.firmacivport.common.blockentity.FirmacivBlockEntities;
import dev.travelboy.firmacivport.common.entity.FirmacivEntities;
import dev.travelboy.firmacivport.common.item.FirmacivItems;
import dev.travelboy.firmacivport.common.item.FirmacivTabs;
import dev.travelboy.firmacivport.common.menu.FirmacivMenus;
import dev.travelboy.firmacivport.events.config.FirmacivConfig;
import dev.travelboy.firmacivport.network.PacketHandler;
import dev.travelboy.firmacivport.util.FirmacivInteractionManager;
import dev.travelboy.firmacivport.util.TFCWood;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * NeoForge entry point for the Firma: Civilization port. The constructor registers every deferred register
 * (tabs, wind model serializer, items, blocks, block entities, entities, compartment serializers, menus) on the
 * mod event bus, loads the config and network payloads, and wires up client-only events on the physical client.
 * Common setup then registers the TFC boat interaction and the plank to boat frame and log to canoe mappings.
 */
@Mod(Firmaciv.MOD_ID)
public final class Firmaciv {
    public static final String MOD_ID = "firmacivport";

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public Firmaciv(IEventBus eventBus, ModContainer container) {

        FirmacivTabs.CREATIVE_MODE_TABS.register((eventBus));
        dev.travelboy.firmacivport.util.TFCWindModel.SERIALIZERS.register(eventBus);
        FirmacivItems.ITEMS.register(eventBus);
        FirmacivBlocks.BLOCKS.register(eventBus);
        FirmacivBlockEntities.BLOCK_ENTITIES.register(eventBus);
        FirmacivEntities.ENTITY_TYPES.register(eventBus);
        dev.travelboy.firmacivport.common.entity.FirmacivCompartments.SERIALIZERS.register(eventBus);
        eventBus.addListener(dev.travelboy.firmacivport.common.entity.FirmacivCompartments::registerCapabilities);
        FirmacivMenus.MENU_TYPES.register(eventBus);

        eventBus.addListener(this::setup);
        FirmacivConfig.init(container);
        eventBus.addListener(PacketHandler::init);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            FirmacivClientEvents.init(eventBus);
        }
    }

    private void setup(final FMLCommonSetupEvent event) {
        // Both calls fill plain, non thread safe maps, so they run on the main thread via enqueueWork.
        event.enqueueWork(() -> {
            FirmacivInteractionManager.init();
            TFCWood.registerFrames();


        });
    }
}