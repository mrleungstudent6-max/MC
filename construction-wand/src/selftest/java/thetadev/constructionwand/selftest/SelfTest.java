package thetadev.constructionwand.selftest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//#if MC >= 260100
import net.minecraft.world.item.ItemStackTemplate;
//#endif
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//#if !FABRIC
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
//#endif
//#if FABRIC
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import thetadev.constructionwand.fabric.HandlerItemStorage;
//#elseif NEOFORGE
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
//#if MC >= 260100
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//#endif
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import thetadev.constructionwand.neoforge.HandlerCapability;
//#else
//#if MC < 12106
import net.minecraftforge.common.MinecraftForge;
//#endif
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
//#endif
import thetadev.constructionwand.ConstructionWand;
import thetadev.constructionwand.basics.ModStats;
import thetadev.constructionwand.basics.option.WandOptions;
import thetadev.constructionwand.config.Config;
import thetadev.constructionwand.config.ConfigServer;
import thetadev.constructionwand.items.ModItems;
import thetadev.constructionwand.network.PacketQueryUndo;
import thetadev.constructionwand.network.PacketServerConfig;
import thetadev.constructionwand.network.PacketUndoBlocks;
import thetadev.constructionwand.network.PacketWandOption;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Runs on a dedicated server right after start, writes selftest-result.txt and stops the server */
public final class SelfTest
{
    private static final StringBuilder REPORT = new StringBuilder();
    private static int passed;
    private static int failed;

    private static ServerLevel world;
    private static ServerPlayer player;
    /** Every test gets its own column in the sky */
    private static BlockPos base = new BlockPos(8, 150, 8);

    private static volatile boolean denyPlace;
    private static volatile boolean denyBreak;

    private SelfTest() {
    }

    private interface Test
    {
        void run() throws Exception;
    }

