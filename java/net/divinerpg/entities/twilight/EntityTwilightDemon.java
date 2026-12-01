package net.divinerpg.entities.twilight;

import java.util.ArrayList;
import java.util.List;

import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.TwilightItemsWeapons;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import com.divinerpgextended.boss.MortumBosses;

public class EntityTwilightDemon extends EntityDivineRPGBoss {
	
	/** Armed runes of his spell (DivineRPG Extended): {x, y, z, explosion tick}. */
	public final List<double[]> runes = new ArrayList<double[]>();

	public EntityTwilightDemon(World var1) {
		super(var1);
		this.setSize(2.0F, 4.0F);
        this.tasks.addTask(1, new EntityAIWatchClosest(this, EntityPlayer.class, 40.0F, 50));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(net.divinerpg.entities.base.EntityStats.twilightDemonHealth);
		this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(net.divinerpg.entities.base.EntityStats.twilightDemonDamage);
		this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(net.divinerpg.entities.base.EntityStats.twilightDemonSpeed);
		this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(net.divinerpg.entities.base.EntityStats.twilightDemonFollowRange);
	}

	@Override
	public int getTotalArmorValue() {
		return 10;
	}

	@Override
	protected String getLivingSound() {
		return Sounds.getSoundName(Sounds.insect);
	}

	@Override
	protected String getHurtSound() {
		return getLivingSound();
	}
	
	@Override
	public void onUpdate() {
		super.onUpdate();
		this.entityToAttack = this.worldObj.getClosestVulnerablePlayerToEntity(this, 40D);
	}

	/** He casts spells instead of shooting: runes and blinks, the tower floors, the offer to part ways (DivineRPG Extended). */
	@Override
	public void onLivingUpdate() {
		if(!this.worldObj.isRemote) MortumBosses.demonTurn(this);
		super.onLivingUpdate();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if(!this.worldObj.isRemote && MortumBosses.demonDodges(this, source)) return false;
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public void dropFewItems(boolean par1, int par2)  {
		switch(this.rand.nextInt(2)) {
			case 0: this.dropItem(TwilightItemsWeapons.haliteBlitz, 1);break;
			case 1: this.dropItem(TwilightItemsWeapons.haliteBow, 1);
		}
		if(this.rand.nextInt(2) == 0)this.dropItem(Item.getItemFromBlock(VanillaBlocks.twilightDemonStatue), 1);
		MortumBosses.trophies(this);
	}

	@Override
	public String mobName() {
		return "Twilight Demon";
	}

	@Override
	public String name() {
		return "Twilight Demon";
	}

	@Override
	public IChatComponent chat() {
		return null;
	}
}