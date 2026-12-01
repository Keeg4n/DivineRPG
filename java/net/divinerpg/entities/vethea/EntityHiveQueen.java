package net.divinerpg.entities.vethea;

import java.util.List;

import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.divinerpgextended.boss.BossMinions;

/**
 * The Hive Queen, the first Vethea boss, cannot be hurt: her swarm must be killed. As soon as a player comes within {@link #ENGAGE}
 * blocks she releases the swarm, and her health bar shows how much of it is left ({@link #swarmSize}: 20 and 6 more for each player
 * beyond the first). In the last third the swarm is thicker and the dream presses down (weakness and nausea). Everyone left the arena -
 * the fight starts over. The swarm is killed - she dies, with the usual trophies credited to the one who killed the last of it.
 */
public class EntityHiveQueen extends EntityDivineRPGBoss {

    public static final int BASE_SWARM = 20, SWARM_PER_PLAYER = 6, ENGAGE = 16, LEAVE = 32;
    private static final String LEFT = "dreSwarmLeft", SWARM = "dreSwarmNeed", WOKEN = "dreWake";

    private int spawnTick;
    private int deathTicks;

    public EntityHiveQueen(World var1) {
        super(var1);
        addAttackingAI();
        this.spawnTick = 80;
        this.setSize(1.5F, 4.0F);
    }

    @Override
    public String mobName() {
        return "Hive Queen";
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(net.divinerpg.entities.base.EntityStats.hiveQueenHealth);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(net.divinerpg.entities.base.EntityStats.hiveQueenDamage);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(net.divinerpg.entities.base.EntityStats.hiveQueenFollowRange);
    }

