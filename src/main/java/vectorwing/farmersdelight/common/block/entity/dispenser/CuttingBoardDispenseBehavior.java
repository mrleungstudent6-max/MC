package vectorwing.farmersdelight.common.block.entity.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Uses the dispensed item as a tool when the dispenser faces a Cutting Board.
 * <p>
 * 26.4: dispenser behaviours are data-driven lists ({@code DataComponents.DISPENSE_BEHAVIOR} pointing into the
 * {@code dispense_behavior} registry). This behaviour is registered as the type {@code farmersdelight:cutting_board}
 * so data packs can reference it, and {@link #prependTo(List)} lets a {@code DispenserBlock#getDispenseMethods} hook
 * put it in front of every item's own behaviours (upstream applied it to any item facing a cutting board).
 * When the dispenser does not face a cutting board it returns {@code failure()}, so the next behaviour in the list runs.
 */
public class CuttingBoardDispenseBehavior implements DispenseBehavior
{
	public static final CuttingBoardDispenseBehavior INSTANCE = new CuttingBoardDispenseBehavior();
	public static final MapCodec<CuttingBoardDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
	public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "cutting_board");

	private CuttingBoardDispenseBehavior() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, TYPE_ID, MAP_CODEC);
	}

	/**
	 * Returns {@code behaviors} with this behaviour in front, if the config option is enabled.
	 */
	public static List<DispenseBehavior> prependTo(List<DispenseBehavior> behaviors) {
		if (!Configuration.ENABLE_DISPENSER_TOOLS_CUTTING_BOARD.get() || behaviors.contains(INSTANCE)) {
			return behaviors;
		}
		List<DispenseBehavior> result = new ArrayList<>(behaviors.size() + 1);
		result.add(INSTANCE);
		result.addAll(behaviors);
		return result;
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		ServerLevel level = source.level();
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof CuttingBoardBlock) || !(level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard)) {
			// Not targeted at a cutting board: let vanilla / other behaviours handle the item.
			return DispenseResult.failure();
		}
		if (!cuttingBoard.isEmpty() && cuttingBoard.processStoredItemUsingTool(dispensed, null)) {
			return DispenseResult.success(dispensed);
		}
		// Facing a cutting board but nothing to process: upstream kept the item and played the failure sound.
		return DispenseResult.stoppingFailure();
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
