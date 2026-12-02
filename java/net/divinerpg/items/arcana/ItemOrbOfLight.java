package net.divinerpg.items.arcana;

import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.items.base.ItemMod;
import net.divinerpg.utils.events.Ticker;
import net.divinerpg.utils.tabs.DivineRPGTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public class ItemOrbOfLight extends ItemMod {

	/**
	 * Where each carrier's light was last placed (dimension, x, y, z), per side: the client and the integrated server run at the
	 * same time. It is placed again only when the carrier is in another block, the light there has gone (a block change re-checks
	 * the light of that block) or the last time it could not spread (the chunks around were not loaded yet).
	 */
	private static final Map<Entity, int[]> litClient = new WeakHashMap<Entity, int[]>(), litServer = new WeakHashMap<Entity, int[]>();

	public ItemOrbOfLight() {
		super("orbOfLight");
		setCreativeTab(DivineRPGTabs.utility);
	}
	
	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int var4, boolean var5) {
		if(Ticker.tick%2 == 0) {
		int x = (int)entity.posX, y = (int)entity.posY, z = (int)entity.posZ, dim = world.provider.dimensionId;
		Map<Entity, int[]> lit = world.isRemote ? litClient : litServer;
		int[] at = lit.get(entity);
		// still lit here (the same block, its light is 15): doing it all again changes nothing. The block update the server sent
		// every 2 ticks carries no light - it only made every client re-check this block, which put its light out until it was redone
		if(at != null && at[0] == dim && at[1] == x && at[2] == y && at[3] == z && world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) == 15) return;
		world.setLightValue(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY, (int)entity.posZ, 15);
        world.markBlockRangeForRenderUpdate((int)entity.posX, (int)entity.posY, (int)entity.posX, 12, 12, 12);
        world.markBlockForUpdate((int)entity.posX, (int)entity.posY, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY +1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY +1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY +1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY +1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY +1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY +1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY +1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY +1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY +1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY -1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY -1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY -1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY -1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY -1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY -1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY -1, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY -1, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY -1, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX +1, (int)entity.posY, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY, (int)entity.posZ -1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX -1, (int)entity.posY, (int)entity.posZ);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY, (int)entity.posZ +1);
        world.updateLightByType(EnumSkyBlock.Block, (int)entity.posX, (int)entity.posY, (int)entity.posZ -1);
		// remember the place if the light could spread to all the neighbours (the chunks around them are loaded), else try again next time
		if(y >= 0 && y < 256 && world.doChunksNearChunkExist(x, y, z, 18)) lit.put(entity, new int[] { dim, x, y, z });
		else lit.remove(entity);
		}
	}
}
