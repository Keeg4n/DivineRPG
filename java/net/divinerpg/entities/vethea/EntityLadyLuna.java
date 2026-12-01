package net.divinerpg.entities.vethea;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.divinerpg.entities.base.EntityStats;
import net.divinerpg.entities.vethea.projectile.EntityBouncingProjectile;
import net.divinerpg.entities.vethea.projectile.EntityEvernightProjectile;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.blocks.VetheaBlocks;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.divinerpgextended.vethea.DreamItem;
import com.divinerpgextended.vethea.HiveTimer;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.WeaponKind;

/**
 * Lady Luna, the last boss of the Vethea nightmare. Three phases by health:
 * <ol>
 * <li>she walks and fights in melee - hurt only by Vethean melee weapons;</li>
 * <li>she flies around her home point and pulls staff shots to herself - hurt only by Vethean bows and staves;</li>
 * <li>she makes lunar explosions flare under the players (a mark first) - hurt only by the Vethean cannon.</li>
 * </ol>
 * Everyone nearby gets Lunar Shards on her death: at the infusion altar an Arksiane weapon and shards make her weapon.
 */
public class EntityLadyLuna extends EntityDivineRPGBoss {

    /** Lunar Shards for everyone within this many blocks on her death. */
    public static final int SHARDS = 3, SHARD_AREA = 48;
    private static final String HOME = "dreLunaHome", MARKS = "dreLunaMarks";

    private int deathTicks;

