package net.divinerpg.entities.base;

import net.divinerpg.utils.LangRegistry;
import net.divinerpg.utils.Util;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * IBossDisplayData is what other mods check to tell a boss from a regular mob (as for the Wither and the dragon): without it they
 * treat DivineRPG bosses as plain mobs, e.g. the Blood Magic sacrificial dagger kills them in one hit. Its methods (health,
 * max health, name) already exist on every living entity.
 */
public abstract class EntityDivineRPGBoss extends EntityDivineRPGMob implements IDivineRPGBoss, IBossDisplayData {

	public EntityDivineRPGBoss(World par1World) {
		super(par1World);
	}

	@Override
	public boolean canDespawn() {
		return false;	
	}
}