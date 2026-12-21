package com.github.alexthe666.alexsmobs.client.particle;

import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class ParticleStaticSpark extends Particle {
    public static final ParticleRenderType GROUP = new ParticleRenderType("alexsmobs:static_spark", "AMSS");
    public static final Identifier[] TEXTURES = new Identifier[8];
    private static final float[][] CORNERS = {{-1, -1, 1, 1}, {-1, 1, 1, 0}, {1, 1, 0, 0}, {1, -1, 0, 1}};
    private int decrement;
    private int textureIndex;
    private float size;

    static {
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = Identifier.withDefaultNamespace("textures/particle/generic_" + i + ".png");
        }
    }

    private ParticleStaticSpark(ClientLevel world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        super(world, x, y, z);
        this.setSize(1, 1);
        this.gravity = 0.0F;
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;
        this.lifetime = 10 + this.random.nextInt(15);
        this.textureIndex = this.random.nextInt(8);
        this.decrement = this.textureIndex > 0 ? this.lifetime / this.textureIndex : this.lifetime;
        this.size = this.random.nextFloat() * 0.2F + 0.2F;
    }

    @Override
    public void tick() {
        super.tick();
        this.xd *= 0.97D;
        this.yd *= 0.97D;
        this.zd *= 0.97D;
        if (this.textureIndex > 0 && this.age % this.decrement == 0) {
            this.textureIndex--;
        }
        if (this.size > 0.2F) {
            this.size -= 0.015F;
        }
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    private record Spark(Identifier texture, Vector3f[] corners) {
        void quad(PoseStack.Pose pose, VertexConsumer consumer) {
            for (int i = 0; i < 4; i++) {
                consumer.addVertex(pose, corners[i]).setColor(255, 255, 255, 255).setUv(CORNERS[i][2], CORNERS[i][3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0.0F, -1.0F, 0.0F);
            }
        }
    }

    public static class Group extends ParticleGroup<ParticleStaticSpark> {
        public Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTick) {
            Vec3 cam = camera.position();
            Quaternionf rotation = camera.rotation();
            List<Spark> sparks = new ArrayList<>();
            for (ParticleStaticSpark particle : this.particles) {
                if (!frustum.pointInFrustum(particle.x, particle.y, particle.z)) {
                    continue;
                }
                float x = (float) (Mth.lerp(partialTick, particle.xo, particle.x) - cam.x);
                float y = (float) (Mth.lerp(partialTick, particle.yo, particle.y) - cam.y);
                float z = (float) (Mth.lerp(partialTick, particle.zo, particle.z) - cam.z);
                Vector3f[] corners = new Vector3f[4];
                for (int i = 0; i < 4; i++) {
                    corners[i] = new Vector3f(CORNERS[i][0], CORNERS[i][1], 0.0F).rotate(rotation).mul(particle.size).add(x, y, z);
                }
                sparks.add(new Spark(TEXTURES[particle.textureIndex], corners));
            }
            return (collector, cameraState) -> {
                PoseStack poseStack = new PoseStack();
                for (Spark spark : sparks) {
                    collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(spark.texture()), spark::quad);
                    collector.order(1).submitCustomGeometry(poseStack, AMRenderTypes.STATIC_PARTICLE, spark::quad);
                }
            };
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new ParticleStaticSpark(worldIn, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
