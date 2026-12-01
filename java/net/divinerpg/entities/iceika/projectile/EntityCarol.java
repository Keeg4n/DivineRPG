package net.divinerpg.entities.iceika.projectile;

import java.util.Random;

import cpw.mods.fml.client.FMLClientHandler;
import net.divinerpg.entities.fx.EntitySkythernPortalFX;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.divinerpgextended.boss.NetherArsenal;

public class EntityCarol extends EntityThrowable {
	Random r = new Random();
	int color = r.nextInt(25);

	public EntityCarol(World var1) {
        super(var1);
    }

    public EntityCarol(World var1, EntityLivingBase var2) {
        super(var1, var2);
    }

    public EntityCarol(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }
    
    @Override
    public void onUpdate()  {
        super.onUpdate();
        if (!this.worldObj.isRemote) { // DivineRPG Extended: notes bounce off walls and live NOTE_LIFE ticks
            NetherArsenal.bounce(this.worldObj, this);
            if (this.ticksExisted > NetherArsenal.NOTE_LIFE) this.setDead();
        }
        if (color >= 24) {
        	color = 0;
        }
        else {
        	color++;
        }
        this.worldObj.spawnParticle("note", this.posX, this.posY, this.posZ, (double)color / 24.0D, 0.0D, 0.0D);
    }

    @Override
    protected void onImpact(MovingObjectPosition var1) {
        if (var1.entityHit != null) {
            var1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 16.0F);
        }

        if (!this.worldObj.isRemote) {
            this.setDead();
        }
    }

    /** Notes fly without falling (DivineRPG Extended). */
    @Override
    protected float getGravityVelocity() {
        return 0;
    }
}
