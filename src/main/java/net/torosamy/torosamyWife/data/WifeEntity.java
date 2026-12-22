package net.torosamy.torosamyWife.data;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.api.WifeAPI;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.UUID;


public class WifeEntity {
    public static final NamespacedKey OWNER_KEY = new NamespacedKey(TorosamyWife.getInstance(), "owner");

    public static final NamespacedKey WIFE_KEY = new NamespacedKey(TorosamyWife.getInstance(), "wife");

    // 每个 tick 的期望位移（move-speed 为 1 时约等于每秒 5.6 格）
    private static final double BASE_STEP = 0.28D;

    private static final double GROUND_COMPENSATION = 1.8D;

    private static final double AIR_COMPENSATION = 1.1D;

    private static final double JUMP_VELOCITY = 0.42D;

    // 被卡住多少 tick 后兜底传送
    private static final int STUCK_TICKS = 40;

    private final Player owner;

    private final String configName;

    private final Component displayName;

    private final ResolvableProfile profile;

    private Mannequin entity;

    private Location lastLocation;

    private int stuckTicks;

    public WifeEntity(String configName, Player owner, ResolvableProfile profile, Component displayName) {
        this.configName = configName;

        this.owner = owner;

        this.profile = profile;

        this.displayName = displayName;
    }

    public boolean spawn() {
        Location location = this.owner.getLocation();

        World world = location.getWorld();

        if (world == null) {
            return false;
        }

        WifeAPI.removeWifeEntities(this.owner.getUniqueId());

        Mannequin mannequin;

        try {
            mannequin = world.spawn(location, Mannequin.class);
        } catch (Throwable throwable) {
            TorosamyWife.getInstance().getLogger().warning("无法生成人偶实体: " + throwable.getMessage());

            return false;
        }

        mannequin.setProfile(this.profile);

        // 人偶的 description 默认会显示 "NPC"，这里用空组件顶掉它
        mannequin.setDescription(Component.empty());

        mannequin.customName(this.displayName);

        mannequin.setCustomNameVisible(true);

        mannequin.setImmovable(false);

        mannequin.setGravity(true);

        mannequin.setPersistent(false);

        mannequin.setInvulnerable(true);

        mannequin.setSilent(true);

        mannequin.setCollidable(false);

        mannequin.setGlowing(false);

        mannequin.getPersistentDataContainer().set(OWNER_KEY, PersistentDataType.STRING, this.owner.getUniqueId().toString());

        mannequin.getPersistentDataContainer().set(WIFE_KEY, PersistentDataType.STRING, this.configName);

        this.entity = mannequin;

        return true;
    }

    // 每 tick 调用：用速度驱动人偶真正"走"过去，而不是直接传送
    public void tick() {
        if (!this.exists()) {
            return;
        }

        Location target = this.owner.getLocation();

        World ownerWorld = target.getWorld();

        if (ownerWorld == null || !this.isInOwnerWorld()) {
            return;
        }

        Location current = this.entity.getLocation();

        int teleportDistance = value(ConfigUtil.mainConfig.teleportDistance, 16);

        // 只剩"走丢了"的兜底，正常跟随不会触发
        if (current.distanceSquared(target) > (double) teleportDistance * teleportDistance) {
            this.teleportToOwner();

            this.resetStuck(current);

            return;
        }

        Vector offset = target.toVector().subtract(current.toVector());

        double offsetY = offset.getY();

        offset.setY(0);

        double flatDistance = offset.length();

        int stopDistance = value(ConfigUtil.mainConfig.stopDistance, 3);

        Vector velocity = this.entity.getVelocity();

        boolean moving = false;

        if (flatDistance > stopDistance) {
            Vector direction = offset.clone().normalize();

            double speed = value(ConfigUtil.mainConfig.moveSpeed, 1) * BASE_STEP;

            double step = Math.min(speed, flatDistance - stopDistance);

            // 服务端每 tick 会按摩擦衰减速度，这里补偿一下，让实际位移接近 step
            double compensation = this.entity.isOnGround() ? GROUND_COMPENSATION : AIR_COMPENSATION;

            velocity.setX(direction.getX() * step * compensation);

            velocity.setZ(direction.getZ() * step * compensation);

            this.entity.setRotation(yawOf(direction), 0.0F);

            moving = true;
        } else {
            velocity.setX(0.0D);

            velocity.setZ(0.0D);

            this.lookAtOwner();
        }

        boolean flying = this.owner.isFlying() || this.owner.isGliding();

        boolean verticalFollow = flying || Math.abs(offsetY) > 1.2D;

        if (verticalFollow) {
            // 主人在空中（飞行 / 鞘翅 / 高低差较大）时关掉重力，用速度贴合高度
            this.entity.setGravity(false);

            velocity.setY(clamp(offsetY * 0.25D, -0.5D, 0.5D));
        } else {
            this.entity.setGravity(true);

            // 前方有 1 格高的台阶就跳一下，代替原版 AI 的自动上台阶
            if (moving && this.entity.isOnGround() && this.blockedAhead(current, velocity)) {
                velocity.setY(JUMP_VELOCITY);
            }
        }

        this.entity.setVelocity(velocity);

        this.updateStuckState(current, moving);
    }

