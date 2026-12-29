package net.zuiron.photosynthesis.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.Fluid;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.zuiron.photosynthesis.Photosynthesis;
import net.zuiron.photosynthesis.block.ModBlocks;
import net.zuiron.photosynthesis.fluid.ModFluids;
import net.zuiron.photosynthesis.recipe.*;
import net.zuiron.photosynthesis.screen.*;

import java.util.List;

/** Same recipes as the REI plugin. Only loaded when JEI is installed (jei_mod_plugin in fabric.mod.json). */
@JeiPlugin
public class PhotosynthesisJEI implements IModPlugin {
    public static final RecipeType<SkilletRecipe> SKILLET = type("skillet", SkilletRecipe.class);
    public static final RecipeType<MixingBowlRecipe> MIXINGBOWL = type("mixingbowl", MixingBowlRecipe.class);
    public static final RecipeType<CuttingBoardRecipe> CUTTINGBOARD = type("cuttingboard", CuttingBoardRecipe.class);
    public static final RecipeType<MortarRecipe> MORTAR = type("mortar", MortarRecipe.class);
    public static final RecipeType<GravityPressRecipe> GRAVITYPRESS = type("gravitypress", GravityPressRecipe.class);
    public static final RecipeType<CookingPotRecipe> COOKINGPOT = type("cookingpot", CookingPotRecipe.class);
    public static final RecipeType<KegRecipe> KEG = type("keg", KegRecipe.class);
    public static final RecipeType<FluidPressRecipe> FLUIDPRESS = type("fluidpress", FluidPressRecipe.class);
    public static final RecipeType<MilkSeperatorRecipe> MILKSEPARATOR = type("milkseparator", MilkSeperatorRecipe.class);
    public static final RecipeType<DryingNetRecipe> DRYINGNET = type("dryingnet", DryingNetRecipe.class);
    public static final RecipeType<DryingRackRecipe> DRYINGRACK = type("dryingrack", DryingRackRecipe.class);
    public static final RecipeType<HayRackRecipe> HAYRACK = type("hayrack", HayRackRecipe.class);
    public static final RecipeType<WoodFiredOvenRecipe> WOOD_FIRED_OVEN = type("woodfiredoven", WoodFiredOvenRecipe.class);
    public static final RecipeType<CropSticksRecipe> CROPSTICKS = type("cropsticks", CropSticksRecipe.class);

    //skillet, cooking pot and oven: tool slot first, then 2 rows of 3
    private static final int[] STOVE_X = {96, 5, 23, 41, 5, 23, 41};
    private static final int[] STOVE_Y = {15, 24, 24, 24, 42, 42, 42};

    private static <T> RecipeType<T> type(String name, Class<T> recipe) {
        return RecipeType.create(Photosynthesis.MOD_ID, name, recipe);
    }

