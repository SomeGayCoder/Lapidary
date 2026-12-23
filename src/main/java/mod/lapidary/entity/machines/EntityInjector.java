package mod.lapidary.entity.machines;

import java.util.ArrayList;
import java.util.UUID;

import mod.lapidary.block.BlockGemSeed;
import mod.lapidary.entity.EntityMachine;
import mod.lapidary.entity.ai.EntityAIMachineFollowPlayer;
import mod.lapidary.entity.ai.EntityAIMoveGemToBlock;
import mod.lapidary.item.ItemInjectionMix;
import net.minecraft.block.Block;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityInjector extends EntityMachine {
	private static final DataParameter<Integer> COLOR = EntityDataManager.<Integer>createKey(EntityInjector.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> SEEDS = EntityDataManager.<Integer>createKey(EntityInjector.class, DataSerializers.VARINT);
	
	public ItemInjectionMix mix;
	
	public ArrayList<UUID> latestOwnerIDs = new ArrayList<UUID>();
	
	public EntityInjector(World world) {
		super(world);
		this.setSize(0.9F, 4.6F);
		this.tasks.addTask(1, new EntityAIMachineFollowPlayer(this, 0.6D));
		this.tasks.addTask(3, new EntityInjector.AIFindInjectionPoint(this, 0.6D));
		this.tasks.addTask(6, new EntityAILookIdle(this));
		this.dataManager.register(EntityInjector.COLOR, world.rand.nextInt(16));
		this.dataManager.register(EntityInjector.SEEDS, 0);
		this.isImmuneToFire = true;
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5D);
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
		this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(20.0D);
	}
	
	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setInteger("Color", this.getColor());
		compound.setInteger("Count", this.getSeedCount());
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < this.latestOwnerIDs.size(); ++i) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setUniqueId("OwnerID", this.latestOwnerIDs.get(i));
			list.appendTag(tag);
		}
		compound.setTag("LatestOwnerIDs", list);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		this.setColor(compound.getInteger("Color"));
		this.setSeedCount(compound.getInteger("Count"));
		this.latestOwnerIDs.clear();
		NBTTagList list = compound.getTagList("LatestOwnerIDs", 10);
		for (int i = 0; i < list.tagCount(); ++i) {
			this.latestOwnerIDs.add(list.getCompoundTagAt(i).getUniqueId("OwnerID"));
		}
	}
	
	@Override
	public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, IEntityLivingData livingdata) {
		livingdata = super.onInitialSpawn(difficulty, livingdata);
		this.setHealth(this.getMaxHealth());
		this.setColor(this.world.rand.nextInt(16));
		return livingdata;
	}
	
	@Override
	public boolean processInteract(EntityPlayer player, EnumHand hand) {
		if (!this.world.isRemote) {
			ItemStack stack = player.getHeldItem(hand);
			if (this.isEssence(stack)) {
				this.setSeedCount(this.getSeedCount() + 1);
				this.say(player, this.getName() + " can produce " + this.getSeedCount() + " gems.");
				this.latestOwnerIDs.add(player.getUniqueID());
				stack.shrink(1);
			}
		}
		return super.processInteract(player, hand);
	}
	
	@Override
	protected void updateEquipmentIfNeeded(EntityItem entity) {
		
	}

	public boolean canInject() {
		return this.getPlayerBeingFollowed() == null && this.getSeedCount() > 0;
	}

	public boolean isEssence(ItemStack stack) {
		return stack.getItem() instanceof ItemInjectionMix;
	}

	public UUID getLatestOwnerID(boolean remove) {
		if (this.latestOwnerIDs.isEmpty()) {
			return new UUID(0, 0);
		} else {
			UUID uuid = this.latestOwnerIDs.get(0);
			if (remove) {
				return this.latestOwnerIDs.remove(0);
			}
			return uuid;
		}
	}

	public UUID getLatestOwnerID() {
		return this.getLatestOwnerID(false);
	}

	public void setColor(int color) {
		this.dataManager.set(EntityInjector.COLOR, color);
	}

	public int getColor() {
		return this.dataManager.get(EntityInjector.COLOR);
	}

	public void setSeedCount(int count) {
		this.dataManager.set(EntityInjector.SEEDS, count);
	}

	public int getSeedCount() {
		return this.dataManager.get(EntityInjector.SEEDS);
	}
	
	@Override
	public boolean canDespawn() {
		return false;
	}
	
	public static class AIFindInjectionPoint extends EntityAIMoveGemToBlock {
		private final EntityInjector injector;
		private int delay = 0;
		private Block mixer;
		
		public AIFindInjectionPoint(EntityInjector injector, double speed) {
			super(injector, speed, 16);
			this.injector = injector;
			this.mixer = injector.mix.gem;
		}
		
		@Override
		public boolean shouldExecute() {
			if (this.injector.getPlayerBeingFollowed() == null && this.injector.getSeedCount() > 0) {
				if (this.delay > 100 + this.injector.getRNG().nextInt(100)) {
					if (super.shouldExecute()) {
						this.runDelay = 0;
						this.delay = 0;
						return true;
					}
					else {
						return false;
					}
				}
				else {
					++this.delay;
				}
			}
			return false;
		}
		
		@Override
		public boolean shouldContinueExecuting() {
			return super.shouldContinueExecuting() && !this.injector.getNavigator().noPath();
		}
		
		@Override
		public void startExecuting() {
			super.startExecuting();
		}
		
		@Override
		public void resetTask() {
			super.resetTask();
		}
		
		@Override
		public void updateTask() {
			super.updateTask();
			this.injector.getLookHelper().setLookPosition(this.destinationBlock.getX() + 0.5D, this.destinationBlock.getY() + 1, this.destinationBlock.getZ() + 0.5D, 10.0F, this.injector.getVerticalFaceSpeed());
			if (this.getIsAboveDestination()) {
				this.injector.world.playSound(null, this.injector.getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 1000.0F, 1.0F);
				this.injector.world.setBlockState(new BlockPos(this.destinationBlock.getX(), this.getRelativeY(this.injector.world, this.destinationBlock), this.destinationBlock.getZ()), mixer.getDefaultState());
				this.injector.setSeedCount(this.injector.getSeedCount() - 1);
			}
			else {
				this.injector.playSound(SoundEvents.BLOCK_IRON_DOOR_OPEN, 1.0F, 1.0F);
			}
		}
		
		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			return this.getRelativeY(world, pos) > 0;
		}
		
		public int getRelativeY(World world, BlockPos pos) {
			if (!world.isAirBlock(pos)) {
				int maxalt = pos.getY() - 4;
				for (int y = Math.max(maxalt - 48, 5); y < maxalt; ++y) {
					BlockPos check = new BlockPos(pos.getX(), y, pos.getZ());
					if (world.getBlockState(check).getBlock() == mixer) {
						y += 4;
						if (y > maxalt) {
							return -1;
						}
					}
					else {
						for (int j = -4; j <= 4; ++j) {
							for (int x = -1; x <= 1; ++x) {
								for (int z = -1; z <= 1; ++z) {
									if (world.getBlockState(check.add(x, j, z)).getBlock() == mixer) {
										return -1;
									}
								}
							}
						}
						boolean failed = false;
						if (!failed) {
							for (int x = -1; x <= 1; ++x) {
								Block block = world.getBlockState(check.add(x, 0, 0)).getBlock();
								if (block instanceof BlockGemSeed || block == Blocks.AIR) {
									failed = true;
									break;
								}
							}
							for (int j = -1; j <= 1; ++j) {
								Block block = world.getBlockState(check.add(0, j, 0)).getBlock();
								if (block instanceof BlockGemSeed || block == Blocks.AIR) {
									failed = true;
									break;
								}
							}
							for (int z = -1; z <= 1; ++z) {
								Block block = world.getBlockState(check.add(0, 0, z)).getBlock();
								if (block instanceof BlockGemSeed || block == Blocks.AIR) {
									failed = true;
									break;
								}
							}
							if (failed) {
								continue;
							}
						}
						boolean aired = false;
						if (!aired) {
							for (int i = 2; i <= 6; ++i) {
								if (world.isAirBlock(check.add(-i, 0, 0)) || world.isAirBlock(check.add( i, 0, 0))) {
									boolean canSeeUp = true;
									for (int j = 0; j <= 16; ++j) {
										if (!world.isAirBlock(check.add(-i, j, 0)) || !world.isAirBlock(check.add( i, j, 0))) {
											canSeeUp = false;
										}
										else if (!canSeeUp) {
											canSeeUp = true;
											break;
										}
									}
									aired = canSeeUp;
									if (aired) {
										break;
									}
								}
							}
						}
						if (!aired) {
							for (int i = 2; i <= 6; ++i) {
								if (world.isAirBlock(check.add(0, 0, -i)) || world.isAirBlock(check.add(0, 0,  i))) {
									boolean canSeeUp = true;
									for (int j = 0; j <= 16; ++j) {
										if (!world.isAirBlock(check.add(0, j, -i)) || !world.isAirBlock(check.add(0, j,  i))) {
											canSeeUp = false;
										}
										else if (!canSeeUp) {
											canSeeUp = true;
											break;
										}
									}
									aired = canSeeUp;
									if (aired) {
										break;
									}
								}
							}
						}
						if (!aired) {
							failed = true;
						}
						if (!failed) {
							return y;
						}
					}
				}
			}
			return -1;
		}
	}
}