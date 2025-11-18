package net.torosamy.torosamyWife.data;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class FollowPlayerGoal extends Goal {
    private final WifeEntity wifeEntity;

    private final float stopDistance = 2.0F;
    

    public FollowPlayerGoal(WifeEntity wifeEntity) {
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.wifeEntity = wifeEntity;
    }


    @Override
    public boolean canUse() {
        Player owner = this.wifeEntity.getFollower();

        if (owner == null || !owner.isOnline()) {
            return false;
        }

        this.wifeEntity.setNoGravity(owner.isFlying());

        Location location = owner.getLocation();

        World ownerWorld = location.getWorld();
        
        if (ownerWorld == null) {
            this.wifeEntity.teleportToOwner();
            return false;
        }

        if (!this.wifeEntity.isInOwnerWorld()) {
            return false;
        }

        int areaSize = ConfigUtil.mainConfig.teleportDistance;
        
        if (this.wifeEntity.distanceToSqr(location.getX(), location.getY(), location.getZ()) >= areaSize * areaSize) {
            this.wifeEntity.teleportToOwner();
            return false;
        }
        
        return true;
    }

    
    @Override
    public void start() {
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.canUse();  
    }

    @Override
    public void stop() {
        this.wifeEntity.getNavigation().stop();
    }
    
    @Override
    public void tick() {
        Player owner = this.wifeEntity.getFollower();
        
        if (owner == null) {
            return;
        }
        
        Location location = owner.getLocation();
        
        double ownerX = location.getX();
        double ownerY = location.getY();
        double ownerZ = location.getZ();

        int areaSize = ConfigUtil.mainConfig.teleportDistance;
        
        if (this.wifeEntity.distanceToSqr(ownerX, ownerY, ownerZ) > areaSize * areaSize) {
             wifeEntity.teleportToOwner();
             return;
        }
        
        int moveSpeed = ConfigUtil.mainConfig.moveSpeed;

        this.wifeEntity.getNavigation().moveTo(ownerX, ownerY, ownerZ, moveSpeed);
    }
}