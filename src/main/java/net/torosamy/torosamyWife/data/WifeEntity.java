package net.torosamy.torosamyWife.data;

import me.libraryaddict.disguise.DisguiseAPI;

//import me.libraryaddict.disguise.disguisetypes.DisguiseRunnable;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Husk;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.persistence.PersistentDataType;

public class WifeEntity extends Husk {
    private final Player owner;
    
    private final PlayerDisguise disguise;
    
    private final String name;
    
    public WifeEntity(String name, Player player, PlayerDisguise disguise) {
        super(EntityType.HUSK, ((CraftWorld) player.getLocation().getWorld()).getHandle());

        this.owner = player;
        
        this.name = name;
        
        this.getBukkitEntity().getPersistentDataContainer().set(
                new NamespacedKey(TorosamyWife.instance, this.owner.getName()), 
                PersistentDataType.BOOLEAN, 
                true
        );
        
        this.setBaby(true);
        
        this.setSilent(true);
        
        this.persist = true;
        
        this.disguise = disguise;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
        return true;
    }

    public boolean spawn() {
        for (WifeEntity entity : WifeAPI.findWifeEntityByNamespace(this.owner.getName())) {
            entity.remove();
        }
        
        Location loc = this.owner.getLocation();
        
        this.setPosRaw(loc.getX(), loc.getY(), loc.getZ());
        
        DisguiseAPI.disguiseToAll(this.getBukkitEntity(), disguise);

        return ((CraftWorld) loc.getWorld()).getHandle().addFreshEntity(this, SpawnReason.CUSTOM);
    }
    

    public boolean isInOwnerWorld() {
        return this.getBukkitEntity().getWorld().getName().equals(this.owner.getWorld().getName());
    }
    
    public void teleportToOwner() {
        this.getBukkitEntity().teleport(owner.getLocation());
    }
    
    public Player getFollower() {
        return this.owner;
    }

    public boolean exists() {
        CraftEntity entity = this.getBukkitEntity();
        
        if (!entity.isValid()) {
            return false;
        }
        
        if (entity.isDead()) {
            return false;
        }

        return !this.isRemoved();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.getAvailableGoals().clear();

        this.targetSelector.getAvailableGoals().clear();

        this.goalSelector.addGoal(0, new FloatGoal(this));

        this.goalSelector.addGoal(1, new FollowPlayerGoal(this));
        
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }
    
    
    public void remove() {
        this.getBukkitEntity().remove();
        DisguiseAPI.undisguiseToAll(this.getBukkitEntity());
    }


    public String getConfigName() {
        return name;
    }
}
