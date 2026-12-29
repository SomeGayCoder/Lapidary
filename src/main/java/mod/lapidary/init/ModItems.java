package mod.lapidary.init;

import java.util.Iterator;

import mod.lapidary.item.ItemGemstone;
import mod.lapidary.item.ItemInjectionMix;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class ModItems {
	public static final ItemInjectionMix RUBY_MIX = new ItemInjectionMix(ModBlocks.RUBY_GEM_SEED, "ruby");
	
	public static final ItemGemstone RUBY_GEM = new ItemGemstone("ruby");
	
	public static void register(RegistryEvent.Register<Item> event) {
		ModItems.registerItem(RUBY_MIX, new ResourceLocation("lapidary:ruby_mix"), event, CreativeTabs.REDSTONE);
		
		ModItems.registerItem(RUBY_GEM, new ResourceLocation("lapidary:ruby_gem"), event, CreativeTabs.REDSTONE);
		
		Iterator<Block> blocks = ModBlocks.ITEMS.keySet().iterator();
		while (blocks.hasNext()) {
			ModItems.registerItem(ModBlocks.ITEMS.get(blocks.next()), null, event, CreativeTabs.BUILDING_BLOCKS);
		}
	}
	
	public static void registerItem(Item item, ResourceLocation name, RegistryEvent.Register<Item> event, CreativeTabs tab) {
		event.getRegistry().register(item.getRegistryName() == null ? item.setCreativeTab(tab).setRegistryName(name) : item.setCreativeTab(tab));
		if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
			ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
		}
	}
}
