package site.scalarstudios.slimewrestling.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;
import site.scalarstudios.slimewrestling.item.SlimeLensItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows a slime's color, heritage, generation and stats beside the crosshair while the player holds a Slime Lens and
 * looks at it. Uses the same lines as the Wrestling Slime item's tooltip.
 */
public class SlimeLensOverlay implements GuiLayer {
    private static final int OFFSET_FROM_CROSSHAIR = 12;
    private static final int PADDING = 4;
    private static final int LINE_HEIGHT = 10;
    private static final int BACKGROUND = 0xC0100818;
    private static final int BORDER = 0xFF5A3C8C;

    @Override
    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !(minecraft.crosshairPickEntity instanceof WrestlingSlime slime)) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SlimeLensItem) && !(player.getOffhandItem().getItem() instanceof SlimeLensItem)) {
            return;
        }

        List<Component> lines = new ArrayList<>();
        lines.add(slime.getDisplayName().copy().withStyle(ChatFormatting.WHITE));
        slime.getSlimeData().describe(lines::add);
        if (!slime.isLinked()) {
            lines.add(Component.translatable("tooltip.slimewrestling.unlinked").withStyle(ChatFormatting.AQUA));
        }

        Font font = minecraft.font;
        int width = 0;
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        int height = lines.size() * LINE_HEIGHT;
        int x = graphics.guiWidth() / 2 + OFFSET_FROM_CROSSHAIR;
        int y = graphics.guiHeight() / 2 - height / 2;

        graphics.fill(x - PADDING - 1, y - PADDING - 1, x + width + PADDING + 1, y + height + PADDING - 1, BORDER);
        graphics.fill(x - PADDING, y - PADDING, x + width + PADDING, y + height + PADDING - 2, BACKGROUND);
        for (Component line : lines) {
            graphics.text(font, line, x, y, 0xFFFFFFFF, true);
            y += LINE_HEIGHT;
        }
    }
}
