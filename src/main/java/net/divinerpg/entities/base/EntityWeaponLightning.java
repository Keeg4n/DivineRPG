package net.divinerpg.entities.base;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * Lightning summoned by a weapon (Storm Sword, Serenade Striker). A plain lightning bolt set blocks on fire around the strike
 * (griefing anyone's base, protected or not), burned dropped loot and experience and hit the player who summoned it. This one
 * puts out the fire it lit (fire that was there before stays) and is not allowed to strike its caster, items or experience
 * ({@link net.divinerpg.utils.events.EventLightning}).
 */
public class EntityWeaponLightning extends EntityLightningBolt {

    private static final ThreadLocal<boolean[]> BEFORE = new ThreadLocal<boolean[]>();

    /** The player who summoned the lightning; null - unknown. */
    public final EntityPlayer caster;

    public EntityWeaponLightning(World w, double x, double y, double z, EntityPlayer caster) {
        super(snapshot(w, x, y, z), x, y, z); // the vanilla constructor already places fire
        unfire(w, x, y, z, BEFORE.get());
        BEFORE.remove();
        this.caster = caster;
    }

    @Override
    public void onUpdate() {
        boolean[] was = worldObj.isRemote ? null : fire(worldObj, posX, posY, posZ);
        super.onUpdate(); // places fire again on every flash
        unfire(worldObj, posX, posY, posZ, was);
    }

    private static World snapshot(World w, double x, double y, double z) {
        BEFORE.set(w == null || w.isRemote ? null : fire(w, x, y, z));
        return w;
    }

    /** Where fire burns in the 3x3x3 cube around the point (lightning places fire only there). */
    private static boolean[] fire(World w, double x, double y, double z) {
        boolean[] f = new boolean[27];
        int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z), i = 0;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++)
            f[i++] = w.blockExists(bx + dx, by + dy, bz + dz) && w.getBlock(bx + dx, by + dy, bz + dz) == Blocks.fire;
        return f;
    }

    /** Puts out fire that was not there before the lightning. */
    private static void unfire(World w, double x, double y, double z, boolean[] was) {
        if (was == null || w == null || w.isRemote) return;
        int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z), i = 0;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            if (!was[i++] && w.blockExists(bx + dx, by + dy, bz + dz) && w.getBlock(bx + dx, by + dy, bz + dz) == Blocks.fire)
                w.setBlockToAir(bx + dx, by + dy, bz + dz);
        }
    }
}