    public EntityLadyLuna(World var1) {
        super(var1);
        addAttackingAI();
        this.setSize(1.25F, 3.9F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(net.divinerpg.entities.base.EntityStats.ladyLunaHealth);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(net.divinerpg.entities.base.EntityStats.ladyLunaDamage);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(net.divinerpg.entities.base.EntityStats.ladyLunaSpeed);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(net.divinerpg.entities.base.EntityStats.ladyLunaFollowRange);
    }

    /** Phase 1..3 by health (the client knows it too: the wings of the second phase). */
    public int phase() {
        float f = getHealth() / getMaxHealth();
        return f > 2F / 3 ? 1 : f > 1F / 3 ? 2 : 3;
    }

    /** Whether a hit of this weapon kind hurts her in this phase (foreign weapons and bare hands never do). */
    public static boolean hurts(int phase, WeaponKind kind) {
        if (kind == null) return false;
        switch (phase) {
            case 1: return kind.group() == 0;
            case 2: return kind == WeaponKind.BOW || kind == WeaponKind.STAFF;
            default: return kind == WeaponKind.CANNON;
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;

        if (this.ticksExisted % 5 == 0) {
            for (int x = (int) this.posX - 2; x < (int) this.posX + 2; x++) {
                for (int y = (int) this.boundingBox.minY; y < (int) this.boundingBox.minY + 4; y++) {
                    for (int z = (int) this.posZ - 2; z < (int) this.posZ + 2; z++) {
                        if (this.worldObj.getBlock(x, y, z).getMaterial() == Material.leaves || this.worldObj.getBlock(x, y, z).getMaterial() == Material.wood) this.worldObj.setBlockToAir(x, y, z);
                    }
                }
            }
        }

        int ax = (int) Math.round(this.posX) - 1, ay = MathHelper.floor_double(this.posY), az = (int) Math.round(this.posZ) - 1;
        if (this.worldObj.getBlock(ax, ay - 1, az).isOpaqueCube() && this.worldObj.getBlock(ax, ay, az) == Blocks.air) this.worldObj.setBlock(ax, ay, az, VetheaBlocks.lunicAcid);

        if (getHealth() <= 0) return;
        NBTTagCompound data = getEntityData();
        if (!data.hasKey(HOME)) data.setIntArray(HOME, new int[] { (int) this.posX, (int) this.posY, (int) this.posZ });
        int phase = phase();
        if (phase == 2) {
            fly(data.getIntArray(HOME));
            pullStaffShots();
        } else if (phase == 3) lunarExplosions();
    }

    // ---------------------------------------------------------------- phase 2: flight, staff shots home in on her

    private void fly(int[] home) {
        NBTTagCompound t = getEntityData();
        double wx = t.getDouble("dreWpX"), wy = t.getDouble("dreWpY"), wz = t.getDouble("dreWpZ");
        int cool = t.getInteger("dreWpCool") - 1;
        double dx = wx - this.posX, dy = wy - this.posY, dz = wz - this.posZ, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (cool <= 0 || d < 1.5 || !t.hasKey("dreWpX")) { // a new waypoint often and sharply
            wx = home[0] + (this.rand.nextDouble() * 2 - 1) * 12;
            wy = home[1] + 4 + this.rand.nextDouble() * 7;
            wz = home[2] + (this.rand.nextDouble() * 2 - 1) * 12;
            t.setDouble("dreWpX", wx);
            t.setDouble("dreWpY", wy);
            t.setDouble("dreWpZ", wz);
            cool = 10 + this.rand.nextInt(25);
            dx = wx - this.posX;
            dy = wy - this.posY;
            dz = wz - this.posZ;
            d = Math.max(0.1, Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        t.setInteger("dreWpCool", cool);
        getNavigator().clearPathEntity();
        this.motionX += dx / d * 0.12;
        this.motionY += dy / d * 0.12 + 0.08; // cancels the fall
        this.motionZ += dz / d * 0.12;
        double v = Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
        if (v > 0.7) {
            this.motionX *= 0.7 / v;
            this.motionY *= 0.7 / v;
            this.motionZ *= 0.7 / v;
        }
        this.fallDistance = 0;
        this.renderYawOffset = this.rotationYaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90;
        if (this.ticksExisted % 4 == 0) ((WorldServer) this.worldObj).func_147487_a("fireworksSpark", this.posX, this.posY + 1.2, this.posZ, 2, 0.4, 0.2, 0.4, 0.01);
    }

    private void pullStaffShots() {
        for (Object o : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(32, 24, 32))) {
            Entity p = (Entity) o;
            if (!(p instanceof EntityBouncingProjectile) && !(p instanceof EntityEvernightProjectile)) continue;
            double v = Math.sqrt(p.motionX * p.motionX + p.motionY * p.motionY + p.motionZ * p.motionZ);
            double dx = this.posX - p.posX, dy = this.posY + this.height / 2 - p.posY, dz = this.posZ - p.posZ, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 0.1 || v < 0.05) continue;
            p.motionX = p.motionX * 0.6 + dx / d * v * 0.4;
            p.motionY = p.motionY * 0.6 + dy / d * v * 0.4;
            p.motionZ = p.motionZ * 0.6 + dz / d * v * 0.4;
            p.velocityChanged = true;
        }
    }

    // ---------------------------------------------------------------- phase 3: lunar explosions under the players

    private void lunarExplosions() {
        NBTTagCompound t = getEntityData();
        WorldServer ws = (WorldServer) this.worldObj;
        List<double[]> marks = new ArrayList<double[]>();
        int[] raw = t.getIntArray(MARKS); // x*8, y*8, z*8, explosion tick
        for (int i = 0; i + 3 < raw.length; i += 4) marks.add(new double[] { raw[i] / 8.0, raw[i + 1] / 8.0, raw[i + 2] / 8.0, raw[i + 3] });
        for (Iterator<double[]> it = marks.iterator(); it.hasNext();) {
            double[] m = it.next();
            if (this.ticksExisted >= m[3]) {
                this.worldObj.newExplosion(this, m[0], m[1], m[2], 3.0F, false, false);
                it.remove();
            } else if (this.ticksExisted % 3 == 0) ws.func_147487_a("witchMagic", m[0], m[1] + 0.3, m[2], 6, 0.6, 0.1, 0.6, 0);
        }
        if (this.ticksExisted % 50 == 0) { // a mark under every player nearby, the explosion 1.5 s later
            for (Object o : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(24, 12, 24)))
                marks.add(new double[] { ((EntityPlayer) o).posX, ((EntityPlayer) o).boundingBox.minY, ((EntityPlayer) o).posZ, this.ticksExisted + 30 });
            this.worldObj.playSoundAtEntity(this, "mob.wither.shoot", 1.0F, 1.4F);
        }
        int[] out = new int[marks.size() * 4];
        for (int i = 0; i < marks.size(); i++) {
            double[] m = marks.get(i);
            out[i * 4] = (int) (m[0] * 8);
            out[i * 4 + 1] = (int) (m[1] * 8);
            out[i * 4 + 2] = (int) (m[2] * 8);
            out[i * 4 + 3] = (int) m[3];
        }
        t.setIntArray(MARKS, out);
    }

    @Override
    protected float getSoundVolume() {
        return 0.7F;
    }

    @Override
    protected String getLivingSound() {
        switch (this.rand.nextInt(3)) {
            case 0:
                return Sounds.ladyLuna1.getPrefixedName();
            case 1:
                return Sounds.ladyLuna2.getPrefixedName();
            case 2:
                return Sounds.ladyLuna3.getPrefixedName();
            default:
                return null;
        }
    }

    @Override
    protected String getHurtSound() {
        return Sounds.ladyLunaHurt.getPrefixedName();
    }

    @Override
    protected String getDeathSound() {
        return getHurtSound();
    }

    /** Explosions (her own lunar ones too) never hurt her; anything else only the weapon kind of the current phase. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float par2) {
        if (source.isExplosion()) return false;
        if (!this.worldObj.isRemote) {
            int phase = phase();
            if (!hurts(phase, WeaponKind.of(source))) {
                if (source.getEntity() instanceof EntityPlayer && this.ticksExisted % 10 == 0) Nightmare.hint((EntityPlayer) source.getEntity(), "luna_" + phase);
                return false;
            }
        }
        return super.attackEntityFrom(source, par2);
    }

    @Override
    public boolean attackEntityAsMob(Entity e) {
        int dam = (int) EntityStats.ladyLunaDamage;

        boolean var4 = e.attackEntityFrom(DamageSource.causeMobDamage(this), dam);
        if (var4) {
            this.worldObj.createExplosion(this, e.posX, e.posY, e.posZ, 2, false);
            this.motionX *= 0.6D;
            this.motionZ *= 0.6D;
            int var5 = EnchantmentHelper.getFireAspectModifier(this);
            if (var5 > 0)
                e.setFire(var5 * 4);
        }
        return var4;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.worldObj.isRemote) return;
        for (Object o : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(SHARD_AREA, 32, SHARD_AREA)))
            HiveTimer.give((EntityPlayer) o, DreamItem.stack(DreamItem.LUNAR_SHARD, SHARDS));
    }

    @Override
    protected void dropFewItems(boolean par1, int par2) {
        switch (this.rand.nextInt(6)) {
            case 0:
                this.dropItem(VetheaItems.everbright, 1);
                break;
            case 1:
                this.dropItem(VetheaItems.everfright, 1);
                this.dropItem(VetheaItems.everArrow, 128);
                break;
            case 2:
                this.dropItem(VetheaItems.evernight, 1);
                break;
            case 3:
                this.dropItem(VetheaItems.everlight, 1);
                break;
            case 4:
                this.dropItem(VetheaItems.evernight, 1);
                break;
            case 5:
                this.dropItem(VetheaItems.eversight, 1);
                break;
        }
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

        int var4;
        int var5;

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
    public String mobName() {
        return "Lady Luna";
    }

    @Override
    public String name() {
        return "Lady Luna";
    }

    @Override
    public IChatComponent chat() {
        return null;
    }
}
