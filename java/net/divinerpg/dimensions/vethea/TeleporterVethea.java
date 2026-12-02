package net.divinerpg.dimensions.vethea;

import java.util.HashMap;
import java.util.Map;

import net.divinerpg.utils.blocks.TwilightBlocks;
import net.divinerpg.utils.blocks.VetheaBlocks;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import cpw.mods.fml.relauncher.ReflectionHelper;

public class TeleporterVethea extends Teleporter {
	
	protected WorldServer myWorld;

	public TeleporterVethea(WorldServer var1) {
		super(var1);
		this.myWorld = var1;
	}

	/** How far along x and z a portal is looked for (was 200). */
	static final int SEARCH = 64;

	/**
	 * Portals found before, per dimension: the entity's block -> the portal block it was placed at. A teleporter is made anew for every
	 * transfer, so a cache of its own never hits; this one lives with the server, an entry is used only while its portal is still there,
	 * and a new portal clears the dimension (it may be nearer than a remembered one).
	 */
	private static final Map<Integer, Map<Long, int[]>> FOUND = new HashMap<Integer, Map<Long, int[]>>();
	private static long foundSeed;

	@Override
	public boolean placeInExistingPortal(Entity entity, double notUsed_entityX, double notUsed_entityY, double notUsed_entityZ, float notUsed_entityRotation) {
		double var10 = -1.0D;
		int var12 = 0;
		int var13 = 0;
		int var14 = 0;
		double var24;
		int[] found = this.findPortal(entity);

		if(found != null) {
			var10 = 0.0D;
			var12 = found[0];
			var13 = found[1];
			var14 = found[2];
		}

		if(var10 >= 0.0D) {
			double var28 = var12 + 0.5D;
			double var22 = var13 + 0.5D;
			var24 = var14 + 0.5D;

			if(this.isBlockPortal(this.myWorld, var12 - 1, var13, var14)) var28 -= 0.5D;

			if(this.isBlockPortal(this.myWorld, var12 + 1, var13, var14)) var28 += 0.5D;

			if(this.isBlockPortal(this.myWorld, var12, var13, var14 - 1)) var24 -= 0.5D;

			if(this.isBlockPortal(this.myWorld, var12, var13, var14 + 1)) var24 += 0.5D;
			

			entity.setLocationAndAngles(var28, var22 + 1.0D, var24 + 1.0D, entity.rotationYaw, 0.0F);
			entity.motionX = entity.motionY = entity.motionZ = 0.0D;
			return true;
		} else 
			return false;
	}


	public boolean isBlockPortal(World var1, int var2, int var3, int var4) {
		return var1.getBlock(var2, var3, var4) == VetheaBlocks.vetheaPortal;
	}

