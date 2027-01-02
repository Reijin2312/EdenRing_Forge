package paulevs.edenring.client.environment.renderers;



import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.math.Axis;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.phys.Vec3;
import org.betterx.bclib.util.BackgroundInfo;
import org.betterx.bclib.util.MHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.world.MoonInfo;
public class EdenSkyRenderer {
	private static final Identifier PLANET_TEXTURE = EdenRing.makeID("textures/environment/planet.png");
	private static final Identifier MOON_TEXTURE = EdenRing.makeID("textures/environment/moon.png");
	private static final Identifier RINGS_SOFT_TEXTURE = EdenRing.makeID("textures/environment/rings_soft.png");
	private static final Identifier RINGS_TEXTURE = EdenRing.makeID("textures/environment/rings.png");
	private static final Identifier HORIZON_BW = EdenRing.makeID("textures/environment/horizon_bw.png");
	private static final Identifier HORIZON = EdenRing.makeID("textures/environment/horizon.png");
	private static final Identifier NEBULA1 = EdenRing.makeID("textures/environment/nebula_1.png");
	private static final Identifier NEBULA2 = EdenRing.makeID("textures/environment/nebula_2.png");
	private static final Identifier STARS = EdenRing.makeID("textures/environment/stars.png");
	private static final Identifier SUN_FADE = EdenRing.makeID("textures/environment/sun_fade.png");
	private static final Identifier SUN = EdenRing.makeID("textures/environment/sun.png");
	private static final MoonInfo[] MOONS = new MoonInfo[8];
	
	private static BufferBuilder bufferBuilder;
	private static EdenMesh[] horizon;
	private static EdenMesh[] nebula;
	private static EdenMesh stars;

	private boolean shouldInit = true;

	private void init() {
		shouldInit = false;

		if (horizon == null) {
			horizon = new EdenMesh[3];
		}

		if (nebula == null) {
			nebula = new EdenMesh[3];
		}

		horizon[0] = buildBufferCylinder(horizon[0], 20);
		horizon[1] = buildBufferCylinder(horizon[1], 40);
		horizon[2] = buildBufferCylinder(horizon[2], 100);

		nebula[0] = buildBufferCylinder(nebula[0], 30);
		nebula[1] = buildBufferSquares(nebula[1], 20, 60, 10, 1, 235);
		nebula[2] = buildBufferSquares(nebula[2], 20, 60, 10, 1, 352);

		stars = buildBufferSquares(stars, 0.125, 0.875, 5000, 4, 41315);
		
		RandomSource random = new XoroshiroRandomSource(0);
		for (int i = 0; i < MOONS.length; i++) {
			MOONS[i] = new MoonInfo(random);
		}
	}
	public void render(ClientLevel level, float partialTick, Matrix4f positionMatrix) {
		if (!EdenRingClient.CLIENT_CONFIG.renderSky()) {
			return;
		}
		
		
		if (level == null) {
			return;
		}
		
		Minecraft minecraft = Minecraft.getInstance();
		PoseStack poseStack = new PoseStack();
		if (positionMatrix != null) {
			poseStack.mulPose(positionMatrix);
		}
		float tickDelta = partialTick;
		
		if (shouldInit) {
			init();
		}
		
		double time = (double) level.getGameTime() + tickDelta;
		double py = minecraft.player.position().y;
		float angle = Mth.clamp((float) (py - 128) * 0.0006F, -0.03F, 0.03F);
		float skyBlend = Mth.clamp((float) Math.abs(py - 128) * 0.006F, 0.0F, 1.0F);
		if (py < 0) {
			py = Mth.clamp(-py * 0.05, 0, 1);
		}
		else if (py < 256) {
			py = 0;
		}
		else {
			py = Mth.clamp((py - 256) * 0.05, 0, 1);
		}
		
		// Get Sky Color //
		
		Vec3 skyColor = getSkyColor(minecraft.gameRenderer.getMainCamera().position(), tickDelta, level);
		float skyR = Mth.lerp(skyBlend, (float) skyColor.x * 0.5F, 0);
		float skyG = Mth.lerp(skyBlend, (float) skyColor.y * 0.5F, 0);
		float skyB = Mth.lerp(skyBlend, (float) skyColor.z * 0.5F, 0);
		
		// Init Setup //
		
		EdenMesh.background(skyR, skyG, skyB, 1.0F);
        float dayTime = (level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE, minecraft.gameRenderer.getMainCamera().position()) / 360.0F);
		
		
		poseStack.pushPose();
		poseStack.mulPose(Axis.XP.rotation(-0.4F));
		poseStack.mulPose(Axis.YP.rotation((float) Math.PI * 0.5F - dayTime * (float) Math.PI * 2.0F));
		
