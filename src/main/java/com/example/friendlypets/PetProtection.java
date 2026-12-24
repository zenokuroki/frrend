package com.example.friendlypets;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AreaEffectCloud;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;
import java.lang.reflect.Method;

@Mod.EventBusSubscriber(modid = FriendlyPets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PetProtection {
    private PetProtection() {}

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        // The server is authoritative. No client-side mod is required.
        if (event.getEntity().level().isClientSide()) return;

        Entity attacker = getResponsibleAttacker(event.getSource().getEntity());
        if (!(attacker instanceof Player)) return;

        // Any entity with a registered owner is protected, regardless of who owns it.
        if (getOwnerId(event.getEntity()) != null) {
            event.setCanceled(true);
        }
    }

    private static Entity getResponsibleAttacker(Entity attacker) {
        // Resolve arrows, tridents, and other standard projectile entities to their shooter.
        if (attacker instanceof Projectile projectile) {
            Entity owner = projectile.getOwner();
            if (owner != null) return owner;
        }
        // Lingering/area-effect clouds can retain the player who created them.
        if (attacker instanceof AreaEffectCloud cloud) {
            LivingEntity owner = cloud.getOwner();
            if (owner != null) return owner;
        }
        return attacker;
    }

    private static UUID getOwnerId(Entity entity) {
        if (entity instanceof OwnableEntity ownable) {
            UUID owner = ownable.getOwnerUUID();
            if (owner != null) return owner;
        }

        // Goety servants implement com.Polarice3.Goety.api.entities.IOwned.
        // Use reflection so Goety remains an optional dependency.
        for (Class<?> type = entity.getClass(); type != null; type = type.getSuperclass()) {
            for (Class<?> iface : type.getInterfaces()) {
                UUID owner = readGoetyOwner(iface, entity);
                if (owner != null) return owner;
            }
        }
        return null;
    }

    private static UUID readGoetyOwner(Class<?> iface, Entity entity) {
        for (Class<?> parent : iface.getInterfaces()) {
            UUID owner = readGoetyOwner(parent, entity);
            if (owner != null) return owner;
        }
        if (!iface.getName().equals("com.Polarice3.Goety.api.entities.IOwned")) return null;
        try {
            Method method = iface.getMethod("getOwnerId");
            Object value = method.invoke(entity);
            return value instanceof UUID uuid ? uuid : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }
}
