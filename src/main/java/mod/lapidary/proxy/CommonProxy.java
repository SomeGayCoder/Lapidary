package mod.lapidary.proxy;

import mod.lapidary.init.Lapidary;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class CommonProxy {
	@SubscribeEvent
	public static void registerBlocks(RegistryEvent.Register<Block> event) {
		//ModBlocks.registerBlocks(event);
	}
	
	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event) {
		//ModBlocks.registerBlockItems(event);
		//ModItems.registerItems(event);
	}

	@SubscribeEvent
	public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
		//ModSounds.registerSounds(event);
	}

	@SubscribeEvent
	public static void registerEnchantments(RegistryEvent.Register<Enchantment> event) {
		//ModEnchantments.registerEnchantments(event);
	}

	@SubscribeEvent
	public static void registerBiomes(RegistryEvent.Register<Biome> event) {
		//ModBiomes.register(event);
	}

	@SubscribeEvent
	public static void changeConfigs(ConfigChangedEvent.OnConfigChangedEvent event) {
		if (event.getModID().equals(Lapidary.MODID)) {
			ConfigManager.sync(Lapidary.MODID, Config.Type.INSTANCE);
		}
	}
}
