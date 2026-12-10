package vectorwing.farmersdelight.common.event;

/**
 * Upstream {@code VillagerEvents} (VillagerTradesEvent / WandererTradesEvent) has no code equivalent in 26.4:
 * villager and wandering trader trades are data-driven (registries {@code minecraft:villager_trade} and
 * {@code minecraft:trade_set}, selected through {@code #minecraft:<profession>/level_N} villager_trade tags).
 * <p>
 * DONE: the trade data ships under data/ (checked by SelfTest). Layout:
 * <ul>
 *     <li>{@code data/farmersdelight/villager_trade/farmer/1/onion_emerald.json}:
 *     {@code {"wants": {"id": "farmersdelight:onion", "count": 26}, "gives": {"id": "minecraft:emerald"}, "max_uses": 16, "xp": 2, "reputation_discount": 0.05,
 *     "neoforge:conditions": [{"type": "farmersdelight:farmer_trades_enabled"}]}};
 *     likewise {@code farmer/1/tomato_emerald} (tomato, 26, 16 uses, 2 xp), {@code farmer/2/cabbage_emerald} (cabbage, 16, 16 uses, 5 xp),
 *     {@code farmer/2/rice_emerald} (rice, 20, 16 uses, 5 xp).</li>
 *     <li>Tag appends {@code data/minecraft/tags/villager_trade/farmer/level_1.json} and {@code level_2.json} with
 *     {@code {"values": [{"id": "farmersdelight:farmer/1/onion_emerald", "required": false}, ...]}}.</li>
 *     <li>{@code data/farmersdelight/villager_trade/wandering_trader/emerald_cabbage_seeds.json} etc. (cabbage seeds, tomato seeds,
 *     rice, onion): {@code {"wants": {"id": "minecraft:emerald"}, "gives": {"id": "farmersdelight:cabbage_seeds"}, "max_uses": 1, "xp": 12,
 *     "reputation_discount": 0.05, "neoforge:conditions": [{"type": "farmersdelight:wandering_trader_trades_enabled"}]}}
 *     (upstream {@code itemForEmeraldTrade(item, 1, 12)} = 1 emerald, max 1 trade, 12 xp), appended to
 *     {@code data/minecraft/tags/villager_trade/wandering_trader/common.json} with {@code "required": false}.</li>
 * </ul>
 * The two NeoForge loading conditions (evaluated by NeoForge's datapack registry loader) are registered in {@link vectorwing.farmersdelight.common.registry.ModConditionCodecs}.
 */
public final class VillagerEvents
{
	private VillagerEvents() {
	}
}
