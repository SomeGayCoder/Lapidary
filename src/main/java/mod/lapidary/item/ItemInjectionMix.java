package mod.lapidary.item;

import mod.lapidary.block.BlockGemSeed;
import net.minecraft.item.Item;

public class ItemInjectionMix extends Item {
	private final String gemName;
	public BlockGemSeed gem;
	
	public ItemInjectionMix(BlockGemSeed seed, String gem) {
		this.gem = seed;
		this.gemName = gem;
		this.setUnlocalizedName(this.gemName + "_mix");
	}
}