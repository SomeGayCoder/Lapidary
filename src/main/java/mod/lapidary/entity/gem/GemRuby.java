package mod.lapidary.entity.gem;

import mod.lapidary.entity.EntityGem;
import mod.lapidary.init.ModItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

public class GemRuby extends EntityGem {

	public GemRuby(World worldIn) {
		super(worldIn);
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(80.0D);
		this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4D);
		this.gemstone = ModItems.RUBY_GEM;
	}

}