		stars.sky(poseStack.last().pose(), STARS, 1.0F, 1.0F, 1.0F, skyBlend * 0.25F + 0.75F);
		
		float nebulaBlend = skyBlend * 0.75F + 0.25F;
		float nebulaBlend2 = nebulaBlend * 0.15F;
		nebula[1].sky(poseStack.last().pose(), NEBULA1, 1.0F, 1.0F, 1.0F, nebulaBlend2);
		
		nebula[2].sky(poseStack.last().pose(), NEBULA2, 1.0F, 1.0F, 1.0F, nebulaBlend2);
		
		nebula[0].sky(poseStack.last().pose(), HORIZON, 1.0F, 1.0F, 1.0F, nebulaBlend);
		
		// Render Sun //
		
		poseStack.pushPose();
		poseStack.mulPose(Axis.ZP.rotation((float) Math.PI * 0.5F));
		Matrix4f matrix = poseStack.last().pose();
		
		BufferBuilder sunFadeBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		sunFadeBuilder.addVertex(matrix, -80.0F, 100.0F, -80.0F).setUv(0.0F, 0.0F);
		sunFadeBuilder.addVertex(matrix,  80.0F, 100.0F, -80.0F).setUv(1.0F, 0.0F);
		sunFadeBuilder.addVertex(matrix,  80.0F, 100.0F,  80.0F).setUv(1.0F, 1.0F);
		sunFadeBuilder.addVertex(matrix, -80.0F, 100.0F,  80.0F).setUv(0.0F, 1.0F);
        EdenMesh.layer(sunFadeBuilder, SUN_FADE, new org.joml.Vector4f(skyR, skyG, skyB, 1.0F), false);
		
		float color = (float) Math.cos(dayTime * Math.PI * 2) * 1.1F;
		color = Mth.clamp(color, 0.3F, 1.0F);
		BufferBuilder sunBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		sunBuilder.addVertex(matrix, -30.0F, 100.0F, -30.0F).setUv(0.0F, 0.0F);
		sunBuilder.addVertex(matrix,  30.0F, 100.0F, -30.0F).setUv(1.0F, 0.0F);
		sunBuilder.addVertex(matrix,  30.0F, 100.0F,  30.0F).setUv(1.0F, 1.0F);
		sunBuilder.addVertex(matrix, -30.0F, 100.0F,  30.0F).setUv(0.0F, 1.0F);
        EdenMesh.layer(sunBuilder, SUN, new org.joml.Vector4f(1.0F, color, color, 1.0F), true);
		
		poseStack.popPose();
		
		poseStack.popPose();
		
		// Setup Perspective //
		
		
		// Render Rings Back //
		
		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		poseStack.mulPose(Axis.XP.rotation(angle));
		
		
		matrix = poseStack.last().pose();
		BufferBuilder ringsBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		ringsBuilder.addVertex(matrix, -130.0F, 0.0F, -130.0F).setUv(0.0F, 0.0F);
		ringsBuilder.addVertex(matrix,  130.0F, 0.0F, -130.0F).setUv(1.0F, 0.0F);
		ringsBuilder.addVertex(matrix,  130.0F, 0.0F,  130.0F).setUv(1.0F, 1.0F);
		ringsBuilder.addVertex(matrix, -130.0F, 0.0F,  130.0F).setUv(0.0F, 1.0F);
        EdenMesh.layer(ringsBuilder, RINGS_SOFT_TEXTURE, new org.joml.Vector4f(1.0F, 1.0F, 1.0F, 1.0F), false);
		
		poseStack.popPose();
		
		// Render Moons Back //
		
		int frame = (int) (dayTime * 12 + 0.5F);
		float v0 = frame / 12F;
		float v1 = v0 + 0.083F;
		
		for (int i = 0; i < MOONS.length; i++) {
			MoonInfo moon = MOONS[i];
			double position = moon.orbitState + dayTime * moon.speed;
			renderMoon(false, poseStack, position, moon.orbitRadius, moon.orbitAngle, moon.size, v0, v1, moon.color);
		}
		
		// Render Planet //
		
		poseStack.pushPose();
		poseStack.translate(0, 0, -100);
		
