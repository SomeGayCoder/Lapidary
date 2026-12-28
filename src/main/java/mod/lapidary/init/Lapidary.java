package mod.lapidary.init;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import mod.lapidary.proxy.CommonProxy;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = Lapidary.MODID, version = Lapidary.VERSION, acceptedMinecraftVersions = Lapidary.MCVERSION)
public class Lapidary {
	public static final String MODID = "lapidary";
	public static final String VERSION = "@version";
	public static final String MCVERSION = "@mcversion";
	
	//Gonna use this in the future I think? Probably need to mark dev tools
	//public static final boolean DEVELOPER = true;
	
	public static final Logger LOGGER = LogManager.getLogger(Lapidary.MODID);
	
	@SidedProxy(clientSide = "mod.lapidary.proxy.ClientProxy", serverSide = "mod.lapidary.proxy.ServerProxy")
	public static CommonProxy proxy;

	@Instance
	public static Lapidary instance;

	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		//ModWorldGen.register();
		//ModRecipes.register(null);
		//ModEntities.register(0);
		//ModMessages.register();
		Lapidary.proxy.preInit(event);
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		//ModHandles.register();
		//ModTileEntities.register();
		//ModEntities.register(1);
		//ModPotions.register();
		//ModOres.register();
		Lapidary.proxy.init(event);
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		//ModConfigs.register();
		Lapidary.proxy.postInit(event);
	}

	public static boolean isClient() {
		return Lapidary.proxy.isClient();
	}

	public static boolean isServer() {
		return Lapidary.proxy.isServer();
	}

	@Mod.EventBusSubscriber(modid = Lapidary.MODID)
	public static class RegistrationHandler {
		@SubscribeEvent
		public static void registerEnchants(RegistryEvent.Register<Enchantment> event) {
			//ModEnchants.register(event);
		}

		@SubscribeEvent
		public static void registerItems(RegistryEvent.Register<Item> event) {
			//ModItems.register(event);
		}

		@SubscribeEvent
		public static void registerBlocks(RegistryEvent.Register<Block> event) {
			ModBlocks.register(event);
		}

		@SubscribeEvent
		public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
			//ModSounds.register(event);
		}
	}
}