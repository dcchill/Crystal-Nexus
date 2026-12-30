package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.CrystalPurifierBlockEntity;
import net.crystalnexus.block.entity.CrystalCrusherBlockEntity;
import net.crystalnexus.block.entity.CircuitPressBlockEntity;
import net.crystalnexus.block.entity.DustSeparatorBlockEntity;
import net.crystalnexus.block.entity.InvertiumSmelterBlockEntity;
import net.crystalnexus.block.entity.RefineryBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.block.entity.SteamChamberBlockEntity;
import net.crystalnexus.block.entity.SteamCollectorBlockEntity;
import net.crystalnexus.block.entity.SteamEngineBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.procedures.CrystalCrusherOnTickUpdateProcedure;
import net.crystalnexus.procedures.CircuitPressOnTickUpdateProcedure;
import net.crystalnexus.procedures.DustSeparatorOnTickUpdateProcedure;
import net.crystalnexus.procedures.InvertiumSmelterOnTickUpdateProcedure;
import net.crystalnexus.procedures.RefineryOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_bootstrap")
@PrefixGameTestTemplate(false)
public final class IndustrialBootstrapGameTests {
    @GameTest(template = "zero_point")
    public static void progressionRecipesLoad(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : new String[] {"iron_hammer_recipe", "iron_machine_frame_recipe",
            "steam_chamber_recipe", "steam_collector_recipe", "steam_engine_recipe",
            "purifier_recipe", "circuit_press_recipe", "splitter_recipe", "crafting_factory_recipe",
            "reactor_upgrade_recipe", "permafrost_upgrade_recipe", "parts_assembling_meteorite_plate",
            "accelerator_sulfur_dust"}) {
            helper.assertTrue(recipes.byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", id)).isPresent(),
                "Progression recipe must load: " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void ironHammerWearsDuringCrafting(GameTestHelper helper) {
        var hammer = CrystalnexusModItems.IRON_HAMMER.get();
        ItemStack stack = new ItemStack(hammer);
        helper.assertTrue(hammer.hasCraftingRemainingItem(stack), "The first hammer must be reusable");
        ItemStack remainder = hammer.getCraftingRemainingItem(stack);
        helper.assertTrue(remainder.is(hammer) && remainder.getDamageValue() == 1
            && stack.getDamageValue() == 0, "Crafting must return the hammer with one additional point of wear");
        stack.setDamageValue(stack.getMaxDamage() - 1);
        helper.assertTrue(hammer.getCraftingRemainingItem(stack).isEmpty(), "Worn-out hammers must break");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void hyperCrusherRequiresFullTierBudget(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 1);
        helper.setBlock(relativePos, CrystalnexusModBlocks.HYPER_CRUSHER.get().defaultBlockState()
            .setValue(net.crystalnexus.block.CrystalCrusherBlock.BLOCKSTATE, 2));
        CrystalCrusherBlockEntity machine = helper.getBlockEntity(relativePos);
        var energy = machine.getEnergyStorage();
        int cost = MachineTier.HYPER.energyCost(4096);
        machine.setItem(0, new ItemStack(Items.COAL));
        machine.getPersistentData().putDouble("progress", 100);
        charge(energy, cost - 1);
        BlockPos pos = machine.getBlockPos();
        CrystalCrusherOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(machine.getItem(1).isEmpty() && machine.getItem(0).getCount() == 1
            && energy.getEnergyStored() == cost - 1, "One missing FE must prevent the recipe from committing");
        energy.receiveEnergy(1, false);
        CrystalCrusherOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(machine.getItem(0).isEmpty() && !machine.getItem(1).isEmpty()
            && energy.getEnergyStored() == 0, "Hyper crushing must charge all 524,288 FE. Input="
                + machine.getItem(0) + ", output=" + machine.getItem(1) + ", energy=" + energy.getEnergyStored());
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void hyperSeparationAndRefiningChargeTheirFullCosts(GameTestHelper helper) {
        BlockPos separatorPos = new BlockPos(1, 1, 1);
        BlockPos refineryPos = separatorPos.east(2);
        helper.setBlock(separatorPos, CrystalnexusModBlocks.HYPER_DUST_SEPARATOR.get());
        helper.setBlock(refineryPos, CrystalnexusModBlocks.HYPER_REFINERY.get());
        DustSeparatorBlockEntity separator = helper.getBlockEntity(separatorPos);
        RefineryBlockEntity refinery = helper.getBlockEntity(refineryPos);
        int cost = MachineTier.HYPER.energyCost(4096);
        separator.setItem(0, new ItemStack(CrystalnexusModItems.BLUTONIUM_DUST.get()));
        refinery.setItem(0, new ItemStack(Items.SLIME_BALL));
        refinery.getTank(0).fill(new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), 100),
            IFluidHandler.FluidAction.EXECUTE);
        charge(separator.getEnergyStorage(), cost - 1);
        charge(refinery.getEnergyStorage(), cost - 1);
        for (int tick = 0; tick < 25; tick++) {
            BlockPos pos = separator.getBlockPos();
            DustSeparatorOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
            RefineryOnTickUpdateProcedure.execute(helper.getLevel(), refinery.getBlockPos());
        }
        helper.assertTrue(separator.getItem(1).isEmpty() && refinery.getItem(1).isEmpty(),
            "Both machines must wait for their entire energy budget");
        charge(separator.getEnergyStorage(), cost);
        charge(refinery.getEnergyStorage(), cost);
        for (int tick = 0; tick < 25; tick++) {
            BlockPos pos = separator.getBlockPos();
            DustSeparatorOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
            RefineryOnTickUpdateProcedure.execute(helper.getLevel(), refinery.getBlockPos());
        }
        helper.assertTrue(separator.getItem(1).is(CrystalnexusModItems.BLUTONIUM_NUGGET.get())
            && separator.getEnergyStorage().getEnergyStored() == 0,
            "Separating must debit the Hyper cost");
        helper.assertTrue(refinery.getItem(1).is(CrystalnexusModItems.SYNTHETIC_RUBBER.get())
            && refinery.getEnergyStorage().getEnergyStored() == 0 && refinery.getTank(0).isEmpty(),
            "Refining must debit the Hyper cost and consume its fluid");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void poweredSmelterAndFerrosteelPressPayPerCraft(GameTestHelper helper) {
        BlockPos smelterPos = new BlockPos(1, 1, 1);
        BlockPos pressPos = smelterPos.east(2);
        helper.setBlock(smelterPos, CrystalnexusModBlocks.INVERTIUM_SMELTER.get());
        helper.setBlock(pressPos, CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get());
        InvertiumSmelterBlockEntity smelter = helper.getBlockEntity(smelterPos);
        CircuitPressBlockEntity press = helper.getBlockEntity(pressPos);
        int smelterCost = MachineTier.from(smelter.getBlockState()).energyCost(2048);
        int pressCost = MachineTier.from(press.getBlockState()).energyCost(2048);
        smelter.setItem(0, new ItemStack(Items.RAW_IRON));
        press.setItem(0, new ItemStack(CrystalnexusModItems.SILICON.get(), 8));
        press.setItem(2, new ItemStack(Items.REDSTONE, 8));
        charge(smelter.getEnergyStorage(), smelterCost);
        charge(press.getEnergyStorage(), pressCost * 3);
        for (int tick = 0; tick < 100; tick++) {
            BlockPos pos = smelter.getBlockPos();
            InvertiumSmelterOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
            pos = press.getBlockPos();
            CircuitPressOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
        }
        helper.assertTrue(smelter.getItem(1).is(Items.IRON_INGOT)
            && smelter.getEnergyStorage().getEnergyStored() == 0, "Smelting must debit the full cost");
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.BLANK_CHIP.get())
            && press.getItem(1).getCount() == 3 && press.getItem(0).getCount() == 5
            && press.getItem(2).getCount() == 5 && press.getEnergyStorage().getEnergyStored() == 0,
            "An eight-item batch must shrink to the three crafts it can afford");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void coalSteamPlantPowersFirstPurifier(GameTestHelper helper) {
        BlockPos chamberPos = new BlockPos(1, 1, 1);
        BlockPos collectorPos = chamberPos.above();
        BlockPos pipePos = collectorPos.east();
        BlockPos enginePos = pipePos.east();
        BlockPos purifierPos = enginePos.east();

        SurvivalWorkbench bench = new SurvivalWorkbench(helper);
        helper.setBlock(chamberPos, net.minecraft.world.level.block.Block.byItem(bench.take(CrystalnexusModBlocks.STEAM_CHAMBER.get().asItem()).getItem()));
        helper.setBlock(collectorPos, net.minecraft.world.level.block.Block.byItem(bench.take(CrystalnexusModBlocks.STEAM_COLLECTOR.get().asItem()).getItem()));
        helper.setBlock(pipePos, net.minecraft.world.level.block.Block.byItem(bench.take(CrystalnexusModBlocks.COPPER_FLUID_PIPE.get().asItem()).getItem()));
        helper.setBlock(enginePos, net.minecraft.world.level.block.Block.byItem(bench.take(CrystalnexusModBlocks.STEAM_ENGINE.get().asItem()).getItem()));
        helper.setBlock(purifierPos, net.minecraft.world.level.block.Block.byItem(bench.take(CrystalnexusModBlocks.CRYSTAL_PURIFIER.get().asItem()).getItem()));

        SteamChamberBlockEntity chamber = helper.getBlockEntity(chamberPos);
        SteamCollectorBlockEntity collector = helper.getBlockEntity(collectorPos);
        PipeStraightBlockEntity pipe = helper.getBlockEntity(pipePos);
        SteamEngineBlockEntity engine = helper.getBlockEntity(enginePos);
        CrystalPurifierBlockEntity purifier = helper.getBlockEntity(purifierPos);
        chamber.setItem(0, bench.take(Items.WATER_BUCKET));
        for (int i = 0; i < 6; i++) bench.take(Items.COAL);
        chamber.setItem(2, new ItemStack(Items.COAL, 6));
        purifier.setItem(0, bench.take(CrystalnexusModItems.ANCIENT_CRYSTAL.get()));
        purifier.setItem(2, bench.take(Items.IRON_INGOT));

        var level = helper.getLevel();
        // Accelerate machine processing while advancing the pipe's real shared tick allowance.
        // Forty collector ticks generate at most 1,000 mB of steam, below the copper rating.
        for (int gameTick = 1; gameTick <= 80; gameTick++) {
            helper.runAtTickTime(gameTick, () -> {
                for (int tick = 0; tick < 40 && purifier.getItem(1).isEmpty(); tick++) {
                    SteamChamberBlockEntity.tick(level, chamber.getBlockPos(), chamber.getBlockState(), chamber);
                    SteamCollectorBlockEntity.tick(level, collector.getBlockPos(), collector.getBlockState(), collector);
                    pipe.serverTick();
                    SteamEngineBlockEntity.tick(level, engine.getBlockPos(), engine.getBlockState(), engine);
                    CrystalPurifierBlockEntity.tick(level, purifier.getBlockPos(), purifier.getBlockState(), purifier);
                }
                if (!purifier.getItem(1).isEmpty()) {
                    helper.assertTrue(chamber.getItem(2).getCount() < 6, "The starter power plant must consume coal");
                    helper.assertTrue(purifier.getItem(1).is(CrystalnexusModItems.CRYSTALIZED_ALLOY.get())
                        && purifier.getItem(1).getCount() == 2, "A coal-fired steam plant must produce the first Crystalized Alloy without external FE");
                    helper.succeed();
                }
            });
        }
    }

    /** Run real shaped recipes from survival-accessible resources and return crafting tools with their wear. */
    private static final class SurvivalWorkbench {
        private final GameTestHelper helper;
        private final java.util.List<ItemStack> inventory = new java.util.ArrayList<>();
        private final java.util.Map<net.minecraft.world.item.Item, net.minecraft.world.item.crafting.ShapedRecipe> recipes = new java.util.HashMap<>();

        SurvivalWorkbench(GameTestHelper helper) {
            this.helper = helper;
            for (int i = 0; i < 4; i++) inventory.add(new ItemStack(Items.IRON_INGOT, 64));
            for (int i = 0; i < 2; i++) inventory.add(new ItemStack(Items.COPPER_INGOT, 64));
            java.util.Collections.addAll(inventory, new ItemStack(Items.STICK, 16), new ItemStack(Items.REDSTONE, 16),
                new ItemStack(Items.STONE, 64), new ItemStack(Items.FURNACE), new ItemStack(Items.BUCKET, 3),
                new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COAL, 6),
                new ItemStack(CrystalnexusModItems.ANCIENT_CRYSTAL.get(), 4));
            for (String id : java.util.List.of("iron_hammer_recipe", "iron_sheet_recipe", "iron_rod_recipe",
                "copper_sheet_recipe", "copper_rod_recipe", "iron_machine_bolt_recipe", "copper_machine_bolt_recipe",
                "copper_fluid_pipe_recipe", "iron_machine_frame_recipe", "iron_bearing_recipe", "stator_recipe",
                "turbine_blade_recipe", "electric_motor_recipe", "steam_chamber_recipe", "steam_collector_recipe",
                "steam_engine_recipe", "purifier_recipe")) {
                var recipe = helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", id))
                    .orElseThrow().value();
                helper.assertTrue(recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe, "Missing starter crafting recipe: " + id);
                recipes.put(recipe.getResultItem(helper.getLevel().registryAccess()).getItem(), (net.minecraft.world.item.crafting.ShapedRecipe) recipe);
            }
        }

        ItemStack take(net.minecraft.world.item.Item item) {
            for (ItemStack stack : inventory) if (!stack.isEmpty() && stack.is(item)) return stack.split(1);
            var recipe = recipes.get(item);
            helper.assertTrue(recipe != null, "Starter workbench cannot obtain " + item);
            var grid = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
            int width = recipe.getWidth();
            var ingredients = recipe.getIngredients();
            for (int index = 0; index < ingredients.size(); index++) {
                var ingredient = ingredients.get(index);
                if (ingredient.isEmpty()) continue;
                ItemStack available = inventory.stream().filter(stack -> !stack.isEmpty() && ingredient.test(stack)).findFirst().orElse(ItemStack.EMPTY);
                if (!available.isEmpty()) grid.set(index % width + index / width * 3, available.split(1));
                else {
                    var candidate = java.util.Arrays.stream(ingredient.getItems()).filter(stack -> recipes.containsKey(stack.getItem())).findFirst().orElse(ItemStack.EMPTY);
                    helper.assertTrue(!candidate.isEmpty(), "Starter ingredient unavailable: " + ingredient);
                    grid.set(index % width + index / width * 3, take(candidate.getItem()));
                }
            }
            var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid);
            helper.assertTrue(recipe.matches(input, helper.getLevel()), "Starter workbench must satisfy the actual recipe for " + item);
            ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
            helper.assertTrue(result.is(item), "Starter workbench must create the expected item");
            inventory.add(result);
            for (ItemStack remainder : recipe.getRemainingItems(input)) if (!remainder.isEmpty()) inventory.add(remainder.copy());
            return take(item);
        }
    }

    private static void charge(IEnergyStorage energy, int target) {
        while (energy.getEnergyStored() < target) {
            if (energy.receiveEnergy(target - energy.getEnergyStored(), false) <= 0)
                throw new IllegalStateException("Test energy budget exceeds storage capacity");
        }
    }
}