	/**
	 * The portal block to place the entity at, chosen as before: of the lowest blocks of portal columns at y 0-63 the nearest one, ties
	 * in the old scan order (x, then z, then from the top); null - none. The old search called getBlock for every block of a 401 x 401 x 64 box
	 * (10 million calls, about 700 chunks loaded or generated) on every transfer, and once more after building a portal. Here: a remembered
	 * portal, otherwise the block arrays of the chunks within SEARCH blocks that already exist (loaded or saved): a portal cannot be in a
	 * chunk that was never generated, so nothing is generated.
	 */
	int[] findPortal(Entity entity) {
		int ex = MathHelper.floor_double(entity.posX), ez = MathHelper.floor_double(entity.posZ);
		Map<Long, int[]> known = known(this.myWorld);
		long key = ((long) ex & 0x3FFFFFF) << 38 | ((long) ez & 0x3FFFFFF) << 12 | MathHelper.floor_double(entity.posY) & 0xFFF;
		int[] at = known.get(key);
		if(at != null && this.isBlockPortal(this.myWorld, at[0], at[1], at[2]) && !this.isBlockPortal(this.myWorld, at[0], at[1] - 1, at[2])) return at;
		at = null;
		ChunkProviderServer cps = this.myWorld.theChunkProviderServer;
		IChunkLoader loader = ReflectionHelper.getPrivateValue(ChunkProviderServer.class, cps, "currentChunkLoader", "field_73247_e");
		double best = -1.0D;
		for(int cx = (ex - SEARCH) >> 4; cx <= (ex + SEARCH) >> 4; ++cx) {
			for(int cz = (ez - SEARCH) >> 4; cz <= (ez + SEARCH) >> 4; ++cz) {
				if(!cps.chunkExists(cx, cz) && !(loader instanceof AnvilChunkLoader && ((AnvilChunkLoader) loader).chunkExists(this.myWorld, cx, cz))) continue;
				Chunk c = this.myWorld.getChunkFromChunkCoords(cx, cz);
				ExtendedBlockStorage[] sections = c.getBlockStorageArray();
				for(int sy = 0; sy < 4; ++sy) {
					ExtendedBlockStorage s = sections[sy];
					if(s == null || s.isEmpty()) continue;
					for(int lx = 0; lx < 16; ++lx) {
						int x = (cx << 4) + lx;
						if(x < ex - SEARCH || x > ex + SEARCH) continue;
						for(int lz = 0; lz < 16; ++lz) {
							int z = (cz << 4) + lz;
							if(z < ez - SEARCH || z > ez + SEARCH) continue;
							for(int ly = 0; ly < 16; ++ly) {
								if(s.getBlockByExtId(lx, ly, lz) != VetheaBlocks.vetheaPortal) continue;
								int y = (sy << 4) + ly;
								if(y > 0 && c.getBlock(lx, y - 1, lz) == VetheaBlocks.vetheaPortal) continue;
								double dx = x + 0.5D - entity.posX, dy = y + 0.5D - entity.posY, dz = z + 0.5D - entity.posZ;
								double d = dx * dx + dy * dy + dz * dz;
								if(best < 0.0D || d < best || d == best && (x < at[0] || x == at[0] && (z < at[2] || z == at[2] && y > at[1]))) {
									best = d;
									at = new int[] { x, y, z };
								}
							}
						}
					}
				}
			}
		}
		if(at != null) {
			if(known.size() > 256) known.clear();
			known.put(key, at);
		}
		return at;
	}

	private static Map<Long, int[]> known(World w) {
		if(w.getSeed() != foundSeed) {
			FOUND.clear();
			foundSeed = w.getSeed();
		}
		Map<Long, int[]> m = FOUND.get(w.provider.dimensionId);
		if(m == null) FOUND.put(w.provider.dimensionId, m = new HashMap<Long, int[]>());
		return m;
	}