    @Override
    public Identifier getPluginUid() {
        return new Identifier(Photosynthesis.MOD_ID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        createCategories(registration.getJeiHelpers().getGuiHelper()).forEach(registration::addRecipeCategories);
    }

    public static List<MachineRecipeCategory<?>> createCategories(IGuiHelper gui) {
        return List.of(
                new MachineRecipeCategory<>(SKILLET, "Skillet", ModBlocks.SKILLET, gui, 125, 63, SkilletRecipe::getCookTime)
                        .texture("skillet_gui_rei", 29, 3, 125, 63)
                        .inputs(STOVE_X, STOVE_Y, true).counts(SkilletRecipe::getCounts)
                        .output(SkilletRecipe::getOutputStack, 87, 42, false).arrow(60, 42),
                new MachineRecipeCategory<>(MIXINGBOWL, "Mixing Bowl", ModBlocks.MIXING_BOWL, gui, 176, 67, MixingBowlRecipe::getCookTime)
                        .texture("mixingbowl_gui_rei", 0, 0, 176, 67)
                        .inputs(new int[]{6, 26, 44, 8, 26, 44, 8, 26, 44}, new int[]{7, 9, 9, 27, 27, 27, 45, 45, 45}, false)
                        .counts(MixingBowlRecipe::getCounts)
                        .output(MixingBowlRecipe::getOutputStack, 116, 9, false).arrow(77, 36).whiteTime(),
                new MachineRecipeCategory<>(CUTTINGBOARD, "Cutting Board", ModBlocks.CUTTINGBOARD, gui, 116, 64, CuttingBoardRecipe::getCookTime)
                        .texture("cutting_board_gui_rei", 39, 16, 116, 64)
                        .inputs(new int[]{41, 23}, new int[]{6, 42}, false)
                        .output(CuttingBoardRecipe::getOutputStack, 59, 42, false).arrow(75, 10),
                new MachineRecipeCategory<>(MORTAR, "Mortar", ModBlocks.MORTAR, gui, 116, 64, MortarRecipe::getCookTime)
                        .texture("mortar_gui_rei", 39, 16, 116, 64)
                        .inputs(new int[]{41, 23}, new int[]{6, 42}, false)
                        .output(MortarRecipe::getOutputStack, 59, 42, false).arrow(75, 10),
                new MachineRecipeCategory<>(GRAVITYPRESS, "Gravity Press", ModBlocks.GRAVITYPRESS, gui, 116, 64, GravityPressRecipe::getCookTime)
                        .texture("gravitypress_gui_rei", 39, 16, 116, 64)
                        .inputs(new int[]{41, 23}, new int[]{6, 42}, false)
                        .output(GravityPressRecipe::getOutputStack, 59, 42, false).arrow(75, 10),
                new MachineRecipeCategory<>(COOKINGPOT, "Cooking Pot", ModBlocks.COOKINGPOT, gui, 125, 63, CookingPotRecipe::getCookTime)
                        .texture("cookingpot_gui_rei", 29, 3, 125, 63)
                        .inputs(STOVE_X, STOVE_Y, true).counts(CookingPotRecipe::getCounts)
                        .output(CookingPotRecipe::getOutputStack, 87, 42, false).arrow(60, 42),
                new MachineRecipeCategory<>(KEG, "Keg", ModBlocks.KEG, gui, 122, 61, KegRecipe::getCookTime)
                        .texture("keg_gui_rei", 27, 4, 122, 61)
                        .inputs(new int[]{26, 44, 62, 80}, new int[]{22, 22, 22, 22}, true).counts(KegRecipe::getCounts)
                        .fluidInput(KegRecipe::getFluidInput, 3, 22)
                        .fluidOutput(KegRecipe::getOutputFluid, 103, 22).arrow(75, 2, 55, 7),
                new MachineRecipeCategory<>(FLUIDPRESS, "Fluid Press", ModBlocks.FLUID_PRESS, gui, 122, 61, FluidPressRecipe::getCookTime)
                        .texture("fluid_press_gui_rei", 27, 4, 122, 61)
                        .inputs(new int[]{30}, new int[]{27}, true).counts(FluidPressRecipe::getCounts)
                        .fluidOutput(FluidPressRecipe::getOutputFluid, 75, 27).arrow(49, 27),
                new MachineRecipeCategory<>(MILKSEPARATOR, "Milk Separator", ModBlocks.MILKSEPERATOR, gui, 122, 61, MilkSeperatorRecipe::getCookTime)
                        .fluidInput(MilkSeperatorRecipe::getFluidInput, 3, 22)
                        .fluidOutput(MilkSeperatorRecipe::getOutputFluid, 103, 2)
                        .fluidOutput(MilkSeperatorRecipe::getOutputFluid2, 103, 32).arrow(50, 22),
                new MachineRecipeCategory<>(DRYINGNET, "Drying Net", ModBlocks.DRYINGNET, gui, 116, 64, DryingNetRecipe::getCookTime)
                        .inputs(new int[]{21}, new int[]{23}, true)
                        .output(DryingNetRecipe::getOutputStack, 77, 23, true).arrow(47, 23),
                new MachineRecipeCategory<>(DRYINGRACK, "Drying Rack", ModBlocks.DRYINGRACK, gui, 116, 64, DryingRackRecipe::getCookTime)
                        .inputs(new int[]{21}, new int[]{23}, true)
                        .output(DryingRackRecipe::getOutputStack, 77, 23, true).arrow(47, 23),
                new MachineRecipeCategory<>(HAYRACK, "Hay Rack", ModBlocks.HAYRACK, gui, 116, 64, HayRackRecipe::getCookTime)
                        .inputs(new int[]{21}, new int[]{23}, true)
                        .output(HayRackRecipe::getOutputStack, 77, 23, true).arrow(47, 23),
                new MachineRecipeCategory<>(WOOD_FIRED_OVEN, "Oven", ModBlocks.WOOD_FIRED_OVEN, gui, 125, 63, WoodFiredOvenRecipe::getCookTime)
                        .texture("wood_fired_oven_gui_rei", 29, 3, 118, 63)
                        .inputs(STOVE_X, STOVE_Y, true).counts(WoodFiredOvenRecipe::getCounts)
                        .output(WoodFiredOvenRecipe::getOutputStack, 87, 42, true).arrow(60, 42),
                new MachineRecipeCategory<>(CROPSTICKS, "Crop Mutation", ModBlocks.CROPSTICKS, gui, 126, 64, CropSticksRecipe::getCookTime)
                        .texture("cropsticks_gui_rei", 0, 0, 116, 64)
                        .inputs(new int[]{29, 75, 52, 52}, new int[]{6, 6, 25, 44}, false)
                        .output(CropSticksRecipe::getOutputStack, 52, 4, false).arrow(100, 14)
                        .label(73, 28, recipe -> recipe.getChancePercentage() + " %")
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        createCategories(registration.getJeiHelpers().getGuiHelper())
                .forEach(category -> registration.addRecipeCatalyst(category.getMachine(), category.getRecipeType()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (MinecraftClient.getInstance().world == null) {
            return;
        }
        RecipeManager recipes = MinecraftClient.getInstance().world.getRecipeManager();

        addRecipes(registration, recipes, SKILLET, SkilletRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, MIXINGBOWL, MixingBowlRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, CUTTINGBOARD, CuttingBoardRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, MORTAR, MortarRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, GRAVITYPRESS, GravityPressRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, COOKINGPOT, CookingPotRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, KEG, KegRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, FLUIDPRESS, FluidPressRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, MILKSEPARATOR, MilkSeperatorRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, DRYINGNET, DryingNetRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, DRYINGRACK, DryingRackRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, HAYRACK, HayRackRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, WOOD_FIRED_OVEN, WoodFiredOvenRecipe.Type.INSTANCE);
        addRecipes(registration, recipes, CROPSTICKS, CropSticksRecipe.Type.INSTANCE);

        registerDescriptions(registration);
    }

    private static <T extends Recipe<SimpleInventory>> void addRecipes(
            IRecipeRegistration registration, RecipeManager recipes, RecipeType<T> jeiType, net.minecraft.recipe.RecipeType<T> type) {
        registration.addRecipes(jeiType, recipes.listAllOfType(type));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        //clicking the progress arrow in a machine opens its recipes
        registration.addRecipeClickArea(SkilletScreen.class, 88, 44, 26, 17, SKILLET);
        registration.addRecipeClickArea(MixingBowlScreen.class, 77, 36, 22, 15, MIXINGBOWL);
        registration.addRecipeClickArea(CuttingBoardScreen.class, 100, 27, 13, 26, CUTTINGBOARD);
        registration.addRecipeClickArea(MortarScreen.class, 100, 27, 13, 26, MORTAR);
        registration.addRecipeClickArea(GravityPressScreen.class, 100, 27, 13, 26, GRAVITYPRESS);
        registration.addRecipeClickArea(CookingPotScreen.class, 88, 44, 26, 18, COOKINGPOT);
        registration.addRecipeClickArea(KegScreen.class, 76, 47, 22, 15, KEG);
        registration.addRecipeClickArea(FluidPressScreen.class, 85, 31, 22, 15, FLUIDPRESS);
        registration.addRecipeClickArea(MilkSeperatorScreen.class, 85, 31, 22, 15, MILKSEPARATOR);
        registration.addRecipeClickArea(DryingNetScreen.class, 77, 37, 22, 15, DRYINGNET);
        registration.addRecipeClickArea(DryingRackScreen.class, 77, 37, 22, 15, DRYINGRACK);
        registration.addRecipeClickArea(HayRackScreen.class, 77, 37, 22, 15, HAYRACK);
        registration.addRecipeClickArea(WoodFiredOvenScreen.class, 90, 45, 22, 15, WOOD_FIRED_OVEN);
    }

    private static void registerDescriptions(IRecipeRegistration registration) {
        registration.addIngredientInfo(ModBlocks.MAPLE_EXTRACTOR, Text.literal("Place on a maple tree (LOG), and it will produce Maple Sap. " +
                "Also if Seasons is Enabled, Maple Sap will only be produced in the Spring Season."));
        registration.addIngredientInfo(ModBlocks.LATEX_EXTRACTOR, Text.literal("Place on a rubber tree (LOG), and it will produce Latex. " +
                "Make sure to strip the log ABOVE where you want to place the extractor! " +
                "Also if Seasons is Enabled, Latex will only be produced in the Summer Season."));

        Text latex = Text.literal("Use the Latex Extractor to get latex!");
        Text maple = Text.literal("Use the Maple Extractor to get maple sap!");
        registration.addIngredientInfo(ModFluids.LATEX_BUCKET, latex);
        registration.addIngredientInfo(ModFluids.MAPLE_BUCKET, maple);

        IPlatformFluidHelper<?> fluids = registration.getJeiHelpers().getPlatformFluidHelper();
        addFluidInfo(registration, fluids, ModFluids.STILL_LATEX, latex);
        addFluidInfo(registration, fluids, ModFluids.STILL_MAPLE, maple);
    }

    private static <T> void addFluidInfo(IRecipeRegistration registration, IPlatformFluidHelper<T> fluids, Fluid fluid, Text info) {
        registration.addIngredientInfo(fluids.create(fluid, fluids.bucketVolume()), fluids.getFluidIngredientType(), info);
    }
}
