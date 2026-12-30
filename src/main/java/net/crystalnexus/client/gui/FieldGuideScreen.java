package net.crystalnexus.client.gui;

import net.crystalnexus.guide.GuideMachine;
import net.crystalnexus.guide.Milestone;
import net.crystalnexus.guide.Milestone.Stage;
import net.crystalnexus.processing.MachineTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

import static net.crystalnexus.guide.Milestone.STAGES;

public final class FieldGuideScreen extends Screen {
    private static final int MAIN = 0xFF71E1EC, SIDE = 0xFFCDA2FF, GOLD = 0xFFFFD781;
    private static final int WHITE = 0xFFEDF5FF, MUTED = 0xFFA6BDD3, GREEN = 0xFF79EBB0;
    private static final int COLUMNS = 3, PAGE_SIZE = COLUMNS * 4;
    private static final MachineTier[] TIERS = MachineTier.values();
    private final Set<Milestone> discovered;
    private final Set<GuideMachine> machines;
    private final Milestone suggested;
    private Milestone selected;
    private GuideMachine machine;
    private Stage stage;
    private int x, y, w, h, mainY, sideY, footer, radius;

    public static void open(Set<Milestone> discovered, Set<GuideMachine> machines) {
        Minecraft.getInstance().setScreen(new FieldGuideScreen(discovered, machines));
    }

    private FieldGuideScreen(Set<Milestone> discovered, Set<GuideMachine> machines) {
        super(text("tree"));
        this.discovered = discovered;
        this.machines = machines;
        selected = suggested = Milestone.suggested(discovered);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("guide.crystalnexus." + key, args);
    }

    private void select(Milestone goal) {
        selected = goal;
        showMachine(null);
    }

    private void showMachine(GuideMachine target) {
        machine = target;
        clearFocus();
        clearWidgets();
        init();
    }

    private void changePage(int delta) {
        if (machine != null) {
            int at = machine.tier().ordinal() + delta;
            if (at >= 0 && at < TIERS.length) showMachine(GuideMachine.inTier(TIERS[at]).getFirst());
            return;
        }
        int at = STAGES.indexOf(stage) + delta;
        if (at >= 0 && at < STAGES.size()) select(STAGES.get(at).path().getFirst());
    }

