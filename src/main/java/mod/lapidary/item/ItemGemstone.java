package mod.lapidary.item;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemGemstone extends Item {
	private final String gemName;
	public boolean cracked;
	
	public ItemGemstone(String name) {
		this(name, false);
	}
	
	public ItemGemstone(String name, boolean cracked) {
		this.setUnlocalizedName((cracked ? "cracked_" : "") + name + "_gem");
		this.setMaxStackSize(1);
		this.setMaxDamage(60);
		this.cracked = cracked;
		this.gemName = new TextComponentTranslation("entity.lapidary." + name + ".name").getUnformattedComponentText();
	}
	
	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
		try {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag.hasKey("name")) {
				String name = tag.getString("name");
				if (!name.isEmpty()) {
					tooltip.add(name);
				}
			}
			if (tag.hasKey("specificName")) {
				String name = tag.getString("specificName");
				if (!name.isEmpty()) {
					tooltip.add(name);
				}
			}
		} catch (NullPointerException e) {
			tooltip.add(this.gemName);
		}
	}
	
	/*public void setData(EntityGem host, ItemStack stack) {
		stack.setTagCompound(host.writeToNBT(new NBTTagCompound()));
		stack.getTagCompound().setString("name", host.getName());
	}*/

	public void clearData(ItemStack itemStackIn) {
		itemStackIn.setTagCompound(new NBTTagCompound());
	}
	
	@Override
	public boolean onEntityItemUpdate(EntityItem entity) {
		entity.isDead = false;
		entity.setEntityInvulnerable(true);
		entity.extinguish();
		if (entity.ticksExisted > 600) {
			entity.setNoDespawn();
		}
		/*if (!this.cracked && !entity.world.isRemote && entity.ticksExisted > 600) {
			ItemStack stack = entity.getItem();
			if (entity.getEntityWorld().getWorldTime() % 20 == 0 && stack.getItemDamage() > 0) {
				stack.setItemDamage(Math.max(stack.getItemDamage() - 2, 0));
			}
			if (stack.getItemDamage() == 0) {
				ItemGemstone gem = (ItemGemstone) stack.getItem();
				boolean spawned = gem.spawnGem(entity.world, null, entity.getPosition(), entity.getItem());
				if (spawned) {
					entity.setDead();
				}
			}
		} else if (this.cracked) {
			if (!entity.world.isRemote && entity.world.getBlockState(entity.getPosition()).getBlock() == ModBlocks.ROSE_TEARS) {
				ItemStack crackedGemStack = entity.getItem();
				ItemStack healedGemStack = new ItemStack(ModItems.GEM_TABLE.get(crackedGemStack.getItem()));
				healedGemStack.setTagCompound(crackedGemStack.getTagCompound());
				healedGemStack.setItemDamage(0);
				EntityItem healedGem = new EntityItem(entity.world, entity.posX, entity.posY, entity.posZ, healedGemStack);
				entity.world.spawnEntity(healedGem);
				entity.setDead();
			}
		}*/
		return false;
	}
	
	@Override
	public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
		if (worldIn.getWorldTime() % 20 == 0 && stack.getItemDamage() > 0) {
			stack.setItemDamage(Math.max(stack.getItemDamage() - 1 * (isSelected ? 2 : 1), 0));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean hasEffect(ItemStack stack) {
		if (stack.getTagCompound() != null) {
			NBTTagCompound tag = stack.getTagCompound();
			return tag.getBoolean("primary");
		}
		return false;
	}
}
