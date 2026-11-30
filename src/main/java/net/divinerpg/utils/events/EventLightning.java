package net.divinerpg.utils.events;

import net.divinerpg.entities.base.EntityWeaponLightning;
import net.divinerpg.entities.twilight.EntityEpiphite;
import net.divinerpg.utils.items.ArcanaItems;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class EventLightning {
	
	@SubscribeEvent
	public void struckByLightning(EntityStruckByLightningEvent evt) {
		// weapon lightning spares its caster and does not burn dropped loot and experience
		if(evt.lightning instanceof EntityWeaponLightning) {
			EntityWeaponLightning bolt = (EntityWeaponLightning)evt.lightning;
			if(evt.entity == bolt.caster || evt.entity instanceof EntityItem || evt.entity instanceof EntityXPOrb) {
				evt.setCanceled(true);
				return;
			}
		}
		if(evt.entity instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer)evt.entity;
			if(player.getHeldItem() != null && player.getHeldItem().getItem() == ArcanaItems.stormSword) {
				evt.setCanceled(true);
			}
		} else if(evt.entity instanceof EntityEpiphite) {
			evt.setCanceled(true);
		}
	}

}
