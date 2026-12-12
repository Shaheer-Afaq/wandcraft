package wandcraft.client.spell_renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import wandcraft.Wandcraft;
import wandcraft.casting.data.DomeData;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.spells.Spell;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.cos;
import static java.lang.Math.sin;


public class DomeRenderer implements ClientModInitializer {

    private record DomeState(double x, double y, double z, float radius, int color, float time) { }
    private List<DomeState> domes = List.of();

    private static DomeRenderer instance;
    private static final RenderPipeline DOME_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(Wandcraft.id("pipeline/dome"))
            .build()
    );

    private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector3f MODEL_OFFSET = new Vector3f();
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final StagedVertexBuffer STAGED_BUFFER = new StagedVertexBuffer(() -> "Waypoints Buffer", RenderType.SMALL_BUFFER_SIZE);
    private StagedVertexBuffer.Draw draw;

    public static DomeRenderer getInstance() {
        return instance;
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        LevelExtractionEvents.END_EXTRACTION.register(this::extractDome);
        LevelRenderEvents.BEFORE_RENDER_PASS.register(this::prepare);
        LevelRenderEvents.END_MAIN.register(_ -> STAGED_BUFFER.endFrame());
    }

    private void extractDome(LevelExtractionContext context){
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            domes = List.of();
            return;
        }

        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        List<DomeState> list = new ArrayList<>();
        for (Entity entity : mc.level.entitiesForRendering()){

            DomeData data = entity.getAttached(ModAttachments.DOME);
            if (data == null) continue;

            float age = mc.level.getGameTime() + partialTick - data.startTick();
            float p = age / data.duration();

            float alpha;
            if (p < data.fadeIn()) alpha = Mth.map(p, 0, 0.1f, 0, 1);
            else if (p < (1-data.fadeOut())) alpha = 1;
            else alpha = Mth.map(p, (1-data.fadeOut()), 1, 1, 0);

            int color = ARGB.color(alpha, data.color());

            float radius = data.radius();
            if (data.spell() == Spell.EMBER) radius = data.radius() * (1 + age * 0.025f);

            Vec3 pos = entity.getInterpolatedBoundingBox(partialTick).getCenter();
            list.add(new DomeState(pos.x, pos.y, pos.z, radius, color, mc.level.getGameTime() + partialTick));
        }
        domes = list;
    }

    private void prepare(LevelTerrainRenderContext context) {
        if (domes.isEmpty()) {this.draw = null; return;}

        VertexFormat formatBinding = DOME_PIPELINE.getVertexFormatBinding(0);
        assert formatBinding != null;
        PrimitiveTopology primitive = DOME_PIPELINE.getPrimitiveTopology();
        StagedVertexBuffer.Draw draw = STAGED_BUFFER.appendDraw(formatBinding, primitive, primitive == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);

        Vec3 camera = context.levelState().cameraRenderState.pos;
        Matrix4f matrix = new Matrix4f().translate((float) -camera.x, (float) -camera.y, (float) -camera.z);
        final VertexConsumer builder = STAGED_BUFFER.getVertexBuilder(draw);

        for (DomeState dome : domes) renderSphere(matrix, builder, dome, 24, 16);

        STAGED_BUFFER.upload();

        this.draw = draw;
    }

    private void renderSphere(Matrix4f matrix, VertexConsumer builder, DomeState dome, int segments, int rings) {
        for (int i = 0; i < rings; i++) {
            float lat0 = (float) Math.PI * (-0.5f + (float) i / rings);
            float lat1 = (float) Math.PI * (-0.5f + (float) (i + 1) / rings);
            for (int j = 0; j < segments; j++) {
                float lon0 = (float) (2 * Math.PI * j / segments);
                float lon1 = (float) (2 * Math.PI * (j + 1) / segments);
                addVertex(matrix, builder, dome, lat0, lon0);
                addVertex(matrix, builder, dome, lat0, lon1);
                addVertex(matrix, builder, dome, lat1, lon1);
                addVertex(matrix, builder, dome, lat1, lon0);
            }
        }
    }

    private void addVertex(Matrix4f matrix, VertexConsumer builder, DomeState dome, float lat, float lon){
        float t = dome.time();

        float x = (float) (cos(lat) * cos(lon) * dome.radius() + dome.x());
        float y = (float) (sin(lat) * dome.radius() + dome.y());
        float z = (float) (cos(lat) * sin(lon) * dome.radius() + dome.z());

        float brightness = 0.8f + 0.2f * (float) sin(lon * 5 - lat * 6 + t * 0.5);
        float alpha = 0.3f + 0.3f * (float) sin(lon * 5 + lat * 6 + t * 0.5);

        int color = ARGB.multiplyAlpha(ARGB.setBrightness(dome.color(), brightness), alpha);

        builder.addVertex(matrix, x, y, z).setColor(color);
    }

    public void draw(RenderPass renderPass) {
        if (this.draw == null) {
            return;
        }

        StagedVertexBuffer.ExecuteInfo info = STAGED_BUFFER.getExecuteInfo(this.draw);

        if (info == null) {
            return;
        }

        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(RenderSystem.getModelViewMatrixCopy(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);

        renderPass.pushDebugGroup(() -> "Fabric Docs Example Pipeline Rendering");
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(DOME_PIPELINE));

        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);

        // Bind texture if applicable:
        // Sampler0 is used for texture inputs in vertices
        // renderPass.setUniform("Sampler0", draw.textureSetup.texure0(), draw.textureSetup.sampler0());

        renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
        renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());

        renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
        renderPass.popDebugGroup();
    }

    public static void close() {
        STAGED_BUFFER.close();
    }

}
