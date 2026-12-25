package dev.boxadactle.coordinatesdisplay.renderer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ViewArea;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;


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

            ClientLevel level = ClientUtils.getClient().level;

            int cacheSize = level != null ? level.getChunkSource().getMaxChunksCount() : 0;
            int chunksLoaded = level != null ? level.getChunkSource().getLoadedChunksCount() : 0;
            Component cached = definition(translation("chunks.cached", value(Integer.toString(cacheSize))));
            Component memory = definition(translation("chunks.memory", value(Integer.toString(chunksLoaded))));

            right.addComponent(new ParagraphComponent(2, chunks, cached, memory));

            // C
            Component c = definition(translation("c"));

            ViewArea viewArea = level != null ? ClientUtils.getClient().levelRenderer.viewArea() : null;

            int renderedSections = viewArea != null ? ClientUtils.getClient().levelExtractor.countRenderedSections() : 0;
            int totalSections = viewArea != null ? viewArea.size() : 0;
            Component rendered = definition(translation("c.rendered", value(Integer.toString(renderedSections))));
            Component loaded = definition(translation("c.loaded", value(Integer.toString(totalSections))));

            right.addComponent(new ParagraphComponent(2, c, rendered, loaded));

            hud.addComponent(new LayoutContainerComponent(right));
        }

        return new PaddingLayout(x, y, config().padding, hud);
    }

}
