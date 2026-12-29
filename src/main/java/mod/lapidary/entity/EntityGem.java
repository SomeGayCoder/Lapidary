package mod.lapidary.entity;

import java.util.UUID;

import com.google.common.base.Optional;

import io.netty.buffer.ByteBuf;
import mod.lapidary.init.ModGems;
import mod.lapidary.injection.GemSpawnData;
import mod.lapidary.item.ItemGemstone;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.INpc;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.wrapper.InvWrapper;

public class EntityGem extends EntityCreature implements INpc, IEntityOwnable, IInventoryChangedListener ,IRangedAttackMob, IEntityAdditionalSpawnData {
	protected static final DataParameter<Boolean> SWINGING_ARMS = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	protected static final DataParameter<Integer> GEM_ALIGNMENT = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// UUIDs
	protected static final DataParameter<Optional<UUID>> GEM_UUID = EntityDataManager.<Optional<UUID>>createKey(EntityGem.class, DataSerializers.OPTIONAL_UNIQUE_ID);
	protected static final DataParameter<Optional<UUID>> FACTION_UUID = EntityDataManager.<Optional<UUID>>createKey(EntityGem.class, DataSerializers.OPTIONAL_UNIQUE_ID);
	protected static final DataParameter<Optional<UUID>> OWNER_UUID = EntityDataManager.<Optional<UUID>>createKey(EntityGem.class, DataSerializers.OPTIONAL_UNIQUE_ID);
	
	// Coloring
	protected static final DataParameter<Integer> COLOR_INSIGNIA = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> COLOR_OUTFIT = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> COLOR_HAIR = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> COLOR_SKIN = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// Styling
	protected static final DataParameter<Integer> STYLE_OUTFIT = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> STYLE_HAIR = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// Gemstone
	protected static final DataParameter<Integer> GEMSTONE_POSITION = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> GEMSTONE_CRACKING = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// Off-Color, Perfection, Cracked
	protected static final DataParameter<Boolean> OFF_COLOR = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	protected static final DataParameter<Boolean> PERFECT = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	protected static final DataParameter<Boolean> CRACKED = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	
	// Most gems have a crack counter of 100-ish. Some gems take less or more to crack.
	public int maxCrackLimit;
	
	public float gemHeight = this.height;
	public float gemWidth = this.width;
	
	public InventoryBasic gemStorage;
	public InvWrapper gemStorageHandler;
	
	public int storageSlots;
	
	private UUID leader = null;
	
	public ItemGemstone gemstone;
	
	// Display if the gem is controlled by White (coming later)
	//public ItemGemstone whiteGem;
	
	// Display if the gem is cracked (coming later)
	//public ItemGemstone crackedGem;
	
	public int nativeColor = 12;
	
	public EntityGem(World worldIn) {
		super(worldIn);
		this.initGemStorage();
		
		this.dataManager.register(EntityGem.SWINGING_ARMS, false);
		this.dataManager.register(EntityGem.GEM_ALIGNMENT, 0);
		
		this.dataManager.register(EntityGem.GEM_UUID, Optional.absent());
		this.dataManager.register(EntityGem.FACTION_UUID, Optional.absent());
		this.dataManager.register(EntityGem.OWNER_UUID, Optional.absent());
		
		this.dataManager.register(EntityGem.COLOR_INSIGNIA, 0);
		this.dataManager.register(EntityGem.COLOR_OUTFIT, 0);
		this.dataManager.register(EntityGem.COLOR_HAIR, 0);
		this.dataManager.register(EntityGem.COLOR_SKIN, 0);
		
		this.dataManager.register(EntityGem.STYLE_OUTFIT, 0);
		this.dataManager.register(EntityGem.STYLE_HAIR, 0);
		
		this.dataManager.register(EntityGem.GEMSTONE_POSITION, 0);
		this.dataManager.register(EntityGem.GEMSTONE_CRACKING, 0);
		
		this.dataManager.register(EntityGem.OFF_COLOR, false);
		this.dataManager.register(EntityGem.PERFECT, false);
		this.dataManager.register(EntityGem.CRACKED, false);
		this.setAlwaysRenderNameTag(true);
	}
	
