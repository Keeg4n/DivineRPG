package net.divinerpg.utils.events;

import net.divinerpg.DivineRPG;
import net.divinerpg.network.MessageArcanaBar;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class ArcanaHelper implements IExtendedEntityProperties {

	private final EntityPlayer player;
	public static final String NAME = "Arcana";
    private float barValue;
    public int regenDelay;
	/** The bar last sent to the client (NaN - nothing yet): it is sent again only when it changes, see sync. */
	private float sentValue = Float.NaN;
	private boolean sentRegen;

	public ArcanaHelper(EntityPlayer player) {
		this.player = player;
	}

	@Override
	public void saveNBTData(NBTTagCompound n) {
		NBTTagCompound tag = player.getEntityData().getCompoundTag(player.PERSISTED_NBT_TAG);
		tag.setFloat("ArcanaBarValue", barValue);
		tag.setInteger("ArcanaRegenDelay", regenDelay);
        player.getEntityData().setTag(player.PERSISTED_NBT_TAG, tag);
	}

	@Override
	public void loadNBTData(NBTTagCompound n) {
		NBTTagCompound tag = (NBTTagCompound) player.getEntityData().getCompoundTag(player.PERSISTED_NBT_TAG);
		if(!tag.hasKey("ArcanaBarValue"))return;
		barValue = tag.getFloat("ArcanaBarValue");
		regenDelay = tag.getInteger("ArcanaRegenDelay");
        player.getEntityData().setTag(player.PERSISTED_NBT_TAG, tag);
	}

	public static void addProperties(EntityPlayer player) {
		player.registerExtendedProperties(NAME, new ArcanaHelper(player));
	}

	public static ArcanaHelper getProperties(EntityPlayer player) {
		return (ArcanaHelper) player.getExtendedProperties(NAME);
	}

	public void updateAllBars() {
		if(barValue != 200F){
			tickRegen(1);
		} else {
			tickRegen(0);
		}
		if(barValue >= 200F){
			barValue = 200F;
		}
		sync();
	}

	public boolean useBar(float amount) {
		if(barValue < amount) {
			regenDelay = 50;
			return false;
		}
		barValue -= amount;
		regenDelay = 50;
		sync();
		return true;
	}

	public void regen(float amount) {
		tickRegen(amount);
		sync();
	}

	/** regen without sending the bar: within the player's tick, where updateAllBars sends it once at the end. */
	void tickRegen(float amount) {
		if(regenDelay == 0) {
			barValue += amount;
		} else {
			regenDelay--;
		}
	}

	public void forceRegen(float amount) {
		barValue += amount;
		sync();
	}

	public float getBarValue() {
		return barValue;
	}

	public void setBarValue(float i) {
		barValue = i;
		sync();
	}

	public void removeValue(float i) {
		regenDelay = 50;
		barValue -= i;
		sync();
	}

	/**
	 * Sends the bar to the player's client if it differs from the one sent last. It went on every change and twice a tick even when nothing
	 * changed (a packet per player twice a tick, all the time); the client now starts every tick from the last bar it got
	 * (ArcanaRenderer.repeatLast). A player without a connection (a fake player) gets nothing.
	 */
	private void sync() {
		if(player instanceof EntityPlayerMP && ((EntityPlayerMP)player).playerNetServerHandler != null) {
			boolean regen = regenDelay == 0;
			if(barValue == sentValue && regen == sentRegen) return;
			sentValue = barValue;
			sentRegen = regen;
			DivineRPG.network.sendTo(new MessageArcanaBar(barValue, regen), (EntityPlayerMP)player);
		}
	}

    @Override
	public void init(Entity entity, World world) {}
}