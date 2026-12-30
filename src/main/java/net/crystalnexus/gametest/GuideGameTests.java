package net.crystalnexus.gametest;

import io.netty.buffer.Unpooled;
import net.crystalnexus.guide.GuideMachine;
import net.crystalnexus.guide.Milestone;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.network.OpenFieldGuide;
import net.crystalnexus.processing.MachineTier;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@GameTestHolder("crystalnexus_bootstrap")
@PrefixGameTestTemplate(false)
public final class GuideGameTests {
    @GameTest(template = "zero_point")
    public static void guideShowsBuildableMachinesByTier(GameTestHelper helper) {
        var level = helper.getLevel();
        var outputs = new HashSet<Item>();
        for (var recipe : level.getRecipeManager().getRecipes()) {
            if (recipe.id().getNamespace().equals("crystalnexus")) {
                outputs.add(recipe.value().getResultItem(level.registryAccess()).getItem());
            }
        }
        var listed = new HashSet<Item>();
        for (var tier : MachineTier.values()) {
            var choices = GuideMachine.inTier(tier);
            helper.assertTrue(!choices.isEmpty() && !GuideMachine.frame(tier).isEmpty(), "Missing tier " + tier);
            for (var machine : choices) {
                var icon = machine.icon();
                helper.assertTrue(!icon.isEmpty() && listed.add(icon.getItem()), "Missing or duplicate machine " + machine);
                helper.assertTrue(outputs.contains(icon.getItem()), "No recipe for " + machine);
            }
        }
        for (var goal : Milestone.values()) {
            helper.assertTrue(listed.contains(GuideMachine.forGoal(goal).icon().getItem()), "Missing project for " + goal);
        }
        var materials = java.util.List.of(Milestone.IRON, Milestone.ALLOY, Milestone.CHLOROPHYTE, Milestone.INVERTIUM,
            Milestone.AZURINE, Milestone.CARBON, Milestone.FERROSTEEL, Milestone.OBSIDRAX, Milestone.HYPER);
        for (var tier : MachineTier.values()) {
            helper.assertTrue(GuideMachine.forGoal(materials.get(tier.level())).tier() == tier, "Open builds for " + tier);
        }
        helper.assertTrue(GuideMachine.forGoal(Milestone.CHIPS).example().is(CrystalnexusModItems.BLANK_CHIP.get()),
            "Show the blank chip made by the first press");
        helper.assertTrue(GuideMachine.INVERTIUM_CRUSHER.tier() == MachineTier.TITANIUM, "Legacy crusher belongs to Azurine");

        var packet = new OpenFieldGuide(EnumSet.of(Milestone.ALLOY), EnumSet.allOf(GuideMachine.class));
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        try {
            OpenFieldGuide.STREAM_CODEC.encode(buffer, packet);
            helper.assertTrue(packet.equals(OpenFieldGuide.STREAM_CODEC.decode(buffer)), "Keep all discoveries when opening");
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void fieldGuideCoversTheWholePath(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipe = level.getRecipeManager().byKey(ResourceLocation.parse("crystalnexus:field_guide")).orElseThrow();
        helper.assertTrue(recipe.value().getResultItem(level.registryAccess()).is(CrystalnexusModItems.FIELD_GUIDE.get()),
            "Guide must be craftable");

        var all = EnumSet.noneOf(Milestone.class);
        var goal = Milestone.IRON;
        for (var stage : Milestone.STAGES) {
            for (var step : stage.path()) {
                helper.assertTrue(goal == step && all.add(step), "Next must follow the main path across stages");
                goal = step.next();
            }
            for (var branch : stage.branches()) {
                helper.assertTrue(stage.path().contains(branch.from()) && all.add(branch.goal()),
                    "Side projects must branch from this stage");
                helper.assertTrue(branch.goal().next() == branch.from().next(), "Side projects must lead back to the path");
            }
        }
        helper.assertTrue(all.equals(EnumSet.allOf(Milestone.class)) && goal == null, "Every milestone must be reachable");
        for (var step : all) helper.assertTrue(!step.icon().isEmpty(), "Missing icon for " + step);
        helper.assertTrue(Milestone.suggested(Set.of()) == Milestone.IRON, "Start with iron");
        helper.assertTrue(Milestone.suggested(Set.of(Milestone.ALLOY, Milestone.DRONES)) == Milestone.ORES,
            "Optional discoveries must not skip the main path");
        helper.assertTrue(Milestone.suggested(Set.of(Milestone.MATTER)) == Milestone.TRANSMUTATION,
            "Guide returning players into the next stage");
        helper.assertTrue(Milestone.suggested(Set.of(Milestone.ZERO)) == Milestone.ZERO, "Stay at the final milestone");
        helper.succeed();
    }
}