    @Override
    protected void init() {
        w = Math.min(524, width - 12);
        h = Math.min(342, height - 12);
        x = (width - w) / 2;
        y = (height - h) / 2;
        stage = selected.stage();
        int page = machine == null ? STAGES.indexOf(stage) : machine.tier().ordinal();
        int count = machine == null ? STAGES.size() : TIERS.length;
        button(x + 8, y + 8, 18, Component.literal("<"), () -> changePage(-1)).active = page > 0;
        button(x + w - 129, y + 8, 18, Component.literal(">"), () -> changePage(1)).active = page < count - 1;
        button(x + w - 26, y + 8, 18, Component.literal("×"), this::onClose);
        if (machine != null) {
            initMachines();
            return;
        }
        footer = y + h - (w < 390 ? 69 : 62);
        radius = h < 265 ? 13 : 17;
        int gap = footer - y - 40;
        mainY = y + 40 + Math.max(35, gap / 4);
        sideY = footer - Math.max(35, gap / 4);
        button(x + w - 106, y + 8, 75, text("suggest"), () -> select(suggested))
            .setTooltip(Tooltip.create(text("suggested", suggested.title())));
        for (int i = 0; i < STAGES.size(); i++) {
            Stage target = STAGES.get(i);
            int left = x + 8 + (w - 16) * i / STAGES.size();
            int right = x + 8 + (w - 16) * (i + 1) / STAGES.size();
            addRenderableWidget(new Control(left, y + 28, right - left - 2, 11, target.title(),
                () -> select(target.path().getFirst())) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                    int color = isHoveredOrFocused() ? WHITE : stage == target ? GOLD : 0xFF405773;
                    g.fill(getX(), getY() + 4, getRight(), getY() + 7, color);
                }
            }).setTooltip(Tooltip.create(target.title()));
        }
        for (int i = 0; i < stage.path().size(); i++) node(stage.path().get(i), mainX(i), mainY, true);
        for (int i = 0; i < stage.branches().size(); i++) node(stage.branches().get(i).goal(), sideX(i), sideY, false);
        Milestone next = selected.next();
        button(x + w - 99, footer + 5, 90, text("machines"), () -> showMachine(GuideMachine.forGoal(selected)))
            .setTooltip(Tooltip.create(text("tier_tip")));
        if (next != null) {
            addRenderableWidget(new Control(x + w - 99, footer + 26, 90, 31, text("next_goal", next.title()),
                () -> select(next)) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                    panel(g);
                    g.drawCenteredString(font, text("next"), getX() + 45, getY() + 3, MAIN);
                    centered(g, next.title(), getX() + 45, getY() + 14, 84, WHITE);
                }
            });
        }
    }

    private void initMachines() {
        footer = y + h - 55;
        button(x + w - 106, y + 8, 75, text("tree"), () -> select(selected));
        for (int i = 0; i < TIERS.length; i++) {
            MachineTier tier = TIERS[i];
            ItemStack frame = GuideMachine.frame(tier);
            int left = x + 8 + (w - 14) * i / TIERS.length;
            int right = x + 8 + (w - 14) * (i + 1) / TIERS.length;
            var tab = new Control(left, y + 30, right - left - 2, 23, frame.getHoverName(),
                () -> showMachine(GuideMachine.inTier(tier).getFirst())) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                    panel(g);
                    g.renderItem(frame, getX() + width / 2 - 8, getY() + 3);
                    g.fill(getX(), getBottom() - 2, getRight(), getBottom(),
                        tier == machine.tier() ? GOLD : 0xFF000000 | tier.displayColor());
                }
            };
            tab.setTooltip(Tooltip.create(frame.getHoverName()));
            addRenderableWidget(tab);
        }

        var choices = GuideMachine.inTier(machine.tier());
        int page = choices.indexOf(machine) / PAGE_SIZE;
        int pages = Math.ceilDiv(choices.size(), PAGE_SIZE);
        if (pages > 1) {
            int next = (page + 1) % pages * PAGE_SIZE;
            button(x + w - 76, footer + 4, 67, text("more", page + 1, pages), () -> showMachine(choices.get(next)))
                .setTooltip(Tooltip.create(text("more_tip", machine.tier().displayName())));
        }
        int start = page * PAGE_SIZE;
        int count = Math.min(PAGE_SIZE, choices.size() - start);
        int rows = Math.ceilDiv(count, COLUMNS);
        int rowHeight = (footer - y - 60) / rows;
        int colWidth = (w - 14) / COLUMNS;
        for (int i = 0; i < count; i++) {
            GuideMachine choice = choices.get(start + i);
            int left = x + 9 + i % COLUMNS * colWidth;
            int top = y + 59 + i / COLUMNS * rowHeight;
            machineCard(choice, left, top, colWidth - 4, rowHeight - 3);
        }
    }

    private void machineCard(GuideMachine choice, int left, int top, int cardWidth, int cardHeight) {
        ItemStack icon = choice.icon();
        ItemStack example = choice.example();
        var tip = icon.getHoverName().copy();
        if (!example.isEmpty()) tip.append("\n").append(text("example", example.getHoverName()));
        if (machines.contains(choice)) tip.append("\n").append(text("seen"));
        var card = new Control(left, top, cardWidth, cardHeight, tip, () -> machine = choice) {
            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                panel(g);
                if (choice == machine) g.renderOutline(left, top, cardWidth, cardHeight, GOLD);
                int cx = left + cardWidth / 2, cy = top + cardHeight / 2;
                int color = choice == machine ? GOLD : WHITE;
                if (cardHeight >= 43) {
                    g.renderItem(icon, cx - (example.isEmpty() ? 8 : 26), cy - 15);
                    if (!example.isEmpty()) {
                        g.drawCenteredString(font, "→", cx, cy - 11, MAIN);
                        g.renderItem(example, cx + 10, cy - 15);
                    }
                    centered(g, choice.label(), cx, cy + 6, cardWidth - 6, color);
                } else {
                    g.renderItem(icon, left + 5, cy - 8);
                    int space = cardWidth - 28;
                    int lines = font.split(choice.label(), space).size();
                    centered(g, choice.label(), left + 24 + space / 2, cy - lines * font.lineHeight / 2, space, color);
                }
                if (machines.contains(choice)) g.drawString(font, "✔", left + 3, top + 3, GREEN);
            }
        };
        card.setTooltip(Tooltip.create(tip));
        addRenderableWidget(card);
    }

    private int mainX(int i) { return x + w * (2 * i + 1) / (2 * stage.path().size()); }
    private int sideX(int i) {
        return stage.branches().size() == stage.path().size() ? mainX(i) : x + w * (i + 1) / (stage.branches().size() + 1);
    }

    private void node(Milestone goal, int cx, int cy, boolean main) {
        ItemStack icon = goal.icon();
        int labelWidth = w / 4 - 4;
        int top = main ? cy - radius - 21 : cy - radius;
        var control = new Control(cx - labelWidth / 2, top, labelWidth, 2 * radius + 21, goal.title(), () -> select(goal)) {
            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
                int color = isHoveredOrFocused() ? WHITE : goal == selected ? GOLD : main ? MAIN : SIDE;
                if (goal == selected) bevel(g, cx, cy, radius + 3, 0xFF755B36);
                bevel(g, cx, cy, radius + 1, 0xFF08111E);
                bevel(g, cx, cy, radius, color);
                bevel(g, cx, cy, radius - 1, isHoveredOrFocused() ? 0xFF345377 : 0xFF182D42);
                g.pose().pushPose();
                int size = radius - 5;
                g.pose().translate(cx - size, cy - size, 0);
                g.pose().scale(size / 8f, size / 8f, 1);
                g.renderItem(icon, 0, 0);
                g.pose().popPose();
                if (discovered.contains(goal)) {
                    int tx = cx + radius - 3, ty = cy - radius + 2;
                    bevel(g, tx, ty, 6, 0xFF0D3029);
                    g.drawCenteredString(font, "✔", tx, ty - 4, GREEN);
                }
                int lines = font.split(goal.title(), labelWidth).size();
                centered(g, goal.title(), cx, main ? cy - radius - 4 - lines * 9 : cy + radius + 5, labelWidth, color);
            }
        };
        var tip = icon.getHoverName().copy();
        if (discovered.contains(goal)) tip.append("\n").append(text("seen"));
        if (goal == suggested) tip.append("\n").append(text("suggest"));
        control.setTooltip(Tooltip.create(tip));
        addRenderableWidget(control);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xB0080D17);
        MachineGuiTheme.frame(g, x, y, w, h, SIDE);
        g.fill(x + 9, footer, x + w - 9, footer + 1, 0xFF36516B);
        if (machine != null) {
            MachineTier tier = machine.tier();
            g.drawCenteredString(font, text("tier", tier.displayNumber(), tier.displayName()), x + (w - 103) / 2, y + 13, GOLD);
            g.drawString(font, machine.icon().getHoverName(), x + 12, footer + 9, MAIN, false);
            description(g, machine.tip(), w - 24, footer + 26);
            return;
        }
        Component heading = text("heading", STAGES.indexOf(stage) + 1, STAGES.size(), stage.title());
        g.drawCenteredString(font, heading, x + (w - 103) / 2, y + 13, WHITE);
        for (int i = x + 12; i < x + w - 8; i += 12)
            for (int j = y + 46; j < footer - 5; j += 12) g.fill(i, j, i + 1, j + 1, 0xFF20354B);
        for (int i = 1; i < stage.path().size(); i++) {
            int end = mainX(i) - radius - 6;
            g.fill(mainX(i - 1), mainY - 1, end, mainY + 1, MAIN);
            for (int d = 0; d < 4; d++) g.fill(end - d, mainY - d - 1, end - d + 1, mainY + d + 1, MAIN);
        }
        int join = (mainY + sideY) / 2;
        for (int i = 0; i < stage.branches().size(); i++) {
            int start = mainX(stage.path().indexOf(stage.branches().get(i).from()));
            int end = sideX(i);
            g.fill(start, mainY, start + 1, join + 1, SIDE);
            g.fill(Math.min(start, end), join, Math.max(start, end) + 1, join + 1, SIDE);
            g.fill(end, join, end + 1, sideY, SIDE);
        }
        boolean main = stage.path().contains(selected);
        var headingText = text(main ? "main" : "optional", selected.title());
        g.drawString(font, headingText, x + 12, footer + 8, main ? MAIN : SIDE, false);
        description(g, selected.tip(), w - 119, footer + 22);
    }

    private void description(GuiGraphics g, Component tip, int available, int top) {
        for (var line : font.split(tip, available)) {
            g.drawString(font, line, x + 12, top, WHITE, false);
            top += font.lineHeight;
        }
    }

    private void centered(GuiGraphics g, Component label, int cx, int top, int width, int color) {
        for (var line : font.split(label, width)) {
            g.drawString(font, line, cx - font.width(line) / 2, top, color, false);
            top += font.lineHeight;
        }
    }

    private static void bevel(GuiGraphics g, int x, int y, int r, int color) {
        g.fill(x - r, y - r + 4, x + r, y + r - 4, color);
        for (int i = 0; i < 4; i++) {
            g.fill(x - r + 4 - i, y - r + i, x + r - 4 + i, y - r + i + 1, color);
            g.fill(x - r + 4 - i, y + r - 1 - i, x + r - 4 + i, y + r - i, color);
        }
    }

    private Control button(int x, int y, int width, Component title, Runnable click) {
        return addRenderableWidget(new Control(x, y, width, 18, title, click));
    }

    private class Control extends AbstractButton {
        private final Runnable action;
        Control(int x, int y, int width, int height, Component label, Runnable action) {
            super(x, y, width, height, label);
            this.action = action;
        }
        @Override public void onPress() { action.run(); }
        @Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
        void panel(GuiGraphics g) {
            boolean hover = isHoveredOrFocused() && active;
            g.fill(getX(), getY(), getRight(), getBottom(), hover ? MAIN : 0xFF36516B);
            g.fill(getX() + 1, getY() + 1, getRight() - 1, getBottom() - 1, hover ? 0xFF27516A : 0xFF14263A);
        }
        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            panel(g);
            g.drawCenteredString(font, getMessage(), getX() + width / 2, getY() + 5, active ? WHITE : MUTED);
        }
    }

    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (dy == 0) return false;
        changePage(dy < 0 ? 1 : -1);
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE && machine != null) {
            select(selected);
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_LEFT) {
            changePage(key == GLFW.GLFW_KEY_RIGHT ? 1 : -1);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
