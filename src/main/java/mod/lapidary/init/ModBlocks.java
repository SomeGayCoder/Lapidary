package mod.lapidary.init;

import java.util.HashMap;

import mod.lapidary.block.BlockDrainBlock;
import mod.lapidary.block.BlockGemSeed;
import mod.lapidary.entity.gem.GemRuby;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;

public class ModBlocks {
	public static final HashMap<Block, Item> ITEMS = new HashMap<Block, Item>();
	
	public static final BlockDrainBlock LIGHT_RED_DRAIN_BLOCK = new BlockDrainBlock("red", 0);
	public static final BlockDrainBlock BANDED_RED_DRAIN_BLOCK = new BlockDrainBlock("red", 1);
	public static final BlockDrainBlock DARK_RED_DRAIN_BLOCK = new BlockDrainBlock("red", 2);
	public static final BlockDrainBlock ERODED_RED_DRAIN_BLOCK = new BlockDrainBlock("red", 3);
	
	public static final BlockDrainBlock LIGHT_ORANGE_DRAIN_BLOCK = new BlockDrainBlock("orange", 0);
	public static final BlockDrainBlock BANDED_ORANGE_DRAIN_BLOCK = new BlockDrainBlock("orange", 1);
	public static final BlockDrainBlock DARK_ORANGE_DRAIN_BLOCK = new BlockDrainBlock("orange", 2);
	public static final BlockDrainBlock ERODED_ORANGE_DRAIN_BLOCK = new BlockDrainBlock("orange", 3);
	
	public static final BlockDrainBlock LIGHT_PURPLE_DRAIN_BLOCK = new BlockDrainBlock("purple", 0);
	public static final BlockDrainBlock BANDED_PURPLE_DRAIN_BLOCK = new BlockDrainBlock("purple", 1);
	public static final BlockDrainBlock DARK_PURPLE_DRAIN_BLOCK = new BlockDrainBlock("purple", 2);
	public static final BlockDrainBlock ERODED_PURPLE_DRAIN_BLOCK = new BlockDrainBlock("purple", 3);
	
	public static final BlockDrainBlock LIGHT_BLUE_DRAIN_BLOCK = new BlockDrainBlock("blue", 0);
	public static final BlockDrainBlock BANDED_BLUE_DRAIN_BLOCK = new BlockDrainBlock("blue", 1);
	public static final BlockDrainBlock DARK_BLUE_DRAIN_BLOCK = new BlockDrainBlock("blue", 2);
	public static final BlockDrainBlock ERODED_BLUE_DRAIN_BLOCK = new BlockDrainBlock("blue", 3);
	
	public static final BlockGemSeed RUBY_GEM_SEED = new BlockGemSeed(GemRuby.class, "ruby");
	
	public static void register(RegistryEvent.Register<Block> event) {
		ModBlocks.registerBlock(ModBlocks.LIGHT_RED_DRAIN_BLOCK, new ResourceLocation("lapidary:light_red_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.BANDED_RED_DRAIN_BLOCK, new ResourceLocation("lapidary:banded_red_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.DARK_RED_DRAIN_BLOCK, new ResourceLocation("lapidary:dark_red_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.ERODED_RED_DRAIN_BLOCK, new ResourceLocation("lapidary:eroded_red_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		
		ModBlocks.registerBlock(ModBlocks.LIGHT_ORANGE_DRAIN_BLOCK, new ResourceLocation("lapidary:light_orange_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.BANDED_ORANGE_DRAIN_BLOCK, new ResourceLocation("lapidary:banded_orange_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.DARK_ORANGE_DRAIN_BLOCK, new ResourceLocation("lapidary:dark_orange_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.ERODED_ORANGE_DRAIN_BLOCK, new ResourceLocation("lapidary:eroded_orange_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		
		ModBlocks.registerBlock(ModBlocks.LIGHT_PURPLE_DRAIN_BLOCK, new ResourceLocation("lapidary:light_purple_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.BANDED_PURPLE_DRAIN_BLOCK, new ResourceLocation("lapidary:banded_purple_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.DARK_PURPLE_DRAIN_BLOCK, new ResourceLocation("lapidary:dark_purple_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.ERODED_PURPLE_DRAIN_BLOCK, new ResourceLocation("lapidary:eroded_purple_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		
		ModBlocks.registerBlock(ModBlocks.LIGHT_BLUE_DRAIN_BLOCK, new ResourceLocation("lapidary:light_blue_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.BANDED_BLUE_DRAIN_BLOCK, new ResourceLocation("lapidary:banded_blue_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.DARK_BLUE_DRAIN_BLOCK, new ResourceLocation("lapidary:dark_blue_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		ModBlocks.registerBlock(ModBlocks.ERODED_BLUE_DRAIN_BLOCK, new ResourceLocation("lapidary:eroded_blue_drain_block"), event, CreativeTabs.BUILDING_BLOCKS);
		
		ModBlocks.registerBlock(ModBlocks.RUBY_GEM_SEED, new ResourceLocation("lapidary:ruby_gem_seed"), event, CreativeTabs.REDSTONE);
	}
	
	public static void registerBlock(Block block, ResourceLocation name, RegistryEvent.Register<Block> event, CreativeTabs tab) {
		event.getRegistry().register(block.setRegistryName(name).setCreativeTab(tab));
		ModBlocks.ITEMS.put(block, new ItemBlock(block).setRegistryName(name));
	}
}