    private boolean blockedAhead(Location current, Vector velocity) {
        Vector flat = new Vector(velocity.getX(), 0.0D, velocity.getZ());

        if (flat.lengthSquared() < 1.0E-4D) {
            return false;
        }

        Location front = current.clone().add(flat.normalize().multiply(0.7D));

        Block feet = front.getBlock();

        Block head = feet.getRelative(BlockFace.UP);

        Block above = head.getRelative(BlockFace.UP);

        if (feet.isPassable()) {
            return false;
        }

        return head.isPassable() && above.isPassable();
    }

    private void resetStuck(Location location) {
        this.stuckTicks = 0;

        this.lastLocation = location;
    }

    private void updateStuckState(Location current, boolean moving) {
        if (!moving) {
            this.stuckTicks = 0;

            this.lastLocation = current;

            return;
        }

        boolean stuck = this.lastLocation != null
                && this.lastLocation.getWorld() == current.getWorld()
                && this.lastLocation.distanceSquared(current) < 0.0004D;

        this.stuckTicks = stuck ? this.stuckTicks + 1 : 0;

        this.lastLocation = current;

        // 连续约两秒几乎没有位移，说明真的被卡住了，兜底传送
        if (this.stuckTicks > STUCK_TICKS) {
            this.teleportToOwner();

            this.stuckTicks = 0;
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void lookAtOwner() {
        Vector direction = this.owner.getEyeLocation().toVector()
                .subtract(this.entity.getEyeLocation().toVector());

        double horizontal = Math.sqrt(direction.getX() * direction.getX() + direction.getZ() * direction.getZ());

        float yaw = yawOf(direction);

        float pitch = (float) -Math.toDegrees(Math.atan2(direction.getY(), horizontal));

        this.entity.setRotation(yaw, pitch);
    }

    private static float yawOf(Vector direction) {
        return (float) Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
    }

    private static int value(Integer integer, int defaultValue) {
        return integer == null ? defaultValue : integer;
    }

    public boolean isInOwnerWorld() {
        if (this.entity == null) {
            return false;
        }

        return this.entity.getWorld().equals(this.owner.getWorld());
    }

    public void teleportToOwner() {
        if (this.entity == null) {
            return;
        }

        this.entity.teleport(this.owner.getLocation());
    }

    public Player getFollower() {
        return this.owner;
    }

    public UUID getOwnerId() {
        return this.owner.getUniqueId();
    }

    public boolean exists() {
        if (this.entity == null) {
            return false;
        }

        return this.entity.isValid() && !this.entity.isDead();
    }

    public void remove() {
        if (this.entity == null) {
            return;
        }

        Mannequin mannequin = this.entity;

        this.entity = null;

        mannequin.remove();
    }

    public String getConfigName() {
        return this.configName;
    }
}