		matrix = poseStack.last().pose();
		BufferBuilder planetBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		planetBuilder.addVertex(matrix, -140,  140, 0.0F).setUv(0.0F, 0.0F);
		planetBuilder.addVertex(matrix,  140,  140, 0.0F).setUv(1.0F, 0.0F);
		planetBuilder.addVertex(matrix,  140, -140, 0.0F).setUv(1.0F, 1.0F);
		planetBuilder.addVertex(matrix, -140, -140, 0.0F).setUv(0.0F, 1.0F);
        EdenMesh.layer(planetBuilder, PLANET_TEXTURE, new org.joml.Vector4f(1.0F, 1.0F, 1.0F, 1.0F), false);
		
		poseStack.popPose();
		
		// Render Moons Front //
		
		for (int i = 0; i < MOONS.length; i++) {
			MoonInfo moon = MOONS[i];
			double position = moon.orbitState + dayTime * moon.speed;
			renderMoon(true, poseStack, position, moon.orbitRadius, moon.orbitAngle, moon.size, v0, v1, moon.color);
		}
		
		// Render Rings Front //
		
		if (py > 0) {
			poseStack.pushPose();
			poseStack.translate(0, 0, -100);
			poseStack.mulPose(Axis.XP.rotation(angle));
			matrix = poseStack.last().pose();
			BufferBuilder ringsFrontBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
			ringsFrontBuilder.addVertex(matrix, -130.0F, 0.001F,   0.0F).setUv(0.0F, 0.5F);
			ringsFrontBuilder.addVertex(matrix,  130.0F, 0.001F,   0.0F).setUv(1.0F, 0.5F);
			ringsFrontBuilder.addVertex(matrix,  130.0F, 0.001F, 130.0F).setUv(1.0F, 1.0F);
			ringsFrontBuilder.addVertex(matrix, -130.0F, 0.001F, 130.0F).setUv(0.0F, 1.0F);
        EdenMesh.layer(ringsFrontBuilder, RINGS_TEXTURE, new org.joml.Vector4f(1.0F, 1.0F, 1.0F, py > 0.5F ? 0.5F : (float) py), false);
			poseStack.popPose();
		}
		
		// Render Fog //
		
