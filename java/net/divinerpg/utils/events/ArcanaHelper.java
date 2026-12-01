package net.divinerpg.utils.events;

import com.divinerpgextended.magic.ArcanaRules;
import com.divinerpgextended.magic.ArcanaReserve;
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
		float max = ArcanaReserve.max(player); // DivineRPG Extended: 200 + Vatticus tasks + Korma set
		if(barValue != max){
			tickRegen(1);
		} else {
			tickRegen(0);
		}
		if(barValue >= max){
			barValue = max;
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
	
	/**
	 * Arcana spent by an item or armor of DivineRPG (owner - its class): the price, cooldown and potions follow the DivineRPG Extended
	 * rules for that class (ArcanaRules).
	 */
	public boolean useBar(float amount, Class<?> owner) {
		return ArcanaRules.useBar(this, amount, owner.getName());
	}

	/** Arcana given back by an item of DivineRPG (the arcana potion), by the DivineRPG Extended rules. */
	public void forceRegen(float amount, Class<?> owner) {
		ArcanaRules.forceRegen(this, amount, owner.getName());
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

    @Override
	public void init(Entity entity, World world) {}

	public EntityPlayer getPlayer() {
		return player;
	}

	/**
	 * Sends the bar to the player's client if it differs from the one sent last (it went on every change and twice a tick even when
	 * nothing changed; the client starts every tick from the last bar it got, ArcanaRenderer.repeatLast); a player without a
	 * connection (a training dummy copy) gets nothing.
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
}