	@Override
	public boolean makePortal(Entity entity) {
		byte var4 = 16;
		double var32, var33, var16, var19, var5 = -1.0D, var2 = this.myWorld.provider.dimensionId == 0 ? 2.0D : 0.5D;
		int var7 = MathHelper.floor_double(entity.posX);
		int var8 = MathHelper.floor_double(entity.posY * var2);
		int var9 = MathHelper.floor_double(entity.posZ);
		int var10 = var7, var11 = var8, var12 = var9, var13 = 0, var14 = this.myWorld.rand.nextInt(4), var15, var18, var21, var23, var22, var25, var24, var27, var26, var29, var28;

		
		for(var15 = var7 - var4; var15 <= var7 + var4; ++var15) {
			var16 = var15 + 0.5D - entity.posX;

			for(var18 = var9 - var4; var18 <= var9 + var4; ++var18) {
				var19 = var18 + 0.5D - entity.posZ;
				label178:

					for(var21 = 127; var21 >= 0; --var21) {
						if(this.myWorld.isAirBlock(var15, var21, var18)) {
							while(var21 > 0 && this.myWorld.isAirBlock(var15, var21 - 1, var18)) {
								--var21;
							}

							for(var22 = var14; var22 < var14 + 4; ++var22) {
								var23 = var22 % 2;
								var24 = 1 - var23;

								if(var22 % 4 >= 2) {
									var23 = -var23;
									var24 = -var24;
								}

								for(var25 = 0; var25 < 3; ++var25) {
									for(var26 = 0; var26 < 4; ++var26) {
										for(var27 = -1; var27 < 4; ++var27) {
											var28 = var15 + (var26 - 1) * var23 + var25 * var24;
											var29 = var21 + var27;
											int var30 = var18 + (var26 - 1) * var24 - var25 * var23;

											if(var27 < 0 && !this.myWorld.getBlock(var28, var29, var30).getMaterial().isSolid() || var27 >= 0 && !this.myWorld.isAirBlock(var28, var29, var30)) {
												continue label178;
											}
										}
									}
								}

								var32 = var21 + 0.5D - entity.posY * var2;
								var33 = var16 * var16 + var32 * var32 + var19 * var19;

								if(var5 < 0.0D || var33 < var5) {
									var5 = var33;
									var10 = var15;
									var11 = var21;
									var12 = var18;
									var13 = var22 % 4;
								}
							}
						}
					}
			}
		}

		if(var5 < 0.0D) {
			for(var15 = var7 - var4; var15 <= var7 + var4; ++var15) {
				var16 = var15 + 0.5D - entity.posX;

				for(var18 = var9 - var4; var18 <= var9 + var4; ++var18) {
					var19 = var18 + 0.5D - entity.posZ;
					label126:

						for(var21 = 127; var21 >= 0; --var21) {
							if(this.myWorld.isAirBlock(var15, var21, var18)) {
								while(var21 > 0 && this.myWorld.isAirBlock(var15, var21 - 1, var18)) {
									--var21;
								}

								for(var22 = var14; var22 < var14 + 2; ++var22) {
									var23 = var22 % 2;
									var24 = 1 - var23;

									for(var25 = 0; var25 < 4; ++var25) {
										for(var26 = -1; var26 < 4; ++var26) {
											var27 = var15 + (var25 - 1) * var23;
											var28 = var21 + var26;
											var29 = var18 + (var25 - 1) * var24;

											if(var26 < 0 && !this.myWorld.getBlock(var27, var28, var29).getMaterial().isSolid() || var26 >= 0 && !this.myWorld.isAirBlock(var27, var28, var29)) {
												continue label126;
											}
										}
									}

									var32 = var21 + 0.5D - entity.posY * var2;
									var33 = var16 * var16 + var32 * var32 + var19 * var19;

									if(var5 < 0.0D || var33 < var5) {
										var5 = var33;
										var10 = var15;
										var11 = var21;
										var12 = var18;
										var13 = var22 % 2;
									}
								}
							}
						}
				}
			}
		}

		int var31 = var13 % 2;
		int var20 = 1 - var31;

		if(var13 % 4 >= 2) {
			var31 = -var31;
			var20 = -var20;
		}

		this.makePortalAt(this.myWorld, var10, var11, var12);
		known(this.myWorld).clear(); // the new portal may be nearer than the remembered ones
		return true;
	}

	private void makePortalAt(World world, int x, int y, int z) {

		y=16;
		
		for(int i = 0; i < 5; i++) {
			for(int j = 0; j < 5; j++) {
				for(int k = 0; k < 6; k++) {
					world.setBlock(x+i-3, y+j+1, z+k-4, Blocks.air);
				}
			}
		}

		world.setBlock(x + 1, y, z, TwilightBlocks.mortumBlock);
		world.setBlock(x, y, z, TwilightBlocks.mortumBlock);
		world.setBlock(x + 2, y, z, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 1, z - 1, TwilightBlocks.mortumBlock);
	    world.setBlock(x + 1, y + 1, z + 1, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 2, z - 2, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 2, z + 2, TwilightBlocks.mortumBlock);
	    world.setBlock(x + 1, y + 3, z + 1, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 3, z - 1, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 4, z, TwilightBlocks.mortumBlock);
		world.setBlock(x + 1, y + 1, z, VetheaBlocks.vetheaPortal);
		world.setBlock(x + 1, y + 2, z + 1, VetheaBlocks.vetheaPortal);
		world.setBlock(x + 1, y + 2, z, VetheaBlocks.vetheaPortal);
		world.setBlock(x + 1, y + 2, z - 1, VetheaBlocks.vetheaPortal);
		world.setBlock(x + 1, y + 3, z, VetheaBlocks.vetheaPortal);
	}
}
