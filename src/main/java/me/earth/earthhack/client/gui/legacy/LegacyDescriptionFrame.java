package me.earth.earthhack.client.gui.legacy;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Port of impl/gui/click/frame/impl/DescriptionFrame. */
public final class LegacyDescriptionFrame extends LegacyFrame {
    /** Mirrors Click.descriptionFrame: components set the text while hovered. */
    public static LegacyDescriptionFrame active;

    private String description;

    public LegacyDescriptionFrame(float posX, float posY, float width, float height) {
        this("Description", posX, posY, width, height);
    }

    public LegacyDescriptionFrame(String label, float posX, float posY,
                                  float width, float height) {
        super(label, posX, posY, width, height);
        setExtended(true);
        active = this;
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        if (description == null || !LegacyClickGuiConfig.description()) {
            return;
        }
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        LegacyRender2D.catEars(context, getPosX(), getPosY(), getWidth());
        LegacyRender2D.rect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                LegacyClickGuiConfig.accent());
        LegacyRender2D.borderedRect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                0.5F, 0, 0xFF000000);
        LegacyRender2D.text(context, renderer, getLabel(), getPosX() + 3,
                getPosY() + getHeight() / 2F - (LegacyRender2D.textHeight(renderer) >> 1),
                0xFFFFFFFF);

        float y = getPosY() + 2 + (getHeight() / 2F) + LegacyRender2D.textHeight(renderer);
        List<String> lines = wrap(renderer, getDescription(), (int) getWidth() - 1);
        LegacyRender2D.rect(context,
                getPosX(), getPosY() + getHeight(),
                getPosX() + getWidth(),
                getPosY() + getHeight() + 3
                        + (LegacyRender2D.textHeight(renderer) + 1) * lines.size(),
                0x92000000);
        for (String line : lines) {
            LegacyRender2D.text(context, renderer, line, getPosX() + 3, y, 0xFFFFFFFF);
            y += LegacyRender2D.textHeight(renderer) + 1;
        }
    }

    private List<String> wrap(TextRenderer renderer, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        maxWidth = Math.max(1, maxWidth);
        for (String paragraph : text.split("\\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ", -1)) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (LegacyRender2D.textWidth(renderer, candidate) <= maxWidth
                        || line.length() == 0) {
                    line.setLength(0);
                    line.append(candidate);
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    @Override
    public void mouseReleased(Click click) {
        super.mouseReleased(click);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