		if (py < 1) {
			
			if (BackgroundInfo.fogDensity > 1.5F) {
				float density = Mth.clamp(BackgroundInfo.fogDensity - 1.5F, 0, 1);
				poseStack.pushPose();
				poseStack.mulPose(Axis.YP.rotation((float) (-time * 0.00003)));
				horizon[1].sky(poseStack.last().pose(), HORIZON_BW,
					BackgroundInfo.fogColorRed * 0.7F,
					BackgroundInfo.fogColorGreen * 0.7F,
					BackgroundInfo.fogColorBlue * 0.7F,
					(1.0F - skyBlend) * density
				);
				poseStack.popPose();
			}
			
			poseStack.pushPose();
			poseStack.mulPose(Axis.YP.rotation((float) (time * 0.0002)));
			float density = Mth.clamp(BackgroundInfo.fogDensity, 1, 2);
			poseStack.popPose();
		}
        if (BackgroundInfo.blindness > 0) EdenMesh.background(0, 0, 0, BackgroundInfo.blindness);
    }

    private EdenMesh buildBufferCylinder(EdenMesh buffer, double height) {
		if (buffer != null) {
			buffer.close();
		}

		BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		makeCylinder(bufferBuilder, 16, height, 100);
		return EdenMesh.upload(bufferBuilder.buildOrThrow());
	}
	
	private void makeCylinder(BufferBuilder buffer, int segments, double height, double radius) {
		for (int i = 0; i < segments; i++) {
			double a1 = (double) i * Math.PI * 2.0 / (double) segments;
			double a2 = (double) (i + 1) * Math.PI * 2.0 / (double) segments;
			double px1 = Math.sin(a1) * radius;
			double pz1 = Math.cos(a1) * radius;
			double px2 = Math.sin(a2) * radius;
			double pz2 = Math.cos(a2) * radius;

			float u0 = (float) i / (float) segments;
			float u1 = (float) (i + 1) / (float) segments;

			buffer.addVertex((float) px1, (float) -height, (float) pz1).setUv(u0, 0);
			buffer.addVertex((float) px1, (float) height, (float) pz1).setUv(u0, 1);
			buffer.addVertex((float) px2, (float) height, (float) pz2).setUv(u1, 1);
			buffer.addVertex((float) px2, (float) -height, (float) pz2).setUv(u1, 0);
		}
	}
	
	private EdenMesh buildBufferSquares(EdenMesh buffer, double minSize, double maxSize, int count, int verticalCount, long seed) {
		if (buffer != null) {
			buffer.close();
		}

		BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		makeStars(bufferBuilder, minSize, maxSize, count, verticalCount, seed);
		return EdenMesh.upload(bufferBuilder.buildOrThrow());
	}
	
	private void makeStars(BufferBuilder buffer, double minSize, double maxSize, int count, int verticalCount, long seed) {
		RandomSource random = new XoroshiroRandomSource(seed);

		for (int i = 0; i < count; ++i) {
			double posX = random.nextDouble() * 2.0 - 1.0;
			double posY = random.nextDouble() * 2.0 - 1.0;
			double posZ = random.nextDouble() * 2.0 - 1.0;
			double size = MHelper.randRange(minSize, maxSize, random);
			double length = posX * posX + posY * posY + posZ * posZ;
			if (length < 1.0 && length > 0.001) {
				length = 1.0 / Math.sqrt(length);
				posX *= length;
				posY *= length;
				posZ *= length;
				double j = posX * 100.0;
				double k = posY * 100.0;
				double l = posZ * 100.0;
				double m = Math.atan2(posX, posZ);
				double n = Math.sin(m);
				double o = Math.cos(m);
				double p = Math.atan2(Math.sqrt(posX * posX + posZ * posZ), posY);
				double q = Math.sin(p);
				double r = Math.cos(p);
				double s = random.nextDouble() * Math.PI * 2.0;
				double t = Math.sin(s);
				double u = Math.cos(s);
				
				int pos = 0;
				float minV = verticalCount < 2 ? 0 : (float) random.nextInt(verticalCount) / verticalCount;
				for (int v = 0; v < 4; ++v) {
					double x = (double) ((v & 2) - 1) * size;
					double y = (double) ((v + 1 & 2) - 1) * size;
					double aa = x * u - y * t;
					double ab = y * u + x * t;
					double ad = aa * q + 0.0 * r;
					double ae = 0.0 * q - aa * r;
					double af = ae * n - ab * o;
					double ah = ab * n + ae * o;
					float texU = (pos >> 1) & 1;
					float texV = (float) (((pos + 1) >> 1) & 1) / verticalCount + minV;
					pos++;
					buffer.addVertex((float) (j + af), (float) (k + ad), (float) (l + ah)).setUv(texU, texV);
				}
			}
		}
	}
	
	private void renderMoon(boolean front, PoseStack matrices, double orbitPosition, float orbitRadius, float orbitAngle, float size, float v0, float v1, Vector3f color) {
		float offset2 = (float) Math.cos(orbitPosition);
		if (front && offset2 < 0) return;
		if (!front && offset2 >= 0) return;
		float offset1 = (float) Math.sin(orbitPosition);
		
		matrices.pushPose();
		matrices.translate(offset1 * (70 + orbitRadius), offset1 * orbitAngle, offset2 * orbitRadius - 100);
		
		Matrix4f matrix = matrices.last().pose();
		BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		bufferBuilder.addVertex(matrix, -size,  size, 0.0F).setUv(0.0F, v0);
		bufferBuilder.addVertex(matrix,  size,  size, 0.0F).setUv(1.0F, v0);
		bufferBuilder.addVertex(matrix,  size, -size, 0.0F).setUv(1.0F, v1);
		bufferBuilder.addVertex(matrix, -size, -size, 0.0F).setUv(0.0F, v1);
        EdenMesh.layer(bufferBuilder, MOON_TEXTURE, new org.joml.Vector4f(color.x(), color.y(), color.z(), 1F), false);
		
		matrices.popPose();
	}
	
	private Vec3 getSkyColor(Vec3 pos, float tickDelta, ClientLevel level) {
		int rgb = level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SKY_COLOR, pos);
        Vec3 color = new Vec3((rgb >> 16 & 255) / 255.0, (rgb >> 8 & 255) / 255.0, (rgb & 255) / 255.0);
        float light = Mth.cos((level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE, pos) / 360.0F) * MHelper.PI2) * 2.0F + 0.5F;
		light = Mth.clamp(light, 0.0f, 1.0f);
		return color.multiply(light, light, light);
	}
}
