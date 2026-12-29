package mod.lapidary.injection;

import java.util.UUID;

import mod.lapidary.entity.EntityGem;
import mod.lapidary.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InjectorResult {
	public static final Block[] RED_DRAIN_BLOCKS = new Block[]{ModBlocks.LIGHT_RED_DRAIN_BLOCK, ModBlocks.BANDED_RED_DRAIN_BLOCK, ModBlocks.DARK_RED_DRAIN_BLOCK, ModBlocks.ERODED_RED_DRAIN_BLOCK};
	public static final Block[] ORANGE_DRAIN_BLOCKS = new Block[]{ModBlocks.LIGHT_ORANGE_DRAIN_BLOCK, ModBlocks.BANDED_ORANGE_DRAIN_BLOCK, ModBlocks.DARK_ORANGE_DRAIN_BLOCK, ModBlocks.ERODED_ORANGE_DRAIN_BLOCK};
	public static final Block[] PURPLE_DRAIN_BLOCKS = new Block[]{ModBlocks.LIGHT_PURPLE_DRAIN_BLOCK, ModBlocks.BANDED_PURPLE_DRAIN_BLOCK, ModBlocks.DARK_PURPLE_DRAIN_BLOCK, ModBlocks.ERODED_PURPLE_DRAIN_BLOCK};
	public static final Block[] BLUE_DRAIN_BLOCKS = new Block[]{ModBlocks.LIGHT_BLUE_DRAIN_BLOCK, ModBlocks.BANDED_BLUE_DRAIN_BLOCK, ModBlocks.DARK_BLUE_DRAIN_BLOCK, ModBlocks.ERODED_BLUE_DRAIN_BLOCK};
	private final EntityGem gem;
	private final BlockPos position;
	private final ExitHole exitHole;
	private final GemSpawnData data;

	public InjectorResult(EntityGem gem, BlockPos position, ExitHole exitHole, GemSpawnData data) {
		this.gem = gem;
		this.position = position;
		this.exitHole = exitHole;
		this.data = data;
	}

	public EntityGem getGem() {
		return this.gem;
	}

	public String getName() {
		return this.gem.getName();
	}

	public BlockPos getPosition() {
		return this.position;
	}

	public GemSpawnData getData() {
		return this.data;
	}

	public ExitHole getExitHole() {
		return this.exitHole;
	}

	public void generate(World world) {
		this.exitHole.emerge(world);
		this.gem.onInitialSpawn(world.getDifficultyForLocation(this.getPosition()), this.data);
		if (!world.isRemote) {
			world.spawnEntity(this.gem);
		}
	}

	public static InjectorResult create(World world, BlockPos pos, Class <? extends EntityGem> gem, boolean generate) {
		return InjectorResult.create(world, pos, gem, generate, new UUID(0, 0), -1);
	}
	
	public static InjectorResult create(World world, BlockPos pos, Class <? extends EntityGem> gem2, boolean generate, UUID owner, int color) {
		double volume = 0.0;
		double random = Math.random() * volume * 1.0D;
		try {
			EntityGem gem = gem2.getConstructor(World.class).newInstance(world);
			ExitHole exit = null;
			float angle = world.rand.nextFloat();
			if (generate) {
				exit = ExitHole.create(world, pos, gem.height, gem.width, random > volume * 0.8);
				exit.emerge(world);
				angle = exit.getAngle();
				for (int y = -2 - (int) gem.width; y <= 2 + (int) gem.width; ++y) {
					for (int x = -2 - (int) gem.width; x <= 2 + (int) gem.width; ++x) {
						for (int z = -2 - (int) gem.width; z <= 2 + (int) gem.width; ++z) {
							if (Math.random() * (Math.abs((y + x + z) / 3) + 1) < 1.0D) {
								InjectorResult.drain(world, pos.add(x, y, z));
							}
						}
					}
				}
				for (int y = -2 - (int) (gem.width / 2.0F); y < 2 + (int) (gem.width / 2.0F); ++y) {
					for (int x = -2 - (int) (gem.width / 2.0F); x < 2 + (int) (gem.width / 2.0F); ++x) {
						for (int z = -2 - (int) (gem.width / 2.0F); z < 2 + (int) (gem.width / 2.0F); ++z) {
							InjectorResult.drain(world, pos.add(x, y, z));
						}
					}
				}
			}
			gem.setPositionAndRotation(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F, angle, 0.0F);
			GemSpawnData data = new GemSpawnData(owner, color, random < volume * 0.1, random > volume * 0.8);
			return new InjectorResult(gem, pos, exit, data);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Could not create gem " + gem2.getName(), e);
		}
	}

	public static void drain(World world, BlockPos pos, Block[] blocks) {
		if (blocks == null) {
			blocks = InjectorResult.PURPLE_DRAIN_BLOCKS;
			if (world.provider.isNether()) {
				blocks = InjectorResult.RED_DRAIN_BLOCKS;
			} else {
				float temp = world.getBiome(pos).getTemperature(pos);
				if (world.canSnowAt(pos, false)) {
					blocks = InjectorResult.BLUE_DRAIN_BLOCKS;
				} else if (temp > 0.95) {
					blocks = InjectorResult.ORANGE_DRAIN_BLOCKS;
				} else {
					blocks = InjectorResult.PURPLE_DRAIN_BLOCKS;
				}
			}
		}
		IBlockState state = world.getBlockState(pos);
		Material material = state.getMaterial();
		if (state.getBlockHardness(world, pos) >= 0) {
			if (material == Material.ROCK || state.isFullCube()) {
				if (pos.getY() % 6 == 0 || pos.getY() % 6 == 1) {
					world.setBlockState(pos, blocks[0].getDefaultState());
				} else if (pos.getY() % 5 == 0) {
					world.setBlockState(pos, blocks[1].getDefaultState());
				} else {
					world.setBlockState(pos, blocks[2].getDefaultState());
				}
			}
			if (material == Material.SAND || material == Material.GROUND) {
				world.setBlockState(pos, blocks[3].getDefaultState());
			}
			if (material == Material.LAVA) {
				blocks = InjectorResult.RED_DRAIN_BLOCKS;
				if (pos.getY() % 6 == 0 || pos.getY() % 6 == 1) {
					world.setBlockState(pos, blocks[0].getDefaultState());
				} else if (pos.getY() % 5 == 0) {
					world.setBlockState(pos, blocks[1].getDefaultState());
				} else {
					world.setBlockState(pos, blocks[2].getDefaultState());
				}
			}
		}
	}

	public static void drain(World world, BlockPos pos) {
		InjectorResult.drain(world, pos, null);
	}
}