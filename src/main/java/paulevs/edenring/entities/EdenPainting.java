package paulevs.edenring.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.paintings.PaintingInfo;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenItems;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class EdenPainting extends HangingEntity {
	private static final EntityDataAccessor<Integer> DATA_RAW_ID = SynchedEntityData.defineId(EdenPainting.class, EntityDataSerializers.INT);
	private PaintingInfo info;
	
	public EdenPainting(EntityType<EdenPainting> entityType, Level level) {
		super(entityType, level);
		this.info = EdenPaintings.getPainting(0);
	}
	
	public EdenPainting(Level level, BlockPos blockPos, Direction direction) {
		this(EdenEntities.LIMPHIUM_PAINTING, level);
		this.pos = blockPos;
		
		AtomicInteger cells = new AtomicInteger();
		List<PaintingInfo> paintings = EdenPaintings.getPaintings().stream().filter(info -> {
			this.info = info;
			this.setDirection(direction);
			int c = info.getCells();
			if (this.survives()) {
				if (c > cells.get()) cells.set(c);
				return true;
			}
			return false;
		}).toList();
		
		paintings = paintings.stream().filter(info -> info.getCells() >= cells.get()).toList();
		
		if (!paintings.isEmpty()) {
			this.info = paintings.get(random.nextInt(paintings.size()));
		}
		
		this.setDirection(direction);
		this.updateData();
	}
	
	public EdenPainting(Level level, BlockPos pos, Direction direction, PaintingInfo info) {
		this(EdenEntities.LIMPHIUM_PAINTING, level);
		this.info = info;
		this.pos = pos;
		this.setDirection(direction);
		this.updateData();
	}
	
	public PaintingInfo getPainting() {
		return info;
	}
	
	private void updateData() {
		this.getEntityData().set(DATA_RAW_ID, info.getRawID());
	}
	
	@Override
	public boolean canCollideWith(Entity entity) {
		return false;
	}
	
	@Override
	public void snapTo(double d, double e, double f, float g, float h) {
		this.setPos(d, e, f);
	}
	
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_RAW_ID, 0);
	}

	@Override
	protected AABB calculateBoundingBox(BlockPos pos, Direction direction) {
		Vec3 center = Vec3.atCenterOf(pos).relative(direction, -0.46875);
		Vec3 start = center.relative(direction.getCounterClockWise(), offsetForPaintingSize(getWidth())).relative(Direction.UP, offsetForPaintingSize(getHeight()));
		double sizeX = direction.getAxis() == Direction.Axis.X ? 0.0625 : getWidth();
		double sizeY = getHeight();
		double sizeZ = direction.getAxis() == Direction.Axis.Z ? 0.0625 : getWidth();
		return AABB.ofSize(start, sizeX, sizeY, sizeZ);
	}

	private static double offsetForPaintingSize(int size) {
		return size % 2 == 0 ? 0.5 : 0.0;
	}
	
	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
		super.onSyncedDataUpdated(entityDataAccessor);
		if (!DATA_RAW_ID.equals(entityDataAccessor)) return;
		info = EdenPaintings.getPainting(this.getEntityData().get(DATA_RAW_ID));
		this.recalculateBoundingBox();
	}
	
	@Override
	public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putString("PaintingInfo", info.getId().toString());
		compoundTag.putInt("Facing", this.getDirection().get2DDataValue());
	}
	
	@Override
	public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		var saved = EdenPaintings.getPainting(Identifier.tryParse(compoundTag.getStringOr("PaintingInfo", "")));
        if (saved != null) this.info = saved;
		this.setDirection(Direction.from2DDataValue(compoundTag.getIntOr("Facing", 0)));
		this.updateData();
	}
	
	@Override
	public void dropItem(net.minecraft.server.level.ServerLevel world, @Nullable Entity entity) {
		if (!world.getGameRules().get(GameRules.ENTITY_DROPS)) {
			return;
		}
		this.playSound(SoundEvents.PAINTING_BREAK, 1.0f, 1.0f);
		if (entity instanceof Player) {
			Player player = (Player)entity;
			if (player.getAbilities().instabuild) {
				return;
			}
		}
		this.spawnAtLocation(world, EdenItems.LIMPHIUM_PAINTING);
	}
	
	@Override
	public ItemStack getPickResult() {
		return new ItemStack(EdenItems.LIMPHIUM_PAINTING);
	}
	
	@Override
	public void playPlacementSound() {
		this.playSound(SoundEvents.PAINTING_PLACE, 1.0f, 1.0f);
	}
	
	public int getWidth() {
		return info == null ? 1 : info.getWidth() / 16;
	}

	public int getHeight() {
		return info == null ? 1 : info.getHeight() / 16;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
		return new ClientboundAddEntityPacket(this, this.getDirection().get3DDataValue(), this.getPos());
	}
	
	@Override
	public void recreateFromPacket(ClientboundAddEntityPacket packet) {
		super.recreateFromPacket(packet);
		this.setDirection(Direction.from3DDataValue(packet.getData()));
	}
}
