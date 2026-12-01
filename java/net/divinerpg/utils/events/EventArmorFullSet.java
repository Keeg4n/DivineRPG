package net.divinerpg.utils.events;

import net.divinerpg.blocks.base.BlockMod;
import net.divinerpg.utils.Util;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.divinerpg.utils.items.IceikaItems;
import net.divinerpg.utils.items.TwilightItemsArmor;
import net.divinerpg.utils.items.VanillaItemsArmor;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import com.divinerpgextended.world.twilight.SkythernWinds;

/**
 * Full set bonuses on jump and on mining twilight ores. The worn pieces are read into local variables of each handler (they used to be
 * shared fields that the client and server threads and the attacker and victim handlers overwrote for each other). Set bonuses on
 * hurt and attack are computed by DivineRPG Extended (com.divinerpgextended.perk.ArmorSets).
 */
public class EventArmorFullSet {

    private float                flyTemp;


    public static final String[] isImmuneToFire = new String[] { "ae", "field_70178_ae", "isImmuneToFire" };
    public static final String[] isJumping      = new String[] { "bc", "field_70703_bu", "isJumping" };

    private World                world;
    
    @SubscribeEvent
    public void onJump(LivingJumpEvent event) {
        Item boots = null, body = null, legs = null, helmet = null;
        if (event.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entityLiving;
            ItemStack stackBoots = player.inventory.armorItemInSlot(0);
            ItemStack stackLegs = player.inventory.armorItemInSlot(1);
            ItemStack stackBody = player.inventory.armorItemInSlot(2);
            ItemStack stackHelmet = player.inventory.armorItemInSlot(3);

            if (stackBoots != null) boots = stackBoots.getItem();
            else boots = null;

            if (stackBody != null) body = stackBody.getItem();
            else body = null;

            if (stackLegs != null) legs = stackLegs.getItem();
            else legs = null;

            if (stackHelmet != null) helmet = stackHelmet.getItem();
            else helmet = null;

            //Divine
            if (boots == VanillaItemsArmor.divineBoots && body == VanillaItemsArmor.divineBody && legs == VanillaItemsArmor.divineLegs && helmet == VanillaItemsArmor.divineHelmet) {
                player.addVelocity(0, 0.2D, 0);
            }

            //Skythern
            if (boots == TwilightItemsArmor.skythernBoots && body == TwilightItemsArmor.skythernChestplate && legs == TwilightItemsArmor.skythernLeggings && helmet == TwilightItemsArmor.skythernHelmet
                && !SkythernWinds.wearsSet(player)) { // DivineRPG Extended: the set gives weak gravity instead
                player.addVelocity(0, 0.5D, 0);
            }
            
            //Vethean
            
            if(body == VetheaItems.glisteningBody && legs == VetheaItems.glisteningLegs && boots == VetheaItems.glisteningBoots && helmet == VetheaItems.glisteningHood) {
            	player.addVelocity(0, 0.2D, 0);
            }
                
            if(body == VetheaItems.demonizedBody && legs == VetheaItems.demonizedLegs && boots == VetheaItems.demonizedBoots && helmet == VetheaItems.demonizedHood) {
            	player.addVelocity(0, 0.3D, 0);
            }
                
            if(body == VetheaItems.tormentedBody && legs == VetheaItems.tormentedLegs && boots == VetheaItems.tormentedBoots && helmet == VetheaItems.tormentedHood) {
            	player.addVelocity(0, 0.4D, 0);
            }

        }
    }

    @SubscribeEvent
    public void onBlockDrops(HarvestDropsEvent event) {
        Item boots = null, body = null, legs = null, helmet = null;
    	if (event.block != null && event.block instanceof BlockMod && ((BlockMod)event.block).isTwilightOre()) {
    		if(event.harvester != null && event.harvester instanceof EntityPlayer) {
    			EntityPlayer player = event.harvester;
    			ItemStack stackBoots = player.inventory.armorItemInSlot(0);
    			ItemStack stackLegs = player.inventory.armorItemInSlot(1);
    			ItemStack stackBody = player.inventory.armorItemInSlot(2);
    			ItemStack stackHelmet = player.inventory.armorItemInSlot(3);
            
    	        if (stackBoots != null) boots = stackBoots.getItem();
    	        else boots = null;

    	        if (stackBody != null) body = stackBody.getItem();
    	        else body = null;

    	        if (stackLegs != null) legs = stackLegs.getItem();
    	        else legs = null;

    	        if (stackHelmet != null) helmet = stackHelmet.getItem();
    	        else helmet = null;

    	        //Eden
    	        if (boots == TwilightItemsArmor.edenBoots && body == TwilightItemsArmor.edenChestplate && legs == TwilightItemsArmor.edenLeggings && helmet == TwilightItemsArmor.edenHelmet) {
    	        	if(!event.isSilkTouching) {
	    	        	ItemStack fragment = event.drops.get(0);
		        		event.drops.add(fragment.copy());
		        		event.drops.add(fragment.copy());
		        		event.drops.add(fragment.copy());
    	        	}
    	        }
    		}
    	}
    }

}