    public static void install() {
        if(ConstructionWand.instance.platform.isClient()) {
            SelfTestClient.install();
            return;
        }
        //#if FABRIC
        ServerLifecycleEvents.SERVER_STARTED.register(SelfTest::start);
        PlayerBlockBreakEvents.BEFORE.register((w, p, pos, state, be) -> !denyBreak);
        //#elseif NEOFORGE
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> start(e.getServer()));
        NeoForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if(denyPlace) e.setCanceled(true);
        });
        //#if MC >= 260100
        NeoForge.EVENT_BUS.addListener((BreakBlockEvent e) -> {
        //#else
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
        //#endif
            if(denyBreak) e.setCanceled(true);
        });
        //#else
        //#if MC >= 12106
        ServerStartedEvent.BUS.addListener(e -> start(e.getServer()));
        BlockEvent.EntityPlaceEvent.BUS.addListener((java.util.function.Predicate<BlockEvent.EntityPlaceEvent>) e -> denyPlace);
        BlockEvent.BreakEvent.BUS.addListener((java.util.function.Predicate<BlockEvent.BreakEvent>) e -> denyBreak);
        //#else
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> start(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if(denyPlace) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if(denyBreak) e.setCanceled(true);
        });
        //#endif
        //#endif
    }

    // --- Framework ---

    private static void test(String name, Test test) {
        try {
            for(Config.Entry<?> e : ConfigServer.CONFIG.entries()) reset(e);
            denyPlace = denyBreak = false;
            base = base.offset(0, 0, 16);
            world.getChunk(base);
            clear();
            player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            player.getInventory().clearContent();
            sneak(false);
            player.setPos(base.getX() + 0.5, base.getY() + 4, base.getZ() + 0.5);
            player.fallDistance = 0;
            ConstructionWand.instance.undoHistory.removePlayer(player);
            test.run();
            passed++;
            REPORT.append("PASS ").append(name).append('\n');
        } catch(Throwable t) {
            failed++;
            REPORT.append("FAIL ").append(name).append(": ").append(t).append('\n');
            ConstructionWand.LOGGER.error("Self test failed: {}", name, t);
        } finally {
            clear();
        }
    }

    private static <T> void reset(Config.Entry<T> e) {
        e.set(e.def);
    }

    private static void clear() {
        for(BlockPos pos : BlockPos.betweenClosed(base.offset(-7, -4, -7), base.offset(7, 8, 7))) {
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
        }
    }

    private static void eq(Object expected, Object actual, String what) {
        if(!expected.equals(actual)) throw new AssertionError(what + ": expected " + expected + ", got " + actual);
    }

    private static void check(boolean condition, String what) {
        if(!condition) throw new AssertionError(what);
    }

    // --- Helpers ---

    private static void sneak(boolean sneak) {
        player.setShiftKeyDown(sneak);
        player.setPose(sneak ? Pose.CROUCHING : Pose.STANDING);
    }

    /** Square platform around base */
    private static void platform(int radius, BlockState state) {
        for(BlockPos pos : BlockPos.betweenClosed(base.offset(-radius, 0, -radius), base.offset(radius, 0, radius))) {
            world.setBlock(pos, state, 2 | 16);
        }
    }

    private static int countBlocks(Block block) {
        int n = 0;
        for(BlockPos pos : BlockPos.betweenClosed(base.offset(-7, -4, -7), base.offset(7, 8, 7))) {
            if(world.getBlockState(pos).is(block)) n++;
        }
        return n;
    }

    private static int countInv(Item item) {
        int n = 0;
        for(int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if(stack.is(item)) n += stack.getCount();
        }
        return n;
    }

    private static ItemStack hold(Item wand, Item... cores) {
        ItemStack stack = new ItemStack(wand);
        for(Item core : cores) {
            new WandOptions(stack).addUpgrade((thetadev.constructionwand.api.IWandUpgrade) core);
            new WandOptions(stack).cores.setValueString(BuiltInRegistries.ITEM.getKey(core).toString());
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player.getItemInHand(InteractionHand.MAIN_HAND);
    }

    private static void give(ItemStack stack) {
        // Slot 0 holds the wand
        for(int i = 1; i < 36; i++) {
            if(player.getInventory().getItem(i).isEmpty()) {
                player.getInventory().setItem(i, stack);
                return;
            }
        }
    }

    private static void use(BlockPos pos, Direction face) {
        ItemStack wand = player.getItemInHand(InteractionHand.MAIN_HAND);
        Vec3 hit = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        wand.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, pos, false)));
    }

    private static void useOnTop() {
        use(base, Direction.UP);
    }

    private static CraftingInput grid(String pattern, Object... key) {
        List<ItemStack> items = new ArrayList<>();
        for(char c : pattern.toCharArray()) {
            ItemStack stack = ItemStack.EMPTY;
            for(int i = 0; i < key.length; i += 2) {
                if((char) key[i] == c) stack = key[i + 1] instanceof ItemStack s ? s : new ItemStack((Item) key[i + 1]);
            }
            items.add(stack);
        }
        int width = (int) Math.sqrt(items.size());
        return CraftingInput.of(width, width, items);
    }

    private static ItemStack craft(CraftingInput input) {
        //#if MC >= 12102
        var recipes = world.getServer().getRecipeManager();
        //#else
        var recipes = world.getRecipeManager();
        //#endif
        return recipes.getRecipeFor(RecipeType.CRAFTING, input, world)
                //#if MC >= 260100
                .map(holder -> holder.value().assemble(input))
                //#else
                .map(holder -> holder.value().assemble(input, world.registryAccess()))
                //#endif
                .orElse(ItemStack.EMPTY);
    }

    private static ItemStack shulker(ItemStack... content) {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(content)));
        return box;
    }

    private static ItemStack bundle(ItemStack... content) {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        //#if MC >= 260100
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(java.util.Arrays.stream(content).map(ItemStackTemplate::fromNonEmptyStack).toList()));
        //#else
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(content)));
        //#endif
        return bundle;
    }

    // --- Tests ---

    private static void start(MinecraftServer server) {
        try {
            world = server.overworld();
            //#if FABRIC
            player = FakePlayer.get(world, new GameProfile(UUID.randomUUID(), "wandtest"));
            //#else
            // A real player object without a client. Forge has no fake player, NeoForge's has no channel.
            GameProfile profile = new GameProfile(UUID.randomUUID(), "wandtest");
            player = new ServerPlayer(server, world, profile, ClientInformation.createDefault());
            Connection connection = new Connection(PacketFlow.SERVERBOUND);
            new EmbeddedChannel(connection);
            new ServerGamePacketListenerImpl(server, connection, player, CommonListenerCookie.createInitial(profile, false));
            //#endif
            runAll();
        } catch(Throwable t) {
            failed++;
            REPORT.append("FAIL setup: ").append(t).append('\n');
            ConstructionWand.LOGGER.error("Self test setup failed", t);
        }
        for(Config.Entry<?> e : ConfigServer.CONFIG.entries()) reset(e);
        ConfigServer.CONFIG.save();
        REPORT.append("RESULT passed=").append(passed).append(" failed=").append(failed).append('\n');
        ConstructionWand.LOGGER.info("Self test\n{}", REPORT);
        try {
            Files.writeString(Path.of("selftest-result.txt"), REPORT);
        } catch(java.io.IOException e) {
            ConstructionWand.LOGGER.error("Could not write result", e);
        }
        server.halt(false);
    }

    private static void runAll() {
        test("registry", () -> {
            for(Item item : ModItems.wands()) eq("constructionwand", BuiltInRegistries.ITEM.getKey(item).getNamespace(), "namespace");
            for(Item item : ModItems.cores()) eq("constructionwand", BuiltInRegistries.ITEM.getKey(item).getNamespace(), "namespace");
            check(BuiltInRegistries.CUSTOM_STAT.containsKey(ModStats.USE_WAND), "stat missing");
        });
        test("recipes", () -> {
            Object[][] wands = {{Items.COBBLESTONE, ModItems.WAND_STONE}, {Items.IRON_INGOT, ModItems.WAND_IRON},
                    {Items.DIAMOND, ModItems.WAND_DIAMOND}, {Items.NETHER_STAR, ModItems.WAND_INFINITY}};
            for(Object[] w : wands) {
                String pattern = "  X # #  ";
                //#if MC >= 12111
                // The original pattern is used by spears now
                if(w[0] != Items.NETHER_STAR) pattern = " XX # #  ";
                //#endif
                check(craft(grid(pattern, 'X', w[0], '#', Items.STICK)).is((Item) w[1]), "recipe for " + w[1]);
            }
            check(craft(grid(" #X#O#X# ", 'O', Items.FEATHER, 'X', Items.GOLD_INGOT, '#', Items.GLASS_PANE)).is(ModItems.CORE_ANGEL), "angel core recipe");
            check(craft(grid(" #X#O#X# ", 'O', Items.DIAMOND_BLOCK, 'X', Items.DIAMOND_PICKAXE, '#', Items.GLASS_PANE)).is(ModItems.CORE_DESTRUCTION), "destruction core recipe");
        });
        test("upgrade recipe", () -> {
            ItemStack wand = craft(grid("WC  ", 'W', ModItems.WAND_IRON, 'C', ModItems.CORE_ANGEL));
            check(wand.is(ModItems.WAND_IRON), "no result");
            check(new WandOptions(wand).hasUpgrade((thetadev.constructionwand.api.IWandUpgrade) ModItems.CORE_ANGEL), "core not installed");
            check(craft(grid("WC  ", 'W', wand, 'C', ModItems.CORE_ANGEL)).isEmpty(), "core installed twice");
            check(!craft(grid("WC  ", 'W', wand, 'C', ModItems.CORE_DESTRUCTION)).isEmpty(), "second core refused");
            check(craft(grid("WC  ", 'W', ModItems.WAND_STONE, 'C', ModItems.CORE_ANGEL)).isEmpty(), "stone wand is not upgradeable");
            ConfigServer.CONFIG.entry("wands.iron_wand.upgradeable");
            ((Config.BoolEntry) ConfigServer.CONFIG.entry("wands.iron_wand.upgradeable")).set(false);
            check(craft(grid("WC  ", 'W', ModItems.WAND_IRON, 'C', ModItems.CORE_ANGEL)).isEmpty(), "toggle has no effect");
        });
        test("construction: places, uses items and durability", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            ItemStack wand = hold(ModItems.WAND_STONE);
            give(new ItemStack(Items.STONE, 64));
            useOnTop();
            eq(18, countBlocks(Blocks.STONE), "blocks");
            check(world.getBlockState(base.offset(1, 1, 1)).is(Blocks.STONE), "corner not placed");
            eq(55, countInv(Items.STONE), "items left");
            eq(9, wand.getDamageValue(), "damage");
        });
        test("construction: wand limit", () -> {
            platform(3, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_STONE);
            give(new ItemStack(Items.STONE, 64));
            useOnTop();
            eq(49 + 9, countBlocks(Blocks.STONE), "blocks");
            clear();
            platform(3, Blocks.STONE.defaultBlockState());
            ((Config.IntEntry) ConfigServer.CONFIG.entry("wands.stone_wand.limit")).set(20);
            useOnTop();
            eq(49 + 20, countBlocks(Blocks.STONE), "blocks with changed limit");
        });
        test("construction: runs out of items", () -> {
            platform(2, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 5));
            useOnTop();
            eq(25 + 5, countBlocks(Blocks.STONE), "blocks");
            eq(0, countInv(Items.STONE), "items left");
            useOnTop();
            eq(30, countBlocks(Blocks.STONE), "blocks out of thin air");
        });
        test("construction: side face", () -> {
            for(int y = 0; y < 3; y++) world.setBlock(base.above(y), Blocks.STONE.defaultBlockState(), 2);
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            use(base, Direction.EAST);
            for(int y = 0; y < 3; y++) check(world.getBlockState(base.above(y).east()).is(Blocks.STONE), "missing at " + y);
            eq(6, countBlocks(Blocks.STONE), "blocks");
        });
        test("option: restriction", () -> {
            platform(2, Blocks.STONE.defaultBlockState());
            ItemStack wand = hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            new PacketWandOption("lock", "northsouth", false).handle(player);
            eq(WandOptions.LOCK.NORTHSOUTH, new WandOptions(wand).lock.get(), "option");
            useOnTop();
            eq(25 + 5, countBlocks(Blocks.STONE), "blocks");
            check(world.getBlockState(base.offset(0, 1, 2)).is(Blocks.STONE), "wrong direction");
        });
        test("option: match", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            world.setBlock(base.east(), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            ItemStack wand = hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            useOnTop();
            check(world.getBlockState(base.east().above()).isAir(), "similar mode extended other block");
            new WandOptions(wand).match.set(WandOptions.MATCH.ANY);
            for(BlockPos pos : BlockPos.betweenClosed(base.offset(-1, 1, -1), base.offset(1, 1, 1))) world.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            useOnTop();
            check(world.getBlockState(base.east().above()).is(Blocks.STONE), "any mode skipped other block");
        });
        test("option: similar blocks list", () -> {
            platform(1, Blocks.DIRT.defaultBlockState());
            world.setBlock(base.east(), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.DIRT, 64));
            useOnTop();
            check(world.getBlockState(base.east().above()).is(Blocks.DIRT), "grass is similar to dirt");
            clear();
            platform(1, Blocks.STONE.defaultBlockState());
            world.setBlock(base.east(), Blocks.ANDESITE.defaultBlockState(), 2);
            ConfigServer.SIMILAR_BLOCKS.set(List.of("minecraft:stone;minecraft:andesite"));
            give(new ItemStack(Items.STONE, 64));
            useOnTop();
            check(world.getBlockState(base.east().above()).is(Blocks.STONE), "changed list has no effect");
        });
        test("option: replace", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            world.setBlock(base.east().above(), Blocks.WATER.defaultBlockState(), 2 | 16);
            ItemStack wand = hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            new WandOptions(wand).replace.set(false);
            useOnTop();
            check(world.getBlockState(base.east().above()).is(Blocks.WATER), "replaced water");
            new WandOptions(wand).replace.set(true);
            useOnTop();
            use(base.east(), Direction.UP);
            check(world.getBlockState(base.east().above()).is(Blocks.STONE), "water not replaced");
        });
        test("option: direction", () -> {
            BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
            platform(1, stairs);
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.OAK_STAIRS, 64));
            useOnTop();
            eq(18, countBlocks(Blocks.OAK_STAIRS), "blocks");
            eq(Direction.WEST, world.getBlockState(base.above()).getValue(BlockStateProperties.HORIZONTAL_FACING), "facing");
        });
        test("option: random", () -> {
            platform(2, Blocks.STONE.defaultBlockState());
            ItemStack wand = hold(ModItems.WAND_IRON);
            new WandOptions(wand).random.set(true);
            give(new ItemStack(Items.OAK_PLANKS, 64));
            give(new ItemStack(Items.COBBLESTONE, 64));
            useOnTop();
            eq(25, countBlocks(Blocks.OAK_PLANKS) + countBlocks(Blocks.COBBLESTONE), "blocks");
            eq(128 - 25, countInv(Items.OAK_PLANKS) + countInv(Items.COBBLESTONE), "items left");
        });
        test("offhand priority", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_BLOCK, 16));
            useOnTop();
            eq(9, countBlocks(Blocks.GOLD_BLOCK), "blocks");
            eq(7, player.getOffhandItem().getCount(), "items left");
        });
        test("undo", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            useOnTop();
            eq(55, countInv(Items.STONE), "items after placing");
            sneak(true);
            new PacketQueryUndo(true).handle(player);
            ConfigServer.ENABLE_UNDO.set(false);
            check(!ConstructionWand.instance.undoHistory.isUndoActive(player), "undo toggle has no effect");
            ConfigServer.ENABLE_UNDO.set(true);
            use(base.above(), Direction.UP);
            eq(9, countBlocks(Blocks.STONE), "blocks after undo");
            eq(64, countInv(Items.STONE), "items after undo");
        });
        test("undo history size", () -> {
            platform(0, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            ConfigServer.UNDO_HISTORY.set(1);
            use(base, Direction.EAST);
            use(base, Direction.WEST);
            sneak(true);
            new PacketQueryUndo(true).handle(player);
            use(base.west(), Direction.WEST);
            eq(2, countBlocks(Blocks.STONE), "after first undo");
            use(base.east(), Direction.EAST);
            eq(2, countBlocks(Blocks.STONE), "after second undo");
        });
        test("angel core", () -> {
            platform(0, Blocks.STONE.defaultBlockState());
            world.setBlock(base.west(), Blocks.STONE.defaultBlockState(), 2);
            hold(ModItems.WAND_IRON, ModItems.CORE_ANGEL);
            give(new ItemStack(Items.STONE, 64));
            use(base, Direction.EAST);
            check(world.getBlockState(base.west(2)).is(Blocks.STONE), "not placed behind the row");
            eq(3, countBlocks(Blocks.STONE), "blocks");
            ConfigServer.ENABLE_ANGEL.set(false);
            use(base, Direction.EAST);
            eq(3, countBlocks(Blocks.STONE), "blocks with disabled core");
        });
        test("angel core: mid air", () -> {
            ItemStack wand = hold(ModItems.WAND_IRON, ModItems.CORE_ANGEL);
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STONE, 4));
            player.setXRot(0);
            wand.use(world, player, InteractionHand.MAIN_HAND);
            eq(1, countBlocks(Blocks.STONE), "blocks");
            player.fallDistance = 20;
            player.setYRot(180);
            wand.use(world, player, InteractionHand.MAIN_HAND);
            eq(1, countBlocks(Blocks.STONE), "blocks while falling");
            ConfigServer.ANGEL_FALLING.set(true);
            wand.use(world, player, InteractionHand.MAIN_HAND);
            eq(2, countBlocks(Blocks.STONE), "blocks while falling with AngelFalling");
        });
        test("destruction core", () -> {
            platform(2, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON, ModItems.CORE_DESTRUCTION);
            ConfigServer.ENABLE_DESTRUCTION.set(false);
            useOnTop();
            eq(25, countBlocks(Blocks.STONE), "blocks with disabled core");
            ConfigServer.ENABLE_DESTRUCTION.set(true);
            useOnTop();
            eq(25 - 9, countBlocks(Blocks.STONE), "blocks");
            sneak(true);
            new PacketQueryUndo(true).handle(player);
            use(base.offset(2, 0, 2), Direction.UP);
            eq(25, countBlocks(Blocks.STONE), "blocks after undo");
            eq(0, countInv(Items.STONE), "items after undo");
        });
        test("construction core toggle", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            ConfigServer.ENABLE_CONSTRUCTION.set(false);
            useOnTop();
            eq(9, countBlocks(Blocks.STONE), "blocks");
        });
        test("containers: shulker box", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            ItemStack box = shulker(new ItemStack(Items.DIAMOND), new ItemStack(Items.STONE, 32));
            give(box);
            ConfigServer.ENABLE_CONTAINERS.set(false);
            useOnTop();
            eq(9, countBlocks(Blocks.STONE), "blocks with disabled containers");
            ConfigServer.ENABLE_CONTAINERS.set(true);
            useOnTop();
            eq(18, countBlocks(Blocks.STONE), "blocks");
            NonNullList<ItemStack> content = NonNullList.withSize(27, ItemStack.EMPTY);
            box.get(DataComponents.CONTAINER).copyInto(content);
            check(content.get(0).is(Items.DIAMOND), "other content lost");
            eq(23, content.get(1).getCount(), "items left in box");
        });
        test("containers: bundle", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            ItemStack bundle = bundle(new ItemStack(Items.STONE, 5), new ItemStack(Items.DIAMOND, 3));
            give(bundle);
            useOnTop();
            eq(9 + 5, countBlocks(Blocks.STONE), "blocks");
            eq(bundle(new ItemStack(Items.DIAMOND, 3)).get(DataComponents.BUNDLE_CONTENTS), bundle.get(DataComponents.BUNDLE_CONTENTS), "bundle content");
        });
        //#if FABRIC || NEOFORGE
        test("containers: loader item API", () -> {
            //#if FABRIC
            HandlerItemStorage handler = new HandlerItemStorage();
            //#else
            HandlerCapability handler = new HandlerCapability();
            //#endif
            ItemStack stone = new ItemStack(Items.STONE);
            give(shulker(new ItemStack(Items.STONE, 32), new ItemStack(Items.STONE, 8)));
            check(handler.matches(player, stone, player.getInventory().getItem(1)), "shulker box not found");
            eq(40, handler.countItems(player, stone, player.getInventory().getItem(1)), "count");
            eq(0, handler.useItems(player, stone, player.getInventory().getItem(1), 10), "not taken");
            eq(30, handler.countItems(player, stone, player.getInventory().getItem(1)), "count after taking");
            eq(5, handler.useItems(player, stone, player.getInventory().getItem(1), 35), "not taken, too many");
            check(!handler.matches(player, stone, new ItemStack(Items.STICK)), "stick is not a container");
        });
        //#endif
        test("durability config", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            ItemStack wand = hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            eq(250, wand.getMaxDamage(), "default durability");
            ((Config.IntEntry) ConfigServer.CONFIG.entry("wands.iron_wand.durability")).set(5);
            eq(5, wand.getMaxDamage(), "configured durability");
            useOnTop();
            eq(9 + 5, countBlocks(Blocks.STONE), "blocks");
            check(player.getMainHandItem().isEmpty(), "wand should be broken");
            eq(59, countInv(Items.STONE), "items left");
        });
        test("infinity wand in creative mode", () -> {
            player.gameMode.changeGameModeForPlayer(GameType.CREATIVE);
            platform(3, Blocks.STONE.defaultBlockState());
            ItemStack wand = hold(ModItems.WAND_INFINITY);
            check(!wand.isDamageableItem(), "infinity wand can be damaged");
            useOnTop();
            eq(98, countBlocks(Blocks.STONE), "blocks");
            ConfigServer.LIMIT_CREATIVE.set(10);
            use(base.above(), Direction.UP);
            eq(108, countBlocks(Blocks.STONE), "blocks with changed limit");
        });
        test("maximum range", () -> {
            platform(5, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_DIAMOND);
            give(new ItemStack(Items.STONE, 64));
            give(new ItemStack(Items.STONE, 64));
            ConfigServer.MAX_RANGE.set(2);
            useOnTop();
            eq(121 + 25, countBlocks(Blocks.STONE), "blocks");
        });
        test("tile entity list", () -> {
            platform(0, Blocks.CHEST.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.CHEST, 64));
            ConfigServer.TE_LIST.set(List.of("minecraft:chest"));
            useOnTop();
            eq(1, countBlocks(Blocks.CHEST), "blacklisted");
            ConfigServer.TE_WHITELIST.set(true);
            useOnTop();
            eq(2, countBlocks(Blocks.CHEST), "whitelisted");
        });
        test("protection events", () -> {
            platform(1, Blocks.STONE.defaultBlockState());
            hold(ModItems.WAND_IRON);
            give(new ItemStack(Items.STONE, 64));
            //#if !FABRIC
            denyPlace = true;
            useOnTop();
            eq(9, countBlocks(Blocks.STONE), "placed although the event was cancelled");
            eq(64, countInv(Items.STONE), "items");
            // Forge and NeoForge also fire this event for everything that changes while an item is used
            denyPlace = false;
            //#endif
            hold(ModItems.WAND_IRON, ModItems.CORE_DESTRUCTION);
            denyBreak = true;
            useOnTop();
            eq(9, countBlocks(Blocks.STONE), "destroyed although the event was cancelled");
            denyBreak = false;
            useOnTop();
            eq(0, countBlocks(Blocks.STONE), "blocks");
        });
        test("config file", () -> {
            Path file = ConstructionWand.instance.platform.configDir().resolve(ConfigServer.CONFIG.fileName);
            check(Files.exists(file), "not created");
            ConfigServer.ENABLE_ANGEL.set(false);
            ConfigServer.MAX_RANGE.set(-5);
            eq(0, ConfigServer.MAX_RANGE.get(), "range limit");
            ConfigServer.MAX_RANGE.set(42);
            ConfigServer.TE_LIST.set(List.of("a:b", "c"));
            ConfigServer.CONFIG.save();
            for(Config.Entry<?> e : ConfigServer.CONFIG.entries()) reset(e);
            ConfigServer.CONFIG.load(file.getParent());
            eq(false, ConfigServer.ENABLE_ANGEL.get(), "boolean");
            eq(42, ConfigServer.MAX_RANGE.get(), "integer");
            eq(List.of("a:b", "c"), ConfigServer.TE_LIST.get(), "list");

            Files.writeString(file, "{\"features\": {\"Undo\": \"maybe\"}, \"misc\": {\"MaxRange\": 7}}");
            ConfigServer.CONFIG.load(file.getParent());
            eq(true, ConfigServer.ENABLE_UNDO.get(), "wrong type falls back to default");
            eq(7, ConfigServer.MAX_RANGE.get(), "partial file");
            Files.writeString(file, "{ broken");
            ConfigServer.CONFIG.load(file.getParent());
            eq("{ broken", Files.readString(file), "broken file has to be kept");
        });
        test("config sync", () -> {
            ConfigServer.ENABLE_UNDO.set(false);
            String json = PacketServerConfig.current().json();
            ConfigServer.ENABLE_UNDO.set(true);
            ConfigServer.CONFIG.applyRemote(json);
            eq(false, ConfigServer.ENABLE_UNDO.get(), "remote value");
            ConfigServer.CONFIG.clearRemote();
            eq(true, ConfigServer.ENABLE_UNDO.get(), "local value");
        });
        test("packets", () -> {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            PacketWandOption option = new PacketWandOption("lock", "vertical", true);
            PacketWandOption.CODEC.encode(buf, option);
            eq(option, PacketWandOption.CODEC.decode(buf), "wand option");
            PacketUndoBlocks undo = new PacketUndoBlocks(Set.of(new BlockPos(1, -2, 3), new BlockPos(-30000000, 319, 5)));
            PacketUndoBlocks.CODEC.encode(buf, undo);
            eq(undo.undoBlocks(), PacketUndoBlocks.CODEC.decode(buf).undoBlocks(), "undo blocks");
            PacketUndoBlocks.CODEC.encode(buf, new PacketUndoBlocks(Collections.emptySet()));
            check(PacketUndoBlocks.CODEC.decode(buf).undoBlocks().isEmpty(), "empty undo blocks");
            PacketServerConfig.CODEC.encode(buf, PacketServerConfig.current());
            eq(PacketServerConfig.current(), PacketServerConfig.CODEC.decode(buf), "server config");
            PacketQueryUndo.CODEC.encode(buf, new PacketQueryUndo(true));
            eq(new PacketQueryUndo(true), PacketQueryUndo.CODEC.decode(buf), "query undo");
            eq(0, buf.readableBytes(), "bytes left");
            // Nonsense from a modified client must not crash the server
            hold(ModItems.WAND_IRON);
            new PacketWandOption("nope", "x", true).handle(player);
            new PacketWandOption("lock", "x", false).handle(player);
            new PacketWandOption("cores", "constructionwand:core_angel", false).handle(player);
            eq("constructionwand:default", new WandOptions(player.getMainHandItem()).cores.getValueString(), "core that is not installed");
        });
    }
}