	@Override
	public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, IEntityLivingData data) {
		this.setGemUniqueID(UUID.randomUUID());
		if (data instanceof GemSpawnData) {
			GemSpawnData gemSpawnData = (GemSpawnData) data;
			this.setFactionUniqueID(gemSpawnData.getOwner());
			this.setGemAlignment(ModGems.ALIGNED_WITH_PLAYERS);
			this.setInsigniaColor(gemSpawnData.getColor());
			this.setOffColor(gemSpawnData.isDefective());
			this.setPerfect(gemSpawnData.isPerfective());
		}
		this.setGemPosition(this.rand.nextInt(20));
		this.setOutfitStyle(this.generateOutfitStyle());
		this.setHairStyle(this.generateHairStyle());
		this.setSkinColor(this.generateSkinColor());
		this.setHairColor(this.generateHairColor());
		this.setOutfitColor(this.nativeColor);
		//this.setVocalOctave(this.generateVocalOctave());
		this.setHealth(this.getMaxHealth());
		this.stepHeight = Math.min(0.5F, this.height / 2);
		return data;
	}
	
	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		
		compound.setInteger("GemAlignment", this.getGemAlignment());
		
		if (this.getGemUniqueID() != null) {
			compound.setString("GemUniqueID", this.getGemUniqueID().toString());
		}
		if (this.getLeader() != null) {
			compound.setString("GemLeaderID", this.getLeader().toString());
		}
		
		compound.setInteger("InsigniaColor", this.getInsigniaColor());
		compound.setInteger("OutfitColor", this.getOutfitColor());
		compound.setInteger("HairColor", this.getHairColor());
		compound.setInteger("SkinColor", this.getSkinColor());
		
		compound.setInteger("OutfitStyle", this.getOutfitStyle());
		compound.setInteger("HairStyle", this.getHairStyle());
		
		compound.setInteger("GemPosition", this.getGemPosition());
		compound.setInteger("GemCracking", this.getGemCrack());
		
		compound.setBoolean("OffColor", this.getOffColor());
		compound.setBoolean("Pefect", this.getPerfect());
		compound.setBoolean("Cracked", this.getCracked());
		
		this.createInventory();
		NBTTagList inventory = compound.getTagList("Inventory", 10);
		for (int i = 0; i < inventory.tagCount(); ++i) {
			NBTTagCompound tag = inventory.getCompoundTagAt(i);
			int s = tag.getByte("Slot") & 255;
			if (s >= 0 && s < this.gemStorage.getSizeInventory()) {
				this.gemStorage.setInventorySlotContents(s, new ItemStack(tag));
			}
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		
		this.setGemAlignment(compound.getInteger("GemAlignment"));
		
		if (compound.hasKey("GemUniqueID")) {
			this.setGemUniqueID(UUID.fromString(compound.getString("GemUniqueID")));
		}
		if (compound.hasKey("GemLeaderID")) {
			this.setLeader(UUID.fromString(compound.getString("GemLeaderID")));
		}
		
		
	}
	
	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeFloat(this.width);
		buffer.writeFloat(this.height);
	}
	
	@Override
	public void readSpawnData(ByteBuf buffer) {
		this.setSize(buffer.readFloat(), buffer.readFloat());
	}
	
	@Override
	public void onLivingUpdate() {
		this.updateArmSwingProgress();
		super.onLivingUpdate();
	}
	
	@Override
	protected boolean processInteract(EntityPlayer player, EnumHand hand) {
		if (!this.world.isRemote) {
			ItemStack stack = player.getHeldItem(hand);
			if (stack.isEmpty()) {
				if (player.isSneaking()) {
					if (this.isOwnedBy(player)) {
						if (this.leader.equals(this.getOwnerId())) {
							this.setLeader((UUID) null);
							player.sendMessage(new TextComponentTranslation("command.lapidary.not_following"));
						} else {
							this.setLeader(player);
							player.sendMessage(new TextComponentTranslation("command.lapidary.following"));
						}
					} else if (this.getGemAlignment() == 0) {
						player.sendMessage(new TextComponentTranslation("command.lapidary.now_owned"));
						this.setOwnerId(player.getUniqueID());
						this.setLeader(player);
						this.setGemAlignment(1);
					} else {
						player.sendMessage(new TextComponentTranslation("command.lapidary.cant_own"));
					}
				} else {
					this.openGUI(player);
				}
			}
		}
		return super.processInteract(player, hand);
	}
	
	/*
	 * Attacking
	 */
	
	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
	}
	
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return this.isEntityInvulnerable(source) ? false : super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean attackEntityAsMob(Entity entity) {
		double damage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
		int knockback = 0;
		if (entity instanceof EntityLivingBase) {
			damage += EnchantmentHelper.getModifierForCreature(this.getHeldItemMainhand(), ((EntityLivingBase) entity).getCreatureAttribute());
			knockback += EnchantmentHelper.getKnockbackModifier(this);
		}
		boolean causingDamage = entity.attackEntityFrom(DamageSource.causeMobDamage(this), (float) damage);
		if (causingDamage) {
			if (knockback > 0 && entity instanceof EntityLivingBase) {
				((EntityLivingBase) entity).knockBack(this, knockback * 0.5F, MathHelper.sin(this.rotationYaw * 0.017453292F), -MathHelper.cos(this.rotationYaw * 0.017453292F));
				this.motionX *= 0.6D;
				this.motionZ *= 0.6D;
			}
			int fire = EnchantmentHelper.getFireAspectModifier(this);
			if (fire > 0) {
				entity.setFire(fire * 4);
			}
			if (entity instanceof EntityPlayer) {
				EntityPlayer player = (EntityPlayer) entity;
				ItemStack mainStack = this.getHeldItemMainhand();
				ItemStack offStack = player.isHandActive() ? player.getActiveItemStack() : ItemStack.EMPTY;
				if (!mainStack.isEmpty() && !offStack.isEmpty() && mainStack.getItem().canDisableShield(mainStack, offStack, player, this) && offStack.getItem().isShield(offStack, player)) {
					float modifier = 0.25F + EnchantmentHelper.getEfficiencyModifier(this) * 0.05F;
					if (this.rand.nextFloat() < modifier) {
						player.getCooldownTracker().setCooldown(offStack.getItem(), 100);
						this.world.setEntityState(player, (byte) 30);
					}
				}
			}
			this.applyEnchantments(this, entity);
		}
		return causingDamage;
	}
	
	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
		EntityTippedArrow arrow = new EntityTippedArrow(this.world, this);
		double distanceFromTargetX = target.posX - this.posX;
		double distanceFromTargetY = target.getEntityBoundingBox().minY + target.height - arrow.posY;
		double distanceFromTargetZ = target.posZ - this.posZ;
		double distanceFromTargetS = MathHelper.sqrt(distanceFromTargetX * distanceFromTargetX + distanceFromTargetY * distanceFromTargetY);
		arrow.shoot(distanceFromTargetX, distanceFromTargetY + distanceFromTargetS * 0.20000000298023224D, distanceFromTargetZ, 1.6F, 0.0F);
		arrow.setDamage(distanceFactor * 2.0D + this.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue() + this.rand.nextGaussian() * 0.25D);
		int power = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.POWER, this);
		int punch = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.PUNCH, this);
		boolean flame = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.FLAME, this) > 0;
		if (power > 0) {
			arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
		}
		if (punch > 0) {
			arrow.setKnockbackStrength(punch);
		}
		if (flame) {
			arrow.setFire(100);
		}
		ItemStack itemstack = this.getHeldItem(EnumHand.OFF_HAND);
		if (itemstack.getItem() == Items.TIPPED_ARROW) {
			arrow.setPotionEffect(itemstack);
		}
		this.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
		this.world.spawnEntity(arrow);
	}
	
	/*
	 * Storage
	 */
	
	private void createInventory() {
		InventoryBasic inventory = this.gemStorage;
		this.gemStorage = new InventoryBasic("inventory", false, this.getMaxInventorySlots());
		if (inventory != null) {
			inventory.removeInventoryChangeListener(this);
			for (int i = 0; i < this.gemStorage.getSizeInventory(); ++i) {
				ItemStack stack = inventory.getStackInSlot(i);
				this.gemStorage.setInventorySlotContents(i, stack.copy());
			}
		}
		this.gemStorage.addInventoryChangeListener(this);
		this.gemStorageHandler = new InvWrapper(this.gemStorage);
	}
	
	public int getMaxInventorySlots() {
		return this.storageSlots;
	}

	@Override
	public void onInventoryChanged(IInventory invBasic) {
		ItemStack firstItem = this.gemStorage.getStackInSlot(0);
		this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, firstItem);
	}
	
	public InventoryBasic getInventory() {
		return this.gemStorage;
	}
	
	private void initGemStorage() {
		InventoryBasic gemstorage = this.gemStorage;
		this.gemStorage = new InventoryBasic("gemStorage", false, this.storageSlots);
		if (gemstorage != null) {
			gemstorage.removeInventoryChangeListener(this);
			for (int i = 0; i < this.gemStorage.getSizeInventory(); ++i) {
				ItemStack itemstack = gemstorage.getStackInSlot(i);
				this.gemStorage.setInventorySlotContents(i, itemstack.copy());
			}
		}
		this.gemStorage.addInventoryChangeListener(this);
		this.gemStorageHandler = new InvWrapper(this.gemStorage);
		this.setCanPickUpLoot(this.isTamed());
	}
	
	public void openGUI(EntityPlayer playerEntity) {
		if (!this.world.isRemote && this.isTamed()) {
			this.gemStorage.setCustomName(this.getName());
			playerEntity.displayGUIChest(this.gemStorage);
		}
	}
	
	/*
	 * Setting and Getting
	 */
	
	@SideOnly(Side.CLIENT)
	public boolean isSwingingArms() {
		return this.dataManager.get(EntityGem.SWINGING_ARMS);
	}
	@Override
	public void setSwingingArms(boolean swingingArms) {
		this.dataManager.set(EntityGem.SWINGING_ARMS, swingingArms);
	}
	
	public void setGemUniqueID(UUID id) {
		this.dataManager.set(EntityGem.GEM_UUID, Optional.<UUID>fromNullable(id));
	}
	
	public UUID getGemUniqueID() {
		return this.dataManager.get(EntityGem.GEM_UUID).orNull();
	}
	
	public void setFactionUniqueID(UUID id) {
		this.dataManager.set(EntityGem.FACTION_UUID, Optional.<UUID>fromNullable(id));
	}
	
	public UUID getFactionUniqueID() {
		return this.dataManager.get(EntityGem.FACTION_UUID).orNull();
	}
	
	public boolean isTamed() {
		return this.getOwnerId() != null;
	}
	
	public boolean isOwnedBy(EntityPlayer player) {
		return this.isOwnedBy(player.getUniqueID());
	}
	
	public boolean isOwnedBy(EntityGem gem) {
		return this.isOwnedBy(gem.getGemUniqueID());
	}
	
	public boolean isOwnedBy(UUID id) {
		return false;
	}
	
	public void setOwnerId(UUID ownerId) {
		this.dataManager.set(EntityGem.OWNER_UUID, Optional.fromNullable(ownerId));
	}

	public void setOwnerId(String ownerId) {
		this.dataManager.set(EntityGem.OWNER_UUID, Optional.fromNullable(UUID.fromString(ownerId)));
	}

	@Override
	public UUID getOwnerId() {
		return this.dataManager.get(EntityGem.OWNER_UUID).orNull();
	}

	@Override
	public EntityPlayer getOwner() {
		EntityPlayer owner = null;
		double distance = Double.MAX_VALUE;
		for (EntityPlayer playerIn : this.world.playerEntities) {
			if (EntityPlayer.getUUID(playerIn.getGameProfile()).equals(this.getOwnerId())) {
				if (this.getDistanceSq(playerIn.getPosition()) <= distance) {
					distance = this.getDistanceSq(playerIn.getPosition());
					owner = playerIn;
				}
			}
		}
		return owner;
	}
	
	public UUID getLeader() {
		return this.leader;
	}

	public EntityPlayer getLeaderEntity() {
		try {
			return this.world.getPlayerEntityByUUID(this.leader);
		} catch (Exception e) {
			return null;
		}
	}

	public void setLeader(EntityLivingBase entity) {
		try {
			EntityPlayer player = (EntityPlayer) entity;
			if (this.leader != null && !this.leader.equals(EntityPlayer.getUUID(player.getGameProfile()))) {
				EntityPlayer oldLeader = this.world.getPlayerEntityByUUID(this.leader);
				oldLeader.sendMessage(new TextComponentTranslation("command.lapidary.following_someone_else", this.getName(), player.getName()));
			}
			this.leader = EntityPlayer.getUUID(player.getGameProfile());
		} catch (Exception e) {
			this.leader = null;
		}
	}

	public void setLeader(UUID newLeader) {
		this.leader = newLeader;
	}

	public void resetLeader() {
		this.leader = null;
	}
	
	public void setGemAlignment(int alignment) {
		this.dataManager.set(EntityGem.GEM_ALIGNMENT, alignment);
	}
	
	public int getGemAlignment() {
		return this.dataManager.get(EntityGem.GEM_ALIGNMENT);
	}
	
	// Colors
	
	public int getInsigniaColor() {
		return this.dataManager.get(EntityGem.COLOR_INSIGNIA);
	}
	
	public void setInsigniaColor(int color) {
		this.dataManager.set(EntityGem.COLOR_INSIGNIA, color);
	}
	
	public int getOutfitColor() {
		return this.dataManager.get(EntityGem.COLOR_OUTFIT);
	}
	
	public void setOutfitColor(int color) {
		this.dataManager.set(EntityGem.COLOR_OUTFIT, color);
	}
	
	public int getHairColor() {
		return this.dataManager.get(EntityGem.COLOR_HAIR);
	}
	
	public void setHairColor(int color) {
		this.dataManager.set(EntityGem.COLOR_HAIR, color);
	}
	
	public int getSkinColor() {
		return this.dataManager.get(EntityGem.COLOR_SKIN);
	}
	
	public void setSkinColor(int color) {
		this.dataManager.set(EntityGem.COLOR_SKIN, color);
	}
	
	// Styles
	public int getOutfitStyle() {
		return this.dataManager.get(EntityGem.STYLE_OUTFIT);
	}
	
	public void setOutfitStyle(int style) {
		this.dataManager.set(EntityGem.STYLE_OUTFIT, style);
	}
	
	public int getHairStyle() {
		return this.dataManager.get(EntityGem.STYLE_HAIR);
	}
	
	public void setHairStyle(int style) {
		this.dataManager.set(EntityGem.STYLE_HAIR, style);
	}
	
	// Gemstone Data
	public int getGemPosition() {
		return this.dataManager.get(EntityGem.GEMSTONE_POSITION);
	}
	
	public void setGemPosition(int gemPosition) {
		this.dataManager.set(EntityGem.GEMSTONE_POSITION, gemPosition);
	}
	
	public int getGemCrack() {
		return this.dataManager.get(EntityGem.GEMSTONE_CRACKING);
	}
	
	public void setGemCrack(int crack) {
		this.dataManager.set(EntityGem.GEMSTONE_CRACKING, crack);
	}
	
	// Defective, Perfect, Cracked
	
	public boolean getOffColor() {
		return this.dataManager.get(EntityGem.OFF_COLOR);
	}
	
	public void setOffColor(boolean defective) {
		this.dataManager.set(EntityGem.OFF_COLOR, defective);
	}
	
	public boolean getPerfect() {
		return this.dataManager.get(EntityGem.PERFECT);
	}
	
	public void setPerfect(boolean perfect) {
		this.dataManager.set(EntityGem.PERFECT, perfect);
	}
	
	public boolean getCracked() {
		return this.dataManager.get(EntityGem.CRACKED);
	}
	
	public void setCracked(boolean cracked) {
		this.dataManager.set(EntityGem.CRACKED, cracked);
	}
	
	/*
	 * Generators
	 */

	protected int generateHairColor() {
		return 0;
	}
	
	protected int generateSkinColor() {
		return 0;
	}
	
	protected int generateOutfitStyle() {
		return 0;
	}
	
	protected int generateHairStyle() {
		return 0;
	}
	
	/*
	 * Sounds
	 */
	
	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_HOSTILE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_HOSTILE_DEATH;
	}

	@Override
	protected SoundEvent getFallSound(int height) {
		return height > 4 ? SoundEvents.ENTITY_HOSTILE_BIG_FALL : SoundEvents.ENTITY_HOSTILE_SMALL_FALL;
	}

	@Override
	protected SoundEvent getSwimSound() {
		return SoundEvents.ENTITY_HOSTILE_SWIM;
	}

	@Override
	protected SoundEvent getSplashSound() {
		return SoundEvents.ENTITY_HOSTILE_SPLASH;
	}

	@Override
	public SoundCategory getSoundCategory() {
		return SoundCategory.PLAYERS;
	}

}
