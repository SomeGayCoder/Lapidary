package mod.lapidary.init;

import java.util.HashMap;

import mod.lapidary.entity.EntityGem;
import net.minecraft.util.ResourceLocation;

public class ModGems {
	public static final HashMap<ResourceLocation, Class<? extends EntityGem>> REGISTRY = new HashMap<ResourceLocation, Class<? extends EntityGem>>();
	public static final HashMap<Class<? extends EntityGem>, ResourceLocation> REGISTRY_REVERSE = new HashMap<Class<? extends EntityGem>, ResourceLocation>();
	
	public static final int GEMSTONE_FOREHEAD = 0;
	public static final int GEMSTONE_BACK_OF_HEAD = 1;
	public static final int GEMSTONE_RIGHT_EYE = 2;
	public static final int GEMSTONE_LEFT_EYE = 3;
	public static final int GEMSTONE_RIGHT_CHEEK = 4;
	public static final int GEMSTONE_LEFT_CHEEK = 5;
	public static final int GEMSTONE_NOSE = 6;
	public static final int GEMSTONE_THROAT = 7;
	public static final int GEMSTONE_CHEST = 8;
	public static final int GEMSTONE_RIGHT_PEC = 9;
	public static final int GEMSTONE_LEFT_PEC = 10;
	public static final int GEMSTONE_RIGHT_SHOULDER = 11;
	public static final int GEMSTONE_LEFT_SHOULDER = 12;
	public static final int GEMSTONE_RIGHT_ARM = 13;
	public static final int GEMSTONE_LEFT_ARM = 14;
	public static final int GEMSTONE_RIGHT_FOREARM = 15;
	public static final int GEMSTONE_LEFT_FOREARM = 16;
	public static final int GEMSTONE_RIGHT_HAND = 17;
	public static final int GEMSTONE_LEFT_HAND = 18;
	public static final int GEMSTONE_BACK = 19;
	public static final int GEMSTONE_NAVAL = 20;
	public static final int GEMSTONE_RIGHT_THIGH = 21;
	public static final int GEMSTONE_LEFT_THIGH = 22;
	public static final int GEMSTONE_RIGHT_KNEE = 23;
	public static final int GEMSTONE_LEFT_KNEE = 24;
	public static final int GEMSTONE_RIGHT_FOOT = 25;
	public static final int GEMSTONE_LEFT_FOOT = 26;
	
	public static final int ALIGNED_WITH_NOBODY = 0;
	public static final int ALIGNED_WITH_PLAYERS = 1;
	public static final int ALIGNED_WITH_DIAMONDS = 2;
	public static final int ALIGNED_WITH_REBELS = 3;
	public static final int ALIGNED_WITH_SELF = 4;
	
	public static void registerGemEntity(ResourceLocation loc, Class<? extends EntityGem> entity) {
		if (!ModGems.REGISTRY.containsKey(loc)) {
			ModGems.REGISTRY.put(loc, entity);
			ModGems.REGISTRY_REVERSE.put(entity, loc);
		} else {
			Lapidary.LOGGER.warn("Gem '{}' already exists! Skipping!", loc.toString());
			Lapidary.LOGGER.warn("Report this to addon or mod author!");
		}
	}
}
