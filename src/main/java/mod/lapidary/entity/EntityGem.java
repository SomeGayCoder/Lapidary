package mod.lapidary.entity;

import java.util.UUID;

import com.google.common.base.Optional;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.INpc;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.items.wrapper.InvWrapper;

public class EntityGem extends EntityCreature implements INpc, IEntityOwnable, IInventoryChangedListener ,IRangedAttackMob, IEntityAdditionalSpawnData {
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
	protected static final DataParameter<Integer> STYLE_HAIR = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> STYLE_UNIFORM = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> STYLE_SKIN = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// Gemstone
	protected static final DataParameter<ItemStack> GEMSTONE_ITEM = EntityDataManager.<ItemStack>createKey(EntityGem.class, DataSerializers.ITEM_STACK);
	protected static final DataParameter<Integer> GEMSTONE_POSITION = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	protected static final DataParameter<Integer> GEMSTONE_CRACKING = EntityDataManager.<Integer>createKey(EntityGem.class, DataSerializers.VARINT);
	
	// Off-Color, Perfection, Cracked
	protected static final DataParameter<Boolean> OFF_COLOR = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	protected static final DataParameter<Boolean> PERFECT = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	protected static final DataParameter<Boolean> CRACKED = EntityDataManager.<Boolean>createKey(EntityGem.class, DataSerializers.BOOLEAN);
	
	public int maxCrackLimit;
	
	public InventoryBasic gemStorage;
	public InvWrapper gemStorageHandler;
	
	public int storageSlots;
	
	public EntityGem(World worldIn) {
		super(worldIn);
		this.initGemStorage();
		// TODO Fill out
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		// TODO Setters
		
	}

	@Override
	public void readSpawnData(ByteBuf additionalData) {
		// TODO Getters
		
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setSwingingArms(boolean swingingArms) {
		// TODO Auto-generated method stub
		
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
	
	public boolean isTamed() {
		return this.getOwnerId() != null;
	}

	@Override
	public UUID getOwnerId() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Entity getOwner() {
		// TODO Auto-generated method stub
		return null;
	}

}
