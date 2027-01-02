package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import paulevs.edenring.EdenRing;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public record EdenMesh(GpuBuffer buffer, int indices) implements AutoCloseable {
    private static final RenderPipeline SKY = pipeline("sky", false, BlendFunction.TRANSLUCENT);
    private static final RenderPipeline SUN = pipeline("sun", false, BlendFunction.ADDITIVE);
    private static final RenderPipeline SPRITE = pipeline("sprite", true, BlendFunction.TRANSLUCENT);
    private static final RenderPipeline SOLID = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(EdenRing.makeID("pipeline/background"))
            .withVertexShader("core/stars").withFragmentShader("core/stars")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS).build();

    private static RenderPipeline pipeline(String name, boolean colored, BlendFunction blend) {
        String shader = colored ? "core/position_tex_color" : "core/position_tex";
        return RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
                .withLocation(EdenRing.makeID("pipeline/" + name))
                .withVertexShader(shader).withFragmentShader(shader).withSampler("Sampler0")
                .withColorTargetState(new ColorTargetState(blend)).withCull(false)
                .withDepthStencilState(new DepthStencilState(colored ? CompareOp.LESS_THAN_OR_EQUAL : CompareOp.ALWAYS_PASS, colored))
                .withVertexFormat(colored ? DefaultVertexFormat.POSITION_TEX_COLOR : DefaultVertexFormat.POSITION_TEX,
                        VertexFormat.Mode.QUADS).build();
    }

    public static void register(RegisterRenderPipelinesEvent event) {
        for (var pipeline : java.util.List.of(SKY, SUN, SPRITE, SOLID)) event.registerPipeline(pipeline);
    }

    public static EdenMesh upload(MeshData mesh) {
        try (mesh) {
            var gpu = RenderSystem.getDevice().createBuffer(() -> "Eden Ring sky", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            return new EdenMesh(gpu, mesh.drawState().indexCount());
        }
    }

    public static void sprites(BufferBuilder builder, Identifier texture) {
        try (var mesh = upload(builder.buildOrThrow())) {
            mesh.draw(new Matrix4f(), texture, new Vector4f(1), SPRITE);
        }
    }

    static void layer(BufferBuilder builder, Identifier texture, Vector4f color, boolean additive) {
        try (var mesh = upload(builder.buildOrThrow())) {
            mesh.draw(new Matrix4f(), texture, color, additive ? SUN : SKY);
        }
    }

    static void background(float r, float g, float b, float a) {
        var builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        builder.addVertex(-100, -100, -1);
        builder.addVertex(100, -100, -1);
        builder.addVertex(100, 100, -1);
        builder.addVertex(-100, 100, -1);
        try (var mesh = upload(builder.buildOrThrow())) {
            mesh.draw(new Matrix4f(), null, new Vector4f(r,g,b,a), SOLID);
        }
    }

    void sky(Matrix4f view, Identifier texture, float r, float g, float b, float a) {
        if (a > 0) draw(view, texture, new Vector4f(r,g,b,a), SKY);
    }

    private void draw(Matrix4f view, Identifier id, Vector4f tint, RenderPipeline pipeline) {
        var client = Minecraft.getInstance();
        var target = client.getMainRenderTarget();
        var texture = id == null ? null : client.getTextureManager().getTexture(id);
        var transform = RenderSystem.getDynamicUniforms().writeTransform(view, tint, new Vector3f(), new Matrix4f());
        var quads = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        var indexBuffer = quads.getBuffer(indices);
        try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Eden Ring environment", target.getColorTextureView(), OptionalInt.empty(),
                target.getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transform);
            pass.setVertexBuffer(0, buffer);
            if (texture != null) pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
            pass.setIndexBuffer(indexBuffer, quads.type());
            pass.drawIndexed(0, 0, indices, 1);
        }
    }

    @Override public void close() { buffer.close(); }
}