    /** The swarm to kill for this many players. */
    public static int swarmSize(int players) {
        return BASE_SWARM + SWARM_PER_PLAYER * Math.max(0, players - 1);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.spawnTick % 40 == 0 && !this.worldObj.isRemote && this.worldObj.getClosestVulnerablePlayerToEntity(this, 20) != null) {
            if (this.rand.nextBoolean()) {
                EntityHoverStinger var2 = new EntityHoverStinger(this.worldObj);
                var2.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rand.nextFloat() * 360.0F, 0.0F);
                this.worldObj.spawnEntityInWorld(var2);
                this.worldObj.spawnParticle("reddust", var2.posX, var2.posY + 0.5D, var2.posZ, this.rand.nextGaussian() * 2.0D - 1.0D, this.rand.nextGaussian() * 2.0D - 1.0D, this.rand.nextGaussian() * 2.0D - 1.0D);
            } else {
                EntityHiveSoldier var2 = new EntityHiveSoldier(this.worldObj);
                var2.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rand.nextFloat() * 360.0F, 0.0F);
                this.worldObj.spawnEntityInWorld(var2);
                this.worldObj.spawnParticle("reddust", var2.posX, var2.posY + 0.5D, var2.posZ, this.rand.nextGaussian() * 2.0D - 1.0D, this.rand.nextGaussian() * 2.0D - 1.0D, this.rand.nextGaussian() * 2.0D - 1.0D);

            }
            spawnTick = 80;
        }

        this.spawnTick--;
        if (!this.worldObj.isRemote && getHealth() > 0 && !getEntityData().getBoolean(WOKEN)) swarmFight();
    }

    private void swarmFight() {
        NBTTagCompound data = getEntityData();
        int left = data.getInteger(LEFT);
        List<EntityPlayer> near = playersWithin(left > 0 ? LEAVE : ENGAGE);
        if (near.isEmpty()) {
            if (left > 0) { // everyone left - the dream let go, start over
                data.setInteger(LEFT, 0);
                setHealth(getMaxHealth());
            }
            return;
        }
        if (left == 0) {
            left = swarmSize(near.size());
            data.setInteger(LEFT, left);
            data.setInteger(SWARM, left);
            this.worldObj.playSoundAtEntity(this, "mob.wither.spawn", 1.0F, 1.6F);
        }
        int swarm = Math.max(1, data.getInteger(SWARM));
        setHealth(Math.max(1, getMaxHealth() * left / swarm)); // the bar shows how much of the swarm remains
        boolean lastThird = left * 3 <= swarm;
        if (this.ticksExisted % (lastThird ? 30 : 50) == 0 && BossMinions.count(this) < 4 + 2 * near.size()) releaseSwarm(lastThird ? 2 : 1);
        if (lastThird && this.ticksExisted % 100 == 0) {
            for (EntityPlayer p : near) {
                p.addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 0));
                p.addPotionEffect(new PotionEffect(Potion.confusion.id, 80, 0));
            }
        }
        if (this.ticksExisted % 20 == 0) ((WorldServer) this.worldObj).func_147487_a("witchMagic", this.posX, this.posY + 2, this.posZ, 6, 1, 1, 1, 0);
    }

    @SuppressWarnings("unchecked")
    private List<EntityPlayer> playersWithin(double r) {
        return this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(r, r / 2, r));
    }

    private void releaseSwarm(int n) {
        for (int i = 0; i < n; i++) {
            EntityLiving m = this.rand.nextBoolean() ? new EntityHoverStinger(this.worldObj) : new EntityHiveSoldier(this.worldObj);
            m.setLocationAndAngles(this.posX + this.rand.nextGaussian() * 2, this.posY + 1, this.posZ + this.rand.nextGaussian() * 2, this.rand.nextFloat() * 360, 0);
            BossMinions.mark(m, this);
            this.worldObj.spawnEntityInWorld(m);
        }
    }

    /** One of her swarm was killed by a player (called by the hover stinger and the hive soldier): the last one wakes her. */
    public static void swarmLost(EntityLivingBase minion, DamageSource source) {
        if (minion.worldObj.isRemote || !BossMinions.isMinion(minion) || !(source.getEntity() instanceof EntityPlayer)) return;
        EntityPlayer killer = (EntityPlayer) source.getEntity();
        String owner = minion.getEntityData().getString(BossMinions.OWNER);
        for (Object o : minion.worldObj.getEntitiesWithinAABB(EntityHiveQueen.class, minion.boundingBox.expand(96, 48, 96))) {
            EntityHiveQueen q = (EntityHiveQueen) o;
            if (!q.getUniqueID().toString().equals(owner) || q.getHealth() <= 0) continue;
            int left = q.getEntityData().getInteger(LEFT);
            if (left <= 0) return;
            q.getEntityData().setInteger(LEFT, --left);
            com.divinerpgextended.debug.Debug.note(killer, "Hive Queen: swarm -1, remaining " + left);
            if (left == 0) q.wake(killer);
            return;
        }
    }

    /** The swarm is killed: she dies from "awakening" - a hit on behalf of the finisher (credit and trophies as usual). */
    private void wake(EntityPlayer by) {
        getEntityData().setBoolean(WOKEN, true);
        this.hurtResistantTime = 0;
        attackEntityFrom(DamageSource.causePlayerDamage(by), getMaxHealth() * 10);
        this.worldObj.playSoundAtEntity(this, "random.levelup", 1.0F, 0.6F);
    }

    /** Nothing hurts her but the awakening (and the void). */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!this.worldObj.isRemote && source != DamageSource.outOfWorld && !getEntityData().getBoolean(WOKEN)) return false;
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected String getLivingSound() {
        return Sounds.hiveQueen.getPrefixedName();
    }

    @Override
    protected String getHurtSound() {
        return Sounds.hiveQueenHurt.getPrefixedName();
    }

    @Override
    protected String getDeathSound() {
        return getHurtSound();
    }

    @Override
    protected void dropFewItems(boolean par1, int par2) {
        this.dropItem(VetheaItems.honeychunk, 10);
        this.dropItem(VetheaItems.honeysuckle, 15);
        this.dropItem(VetheaItems.cermileLump, 17);
    }

    @Override
    protected void onDeathUpdate() {
        ++this.deathTicks;
        if (this.deathTicks >= 180 && this.deathTicks <= 200) {
            float var1 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            float var2 = (this.rand.nextFloat() - 0.5F) * 4.0F;
            float var3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            this.worldObj.spawnParticle("hugeexplosion", this.posX + var1, this.posY + 2.0D + var2, this.posZ + var3, 0.0D, 0.0D, 0.0D);
        }
        int var4, var5;
        if (!this.worldObj.isRemote) {
            if (this.deathTicks > 150 && this.deathTicks % 5 == 0) {
                var4 = 1000;
                while (var4 > 0) {
                    var5 = EntityXPOrb.getXPSplit(var4);
                    var4 -= var5;
                    this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var5));
                }
            }
            if (this.deathTicks == 1) {
                this.worldObj.playBroadcastSound(1018, (int) this.posX, (int) this.posY, (int) this.posZ, 0);
            }
        }

        this.moveEntity(0.0D, 0.10000000149011612D, 0.0D);
        this.renderYawOffset = this.rotationYaw += 20.0F;

        if (this.deathTicks == 200 && !this.worldObj.isRemote) {
            var4 = 2000;

            while (var4 > 0) {
                var5 = EntityXPOrb.getXPSplit(var4);
                var4 -= var5;
                this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var5));
            }
            this.setDead();
        }
    }

    @Override
    public String name() {
        return "Hive Queen";
    }

    @Override
    public IChatComponent chat() {
        return null;
    }
}
