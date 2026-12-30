package net.crystalnexus.guide;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static net.crystalnexus.init.CrystalnexusModItems.*;

/** Suggested projects, independent of the exact recipes installed by a pack. */
public enum Milestone {
    IRON(IRON_HAMMER, "machine_frame_advancement"),
    STEAM(STEAM_ENGINE),
    ALLOY(CRYSTALIZED_ALLOY, "crystal_alloy_advancement"),
    ORES(CRYSTAL_CRUSHER),
    PARTS(PARTS_ASSEMBLER),
    MINING(NODE_MINER),

    CHLOROPHYTE(CHLOROPHYTE_INGOT, "chlorophyte_advancement"),
    CHIPS(BLANK_CHIP, "first_circuit"),
    INVERTIUM(INVERTIUM_INGOT, "inverted_advancement"),
    CHEMISTRY(FLUID_CHEMICAL_REACTION_CHAMBER),
    UPGRADES(ACCELERATION_UPGRADE),
    DRONES(UNIVERSAL_DRONE),
    BOARDS(PRINTED_CIRCUIT_BOARD, "printed_electronics"),

    AZURINE(TITANIUM_INGOT),
    CARBON(CARBON_COMPOSITE),
    FERROSTEEL(TITANIUM_CARBIDE_INGOT),
    MATTER(EE_MATTER, "ee_matter_advancement"),
    OIL(DISTILLATION_TOWER),
    TURBINES(INDUSTRIAL_TURBINE),
    NUCLEAR(REACTOR_COMPUTER, "reactor_advancement"),

    TRANSMUTATION(MATTER_TRANSMUTATION_TABLE, "matter_trans_advancement"),
    MOTORS(TITANIUM_CARBIDE_ELECTRIC_MOTOR, "precision_motor"),
    PRECISION(OMEGA_CHIP, "precision_electronics"),
    BEAMS(PARTICLE_ACCELERATOR_CONTROLLER),
    ASSEMBLY(ASSEMBLY_LINE_CONTROLLER),
    RECYCLING(INDUSTRIAL_CENTRIFUGE, "heavy_separation"),
    QUARRYING(QUARRY),

    DARK(DARK_MATTER),
    OBSIDRAX(TUNGSTEN),
    METEORITES(METEORITE_ALLOY),
    HYPER(HYPER_MACHINE_FRAME),
    STORAGE(DEPOT_CONTROLLER),
    PLASMA(PLASMA_GENERATOR_CONTROLLER),
    COMETS(COMET_FORGE_CONTROLLER),

    COMPRESSION(SINGULARITY_COMPRESSOR, "compressor_advancement"),
    GRAVITY(GRAVITATIONAL_ARRAY_CONTROLLER),
    STARS(YELLOW_DWARF_STAR),
    STABILIZER(STELLAR_STABILIZER, "stellar_stabilization"),
    ZERO(ZERO_POINT, "zero_point_advancement"),
    SIMULATION(SOLAR_SIMULATOR_CONTROLLER),
    SOLAR(SOLAR_ENGINE_CONTROLLER);

    public record Branch(Milestone from, Milestone goal) {}
    public record Stage(String key, List<Milestone> path, List<Branch> branches) {
        public Component title() { return Component.translatable("guide.crystalnexus.stage." + key); }
        public boolean contains(Milestone goal) {
            return path.contains(goal) || branches.stream().anyMatch(b -> b.goal == goal);
        }
    }

    public static final List<Stage> STAGES = List.of(
        new Stage("start", List.of(IRON, STEAM, ALLOY, ORES),
            List.of(new Branch(ALLOY, PARTS), new Branch(ORES, MINING))),
        new Stage("electronics", List.of(CHLOROPHYTE, CHIPS, INVERTIUM, CHEMISTRY),
            List.of(new Branch(CHIPS, UPGRADES), new Branch(CHIPS, DRONES), new Branch(CHEMISTRY, BOARDS))),
        new Stage("industry", List.of(AZURINE, CARBON, FERROSTEEL, MATTER),
            List.of(new Branch(AZURINE, OIL), new Branch(AZURINE, TURBINES), new Branch(FERROSTEEL, NUCLEAR))),
        new Stage("factory", List.of(TRANSMUTATION, MOTORS, PRECISION, BEAMS),
            List.of(new Branch(TRANSMUTATION, ASSEMBLY), new Branch(MOTORS, QUARRYING), new Branch(PRECISION, RECYCLING),
                new Branch(BEAMS, PLASMA))),
        new Stage("space", List.of(DARK, OBSIDRAX, METEORITES, HYPER),
            List.of(new Branch(DARK, STORAGE), new Branch(OBSIDRAX, COMPRESSION), new Branch(HYPER, COMETS))),
        new Stage("stellar", List.of(GRAVITY, STARS, STABILIZER, ZERO),
            List.of(new Branch(STARS, SIMULATION), new Branch(STARS, SOLAR)))
    );
    private static final List<Milestone> PATH = STAGES.stream().flatMap(stage -> stage.path.stream()).toList();

    private final ItemLike item;
    private final String advancement;
    private final String key;

    Milestone(ItemLike item) { this(item, null); }
    Milestone(ItemLike item, String advancement) {
        this.item = item;
        this.advancement = advancement;
        key = "guide.crystalnexus.goal." + name().toLowerCase(Locale.ROOT);
    }

    public ItemStack icon() { return new ItemStack(item); }
    public Component title() { return Component.translatable(key); }
    public Component tip() { return Component.translatable(key + ".tip"); }
    public Stage stage() { return STAGES.stream().filter(s -> s.contains(this)).findFirst().orElseThrow(); }

    public Milestone next() {
        if (this == ZERO) return null;
        for (Branch branch : stage().branches) if (branch.goal == this) return branch.from.next();
        return PATH.get(PATH.indexOf(this) + 1);
    }

    // A late arrival shouldn't be sent back to make an iron hammer. Side projects never gate the path.
    public static Milestone suggested(Set<Milestone> discovered) {
        for (Milestone goal : PATH.reversed()) {
            if (discovered.contains(goal)) return goal == ZERO ? ZERO : goal.next();
        }
        return IRON;
    }

    static boolean hasSeen(ServerPlayer player, ItemLike target) {
        var item = target.asItem();
        var stats = player.getStats();
        return player.getInventory().contains(stack -> stack.is(item))
            || stats.getValue(Stats.ITEM_CRAFTED, item) > 0
            || stats.getValue(Stats.ITEM_USED, item) > 0
            || stats.getValue(Stats.ITEM_PICKED_UP, item) > 0;
    }

    public static EnumSet<Milestone> discovered(ServerPlayer player) {
        var result = EnumSet.noneOf(Milestone.class);
        for (Milestone goal : values()) {
            if (hasSeen(player, goal.item)) {
                result.add(goal);
            } else if (goal.advancement != null) {
                var holder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("crystalnexus", goal.advancement));
                if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) result.add(goal);
            }
        }
        return result;
    }
}
