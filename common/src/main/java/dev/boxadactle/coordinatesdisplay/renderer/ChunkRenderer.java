package dev.boxadactle.coordinatesdisplay.renderer;

import dev.boxadactle.boxlib.layouts.RenderingLayout;
import dev.boxadactle.boxlib.layouts.component.LayoutContainerComponent;
import dev.boxadactle.boxlib.layouts.component.ParagraphComponent;
import dev.boxadactle.boxlib.layouts.layout.ColumnLayout;
import dev.boxadactle.boxlib.layouts.layout.PaddingLayout;
import dev.boxadactle.boxlib.layouts.layout.RowLayout;
import dev.boxadactle.boxlib.math.geometry.Vec2;
import dev.boxadactle.boxlib.util.ClientUtils;
import dev.boxadactle.coordinatesdisplay.ModUtil;
import dev.boxadactle.coordinatesdisplay.HudDisplayMode;
import dev.boxadactle.coordinatesdisplay.HudRenderer;
import dev.boxadactle.coordinatesdisplay.position.Position;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@HudDisplayMode(
        value = "chunk",
        hasXYZ = false,
        hasBiome = false,
        hasDimension = false,
        hasChunkData = false,
        hasDirection = false,
        hasDirectionInt = false,
        hasMCVersion = false,
        hasDay = false,
        hasTime = false
)
public class ChunkRenderer implements HudRenderer {

    int countRenderedSections() {
        int rendered = 0;

        for (SectionRenderDispatcher.RenderSection section : ClientUtils.getClient().levelRenderer.visibleSections()) {
            if (section.getSectionMesh().hasRenderableLayers()) {
                ++rendered;
            }
        }

        return rendered;
    }

    @Override
    public RenderingLayout renderOverlay(int x, int y, Position pos) {
        RowLayout hud = new RowLayout(0, 0, config().textPadding);

        {
            ColumnLayout left = new ColumnLayout(0, 0, config().textPadding);

            // position
            Vec2<Integer> chunkPos = pos.position.getChunkPos();
            Component position = definition(translation("position"));
            Component chunkX = definition(GlobalTexts.CHUNK_X, value(Integer.toString(chunkPos.getX())));
            Component chunkY = definition(GlobalTexts.CHUNK_Y, value(Integer.toString(pos.position.getChunkY())));
            Component chunkZ = definition(GlobalTexts.CHUNK_Z, value(Integer.toString(chunkPos.getY())));

            left.addComponent(new ParagraphComponent(2, position, chunkX, chunkY, chunkZ));

            // region
            ChunkPos chunkPos1 = ChunkPos.containing(ModUtil.toBlockPos(pos.position.getBlockPos()));
            Component region = definition(translation("region"));
            Component rFile = value(String.format("r.%d.%d.mca", chunkPos1.getRegionX(), chunkPos1.getRegionZ()));
            Component localRegion = value(String.format("%d %d", chunkPos1.getRegionLocalX(), chunkPos1.getRegionLocalZ()));

            left.addComponent(new ParagraphComponent(2, region, rFile, localRegion));

            hud.addComponent(new LayoutContainerComponent(left));
        }

        {
            ColumnLayout right = new ColumnLayout(0, 0, config().textPadding);

            // Chunks[C]
            Component chunks = definition(translation("chunks"));
            String var1 = ClientUtils.getClient().level != null ? ClientUtils.getClient().level.getChunkSource().gatherStats() : "Chunks[C] W: 0/0";

            Pattern chunksPattern = Pattern.compile("Client Chunk Cache: (\\d+), (\\d+)");
            Matcher chunksMatcher = chunksPattern.matcher(var1);
            boolean var3 = chunksMatcher.find();
            Component cached = definition(translation("chunks.cached", value(var3 ? chunksMatcher.group(1) : "0")));
            Component memory = definition(translation("chunks.memory", value(var3 ? chunksMatcher.group(2) : "0")));

            right.addComponent(new ParagraphComponent(2, chunks, cached, memory));

            // C
            Component c = definition(translation("c"));
            Component rendered;
            Component loaded;
            if (ClientUtils.getClient().level != null) {
                ViewArea viewArea = ClientUtils.getClient().levelRenderer.viewArea();
                rendered = definition(translation("c.rendered", value(Integer.toString(viewArea != null ? countRenderedSections() : 0))));
                loaded = definition(translation("c.loaded", value(Integer.toString(viewArea != null ? viewArea.sectionCount() : 0))));
            } else {
                rendered = definition(translation("c.rendered", value("0")));
                loaded = definition(translation("c.loaded", value("0")));
            }

            right.addComponent(new ParagraphComponent(2, c, rendered, loaded));

            hud.addComponent(new LayoutContainerComponent(right));
        }

        return new PaddingLayout(x, y, config().padding, hud);
    }

}
