package com.tuusuario.bossmod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class VehiculoHibridoEntity extends Entity {
    private static final EntityDataAccessor<Boolean> MODO_VUELO =
            SynchedEntityData.defineId(VehiculoHibridoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUBIENDO =
            SynchedEntityData.defineId(VehiculoHibridoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BAJANDO =
            SynchedEntityData.defineId(VehiculoHibridoEntity.class, EntityDataSerializers.BOOLEAN);

    private static final Vec3[] ASIENTOS = new Vec3[]{
            new Vec3(-0.425, 0.35, -0.22),
            new Vec3( 0.425, 0.35, -0.22),
            new Vec3(-0.468, 0.35,  0.95),
            new Vec3( 0.468, 0.35,  0.95)
    };

    private float velocidadActual = 0.0f;
    private float velocidadVertical = 0.0f;
    public float rotacionHelice = 0.0f;
    public float rotacionRuedas = 0.0f;
    private boolean subiendoInput = false;
    private boolean bajandoInput = false;

    public VehiculoHibridoEntity(EntityType<?> type, Level world) {
        super(type, world);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(MODO_VUELO, false);
        builder.define(SUBIENDO, false);
        builder.define(BAJANDO, false);
    }

    public boolean isModoVuelo() {
        return this.entityData.get(MODO_VUELO);
    }

    public void alternarModo(Player piloto) {
        boolean nuevoModo = !isModoVuelo();
        this.entityData.set(MODO_VUELO, nuevoModo);
        this.velocidadVertical = 0.0f;
        setInputsVerticales(false, false);

        if (!this.level().isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 1.0f, nuevoModo ? 1.4f : 0.8f);
            piloto.sendSystemMessage(Component.literal(nuevoModo
                    ? "§b[Vehiculo] Modo VUELO activado (W/A/S/D + X subir / C bajar)"
                    : "§a[Vehiculo] Modo RUEDA activado (W/A/S/D)"));
        }
    }

    public void setInputsVerticales(boolean subir, boolean bajar) {
        this.subiendoInput = subir;
        this.bajandoInput = bajar;
        if (!this.level().isClientSide()) {
            this.entityData.set(SUBIENDO, subir);
            this.entityData.set(BAJANDO, bajar);
        }
    }

    public boolean isSubiendo() {
        return this.level().isClientSide() ? this.entityData.get(SUBIENDO) : this.subiendoInput;
    }

    public boolean isBajando() {
        return this.level().isClientSide() ? this.entityData.get(BAJANDO) : this.bajandoInput;
    }

    @Override
    public boolean isNoGravity() {
        return isModoVuelo();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        this.resetFallDistance();
        return false;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide()) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker instanceof Player player && player.getAbilities().instabuild) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ITEM_BREAK.value(), SoundSource.NEUTRAL, 1.0f, 1.0f);
            this.discard();
            return true;
        }
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 4;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity primero = this.getFirstPassenger();
        return primero instanceof LivingEntity living ? living : null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        int index = this.getPassengers().indexOf(passenger);
        if (index < 0 || index >= ASIENTOS.length) return;

        Vec3 offsetLocal = ASIENTOS[index];
        float rad = -this.getYRot() * Mth.DEG_TO_RAD;
        double rotX = offsetLocal.x * Mth.cos(rad) - offsetLocal.z * Mth.sin(rad);
        double rotZ = offsetLocal.x * Mth.sin(rad) + offsetLocal.z * Mth.cos(rad);

        moveFunction.accept(passenger,
                this.getX() + rotX,
                this.getY() + offsetLocal.y,
                this.getZ() + rotZ);
        passenger.resetFallDistance();
    }

    @Override
    public void tick() {
        super.tick();

        this.resetFallDistance();
        for (Entity passenger : this.getPassengers()) {
            passenger.resetFallDistance();
        }

        LivingEntity piloto = getControllingPassenger();
        boolean enVuelo = isModoVuelo();
        boolean subir = isSubiendo();
        boolean bajar = isBajando();

        if (piloto instanceof Player player) {
            float adelante = player.zza;
            float lado = player.xxa;

            if (Math.abs(lado) > 0.01f) {
                float factorGiro = enVuelo ? 3.5f : (Math.abs(velocidadActual) > 0.05f ? 3.8f : 1.5f);
                this.setYRot(this.getYRot() - lado * factorGiro);
            }

            float velMax = enVuelo ? 1.25f : 0.9f;
            if (adelante > 0.01f) {
                velocidadActual = Mth.clamp(velocidadActual + 0.05f, -velMax * 0.5f, velMax);
            } else if (adelante < -0.01f) {
                velocidadActual = Mth.clamp(velocidadActual - 0.05f, -velMax * 0.5f, velMax);
            } else {
                velocidadActual *= enVuelo ? 0.93f : 0.86f;
            }

            if (enVuelo) {
                if (subir && !bajar) {
                    velocidadVertical = Mth.clamp(velocidadVertical + 0.08f, -0.6f, 0.45f);
                } else if (bajar && !subir) {
                    velocidadVertical = Mth.clamp(velocidadVertical - 0.08f, -0.45f, 0.6f);
                } else {
                    velocidadVertical = 0.0f;
                }
            }
        } else {
            if (!this.level().isClientSide() && (subiendoInput || bajandoInput)) {
                setInputsVerticales(false, false);
            }
            velocidadActual *= 0.85f;
            if (enVuelo) {
                velocidadVertical = 0.0f;
            }
        }

        if (!enVuelo) {
            velocidadVertical = this.onGround() ? -0.05f : Math.max(velocidadVertical - 0.08f, -1.5f);
        }

        Vec3 direccion = Vec3.directionFromRotation(0, this.getYRot());
        Vec3 movimiento = new Vec3(
                direccion.x * velocidadActual,
                velocidadVertical,
                direccion.z * velocidadActual
        );

        this.move(MoverType.SELF, movimiento);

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
    public float maxUpStep() {
        return isModoVuelo() ? 0.5f : 1.1f;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entityTrackerEntry) {
        return new ClientboundAddEntityPacket(this, entityTrackerEntry);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.entityData.set(MODO_VUELO, input.getBooleanOr("ModoVuelo", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putBoolean("ModoVuelo", isModoVuelo());
    }
}
