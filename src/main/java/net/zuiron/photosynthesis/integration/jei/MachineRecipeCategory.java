package net.zuiron.photosynthesis.integration.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.zuiron.photosynthesis.Photosynthesis;
import net.zuiron.photosynthesis.util.FluidStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * One JEI page for one machine. All our machines work the same way (items/fluids in, time, items/fluids out),
 * so they share this class and only differ in the layout set up in {@link PhotosynthesisJEI}.
 * Positions are the same as in the REI categories.
 */
public class MachineRecipeCategory<T extends Recipe<?>> implements IRecipeCategory<T> {
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int ARROW_WIDTH = 24;

    private record FluidSlot<T>(RecipeIngredientRole role, int x, int y, Function<T, FluidStack> fluid, boolean alignRight) { }
    private record Label<T>(int x, int y, Function<T, String> text) { }

    private final RecipeType<T> type;
    private final Text title;
    private final ItemConvertible machine;
    private final IGuiHelper gui;
    private final int width;
    private final int height;
    private final ToIntFunction<T> cookTime;

    private IDrawable background;
    private int[] inputX = {};
    private int[] inputY = {};
    private boolean inputBackground;
    private Function<T, List<?>> counts = recipe -> List.of();
    private Function<T, ItemStack> output;
    private int outputX, outputY;
    private boolean outputBackground;
    private int arrowX, arrowY, timeX, timeY;
    private int timeColor = TEXT_COLOR;
    private final List<FluidSlot<T>> fluids = new ArrayList<>();
    private final List<Label<T>> labels = new ArrayList<>();

    public MachineRecipeCategory(RecipeType<T> type, String title, ItemConvertible machine, IGuiHelper gui,
                                 int width, int height, ToIntFunction<T> cookTime) {
        this.type = type;
        this.title = Text.literal(title);
        this.machine = machine;
        this.gui = gui;
        this.width = width;
        this.height = height;
        this.cookTime = cookTime;
    }

    /** Part of textures/gui/[name].png, drawn in the top left corner. */
    public MachineRecipeCategory<T> texture(String name, int u, int v, int width, int height) {
        this.background = gui.createDrawable(new Identifier(Photosynthesis.MOD_ID, "textures/gui/" + name + ".png"), u, v, width, height);
        return this;
    }

    public MachineRecipeCategory<T> inputs(int[] x, int[] y, boolean drawSlot) {
        this.inputX = x;
        this.inputY = y;
        this.inputBackground = drawSlot;
        return this;
    }

    /** How many of each input is used. Without this it is one of each. */
    public MachineRecipeCategory<T> counts(Function<T, List<?>> counts) {
        this.counts = counts;
        return this;
    }

    public MachineRecipeCategory<T> output(Function<T, ItemStack> output, int x, int y, boolean drawSlot) {
        this.output = output;
        this.outputX = x;
        this.outputY = y;
        this.outputBackground = drawSlot;
        return this;
    }

    public MachineRecipeCategory<T> fluidInput(Function<T, FluidStack> fluid, int x, int y) {
        fluids.add(new FluidSlot<>(RecipeIngredientRole.INPUT, x, y, fluid, false));
        return this;
    }

    public MachineRecipeCategory<T> fluidOutput(Function<T, FluidStack> fluid, int x, int y) {
        fluids.add(new FluidSlot<>(RecipeIngredientRole.OUTPUT, x, y, fluid, true));
        return this;
    }

    /** Animated arrow, with the time in seconds centered on timeX. */
    public MachineRecipeCategory<T> arrow(int x, int y, int timeX, int timeY) {
        this.arrowX = x;
        this.arrowY = y;
        this.timeX = timeX;
        this.timeY = timeY;
        return this;
    }

    public MachineRecipeCategory<T> arrow(int x, int y) {
        return arrow(x, y, x + ARROW_WIDTH / 2, y - 9);
    }

    /** For dark backgrounds. */
    public MachineRecipeCategory<T> whiteTime() {
        this.timeColor = 0xFFFFFFFF;
        return this;
    }

    public MachineRecipeCategory<T> label(int x, int y, Function<T, String> text) {
        labels.add(new Label<>(x, y, text));
        return this;
    }

    public ItemConvertible getMachine() {
        return machine;
    }

    @Override
    public RecipeType<T> getRecipeType() {
        return type;
    }

    @Override
    public Text getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public IDrawable getIcon() {
        return gui.createDrawableItemStack(new ItemStack(machine));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        List<?> amounts = counts.apply(recipe);

        for (int i = 0; i < inputX.length; i++) {
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, inputX[i], inputY[i]);
            if (inputBackground) {
                slot.setStandardSlotBackground();
            }
            if (i < ingredients.size()) {
                int amount = i < amounts.size() ? Math.max(1, (Integer) amounts.get(i)) : 1;
                slot.addItemStacks(Arrays.stream(ingredients.get(i).getMatchingStacks())
                        .map(stack -> stack.copyWithCount(amount)).toList());
            }
        }

        if (output != null) {
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.OUTPUT, outputX, outputY).addItemStack(output.apply(recipe));
            if (outputBackground) {
                slot.setStandardSlotBackground();
            }
        }

        for (FluidSlot<T> slot : fluids) {
            FluidStack stack = slot.fluid().apply(recipe);
            builder.addSlot(slot.role(), slot.x(), slot.y())
                    .addFluidStack(stack.fluidVariant.getFluid(), stack.amount)
                    .setFluidRenderer(stack.amount, false, 16, 16) //always a full slot, the amount is written below
                    .setStandardSlotBackground();

            //so looking up the bucket also finds the recipe
            Item bucket = stack.fluidVariant.getFluid().getBucketItem();
            if (bucket != Items.AIR) {
                builder.addInvisibleIngredients(slot.role()).addItemStack(new ItemStack(bucket));
            }
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrow(Math.max(1, cookTime.applyAsInt(recipe))).setPosition(arrowX, arrowY);
    }

    @Override
    public void draw(T recipe, IRecipeSlotsView slots, DrawContext context, double mouseX, double mouseY) {
        if (background != null) {
            background.draw(context);
        }

        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        String time = getTime(recipe);
        context.drawText(font, time, timeX - font.getWidth(time) / 2, timeY, timeColor, false);

        for (Label<T> label : labels) {
            context.drawText(font, label.text().apply(recipe), label.x(), label.y(), TEXT_COLOR, false);
        }
        for (FluidSlot<T> slot : fluids) {
            String amount = FluidStack.convertDropletsToMb(slot.fluid().apply(recipe).amount) + " mB";
            int x = slot.alignRight() ? slot.x() + 17 - font.getWidth(amount) : slot.x() - 1;
            context.drawText(font, amount, x, slot.y() + 19, TEXT_COLOR, false);
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, T recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        int halfWidth = MinecraftClient.getInstance().textRenderer.getWidth(getTime(recipe)) / 2;
        if (mouseX >= timeX - halfWidth && mouseX <= timeX + halfWidth && mouseY >= timeY && mouseY <= timeY + 8) {
            tooltip.add(Text.literal(cookTime.applyAsInt(recipe) + " ticks"));
        }
    }

    private String getTime(T recipe) {
        return cookTime.applyAsInt(recipe) / 20 + " s";
    }
}
