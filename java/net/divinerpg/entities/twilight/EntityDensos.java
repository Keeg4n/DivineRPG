package net.divinerpg.entities.twilight;

import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.TwilightItemsArmor;
import net.divinerpg.utils.items.TwilightItemsWeapons;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.divinerpgextended.boss.MortumArenaBosses;

public class EntityDensos extends EntityDivineRPGBoss {
	
    private static final ItemStack defaultHeldItem = new ItemStack(TwilightItemsWeapons.haliteBlade, 1);

    public EntityDensos(World var1) {
        super(var1);
        addAttackingAI();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(net.divinerpg.entities.base.EntityStats.densosHealth);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(net.divinerpg.entities.base.EntityStats.densosDamage);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(net.divinerpg.entities.base.EntityStats.densosSpeed);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(net.divinerpg.entities.base.EntityStats.densosFollowRange);
    }

    @Override
    public int getTotalArmorValue() {
        return 10;
    }
 
    @Override
    protected String getLivingSound() {
        return Sounds.getSoundName(Sounds.densos);
    }
 
    @Override
    protected String getHurtSound() {
        return Sounds.getSoundName(Sounds.densosHurt);
    }

    @Override
    public ItemStack getHeldItem() {
        return defaultHeldItem;
    }

    @Override
    public void dropFewItems(boolean var1, int var2) {
    	this.dropItem(TwilightItemsArmor.haliteChestplate, 1);
    	if(this.rand.nextInt(3) == 0)this.dropItem(Item.getItemFromBlock(VanillaBlocks.densosStatue), 1);
    }

	@Override
	public String mobName() {
		return "Densos";
	}

	@Override
	public String name() {
		return "Densos";
	}

	@Override
	public IChatComponent chat() {
		return null;
	}

    /** In his Mortum arena: the duel with his brother (DivineRPG Extended). */
    @Override
    public void onLivingUpdate() {
        if (!this.worldObj.isRemote) MortumArenaBosses.twinTurn(this);
        super.onLivingUpdate();
    }

    /** Outside his duel he can't be hurt (DivineRPG Extended). */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!this.worldObj.isRemote && MortumArenaBosses.shielded(this, source)) return false;
        return super.attackEntityFrom(source, amount);
    }

    /** The brother is enraged and raises him once (DivineRPG Extended). */
    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.worldObj.isRemote) MortumArenaBosses.twinDied(this);
    }
}
