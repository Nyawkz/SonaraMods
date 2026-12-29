package dev.sonara.bizarre.registry;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.entity.StandEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public final class ModEntities {
 public static final DeferredRegister<EntityType<?>> ENTITY_TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,SonarasBizarreAdventure.MOD_ID);
 public static final Supplier<EntityType<StandEntity>> STAND=ENTITY_TYPES.register("stand",()->EntityType.Builder.<StandEntity>of(StandEntity::new,MobCategory.MISC).sized(0.8f,1.95f).clientTrackingRange(64).updateInterval(1).build("stand"));
 private ModEntities(){}
}
