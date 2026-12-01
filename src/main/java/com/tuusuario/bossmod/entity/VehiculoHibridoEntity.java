package com.tuusuario.bossmod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class VehiculoHibridoEntity extends Entity {
    private static final TrackedData<Boolean> MODO_VUELO =
            DataTracker.registerData(VehiculoHibridoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SUBIENDO =
            DataTracker.registerData(VehiculoHibridoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> BAJANDO =
            DataTracker.registerData(VehiculoHibridoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private static final Vec3d[] ASIENTOS = new Vec3d[]{
            new Vec3d(-0.425, 0.35, -0.22),
            new Vec3d( 0.425, 0.35, -0.22),
            new Vec3d(-0.468, 0.35,  0.95),
            new Vec3d( 0.468, 0.35,  0.95)
    };

    private float velocidadActual = 0.0f;
    private float velocidadVertical = 0.0f;
    public float rotacionHelice = 0.0f;
    public float rotacionRuedas = 0.0f;
    private boolean subiendoInput = false;
    private boolean bajandoInput = false;

    public VehiculoHibridoEntity(EntityType<?> type, World world) {
        super(type, world);
        this.intersectionChecked = true;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(MODO_VUELO, false);
        builder.add(SUBIENDO, false);
        builder.add(BAJANDO, false);
    }

    public boolean isModoVuelo() {
        return this.dataTracker.get(MODO_VUELO);
    }

    public void alternarModo(PlayerEntity piloto) {
        boolean nuevoModo = !isModoVuelo();
        this.dataTracker.set(MODO_VUELO, nuevoModo);
        this.velocidadVertical = 0.0f;
        setInputsVerticales(false, false);

        if (!this.getWorld().isClient) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.NEUTRAL, 1.0f, nuevoModo ? 1.4f : 0.8f);
            piloto.sendMessage(Text.literal(nuevoModo
                    ? "§b[Vehiculo] Modo VUELO activado (W/A/S/D + X subir / C bajar)"
                    : "§a[Vehiculo] Modo RUEDA activado (W/A/S/D)"), true);
        }
    }

    public void setInputsVerticales(boolean subir, boolean bajar) {
        this.subiendoInput = subir;
        this.bajandoInput = bajar;
        if (!this.getWorld().isClient) {
            this.dataTracker.set(SUBIENDO, subir);
            this.dataTracker.set(BAJANDO, bajar);
        }
    }

    public boolean isSubiendo() {
        return this.getWorld().isClient ? this.dataTracker.get(SUBIENDO) : this.subiendoInput;
    }

    public boolean isBajando() {
        return this.getWorld().isClient ? this.dataTracker.get(BAJANDO) : this.bajandoInput;
    }

    @Override
    public boolean hasNoGravity() {
        return isModoVuelo();
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        this.fallDistance = 0.0f;
        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction()) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient) {
            return player.startRiding(this) ? ActionResult.CONSUME : ActionResult.PASS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        Entity attacker = source.getAttacker();
        if (attacker instanceof PlayerEntity player && player.isCreative()) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENTITY_GENERIC_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);
            this.discard();
            return true;
        }
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < 4;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity primero = this.getFirstPassenger();
        return primero instanceof LivingEntity living ? living : null;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
        int index = this.getPassengerList().indexOf(passenger);
        if (index < 0 || index >= ASIENTOS.length) return;

        Vec3d offsetLocal = ASIENTOS[index];
        float rad = -this.getYaw() * MathHelper.RADIANS_PER_DEGREE;
        double rotX = offsetLocal.x * MathHelper.cos(rad) - offsetLocal.z * MathHelper.sin(rad);
        double rotZ = offsetLocal.x * MathHelper.sin(rad) + offsetLocal.z * MathHelper.cos(rad);

        positionUpdater.accept(passenger,
                this.getX() + rotX,
                this.getY() + offsetLocal.y,
                this.getZ() + rotZ);
        passenger.fallDistance = 0.0f;
    }

    @Override
    public void tick() {
        super.tick();

        this.fallDistance = 0.0f;
        for (Entity passenger : this.getPassengerList()) {
            passenger.fallDistance = 0.0f;
        }

        LivingEntity piloto = getControllingPassenger();
        boolean enVuelo = isModoVuelo();
        boolean subir = isSubiendo();
        boolean bajar = isBajando();

        if (piloto instanceof PlayerEntity player) {
            // W / S (adelante / atras) y A / D (girar izquierda / derecha)
            float adelante = player.forwardSpeed;
            float lado = player.sidewaysSpeed;

            if (Math.abs(lado) > 0.01f) {
                float factorGiro = enVuelo ? 3.5f : (Math.abs(velocidadActual) > 0.05f ? 3.8f : 1.5f);
                this.setYaw(this.getYaw() - lado * factorGiro);
            }

            float velMax = enVuelo ? 1.25f : 0.9f;
            if (adelante > 0.01f) {
                velocidadActual = MathHelper.clamp(velocidadActual + 0.05f, -velMax * 0.5f, velMax);
            } else if (adelante < -0.01f) {
                velocidadActual = MathHelper.clamp(velocidadActual - 0.05f, -velMax * 0.5f, velMax);
            } else {
                velocidadActual *= enVuelo ? 0.93f : 0.86f;
            }

            if (enVuelo) {
                if (subir && !bajar) {
                    velocidadVertical = MathHelper.clamp(velocidadVertical + 0.08f, -0.6f, 0.45f);
                } else if (bajar && !subir) {
                    velocidadVertical = MathHelper.clamp(velocidadVertical - 0.08f, -0.45f, 0.6f);
                } else {
                    velocidadVertical = 0.0f;
                }
            }
        } else {
            if (!this.getWorld().isClient && (subiendoInput || bajandoInput)) {
                setInputsVerticales(false, false);
            }
            velocidadActual *= 0.85f;
            if (enVuelo) {
                velocidadVertical = 0.0f;
            }
        }

        if (!enVuelo) {
            velocidadVertical = this.isOnGround() ? -0.05f : Math.max(velocidadVertical - 0.08f, -1.5f);
        }

        Vec3d direccion = Vec3d.fromPolar(0, this.getYaw());
        Vec3d movimiento = new Vec3d(
                direccion.x * velocidadActual,
                velocidadVertical,
                direccion.z * velocidadActual
        );

        this.move(MovementType.SELF, movimiento);

        if (this.verticalCollision) {
            this.velocidadVertical = 0.0f;
        }

        if (enVuelo) {
            this.rotacionHelice = (this.rotacionHelice + 42.0f) % 360.0f;
        } else {
            this.rotacionRuedas = (this.rotacionRuedas + velocidadActual * 45.0f) % 360.0f;
        }
    }

    @Override
    public float getStepHeight() {
        return isModoVuelo() ? 0.5f : 1.1f;
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket(EntityTrackerEntry entityTrackerEntry) {
        return new EntitySpawnS2CPacket(this, entityTrackerEntry);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(MODO_VUELO, nbt.getBoolean("ModoVuelo"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("ModoVuelo", isModoVuelo());
    }
}
