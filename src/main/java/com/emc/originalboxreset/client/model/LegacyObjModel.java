package com.emc.originalboxreset.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LegacyObjModel {
    private final List<Face> faces;

    private LegacyObjModel(List<Face> faces) {
        this.faces = faces;
    }

    public static LegacyObjModel load(ResourceManager resourceManager, ResourceLocation resourceLocation) throws IOException {
        List<Vector3f> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<Face> faces = new ArrayList<>();

        try (BufferedReader reader = resourceManager.openAsReader(resourceLocation)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.startsWith("v ")) {
                    String[] split = line.split("\\s+");
                    positions.add(new Vector3f(
                            Float.parseFloat(split[1]),
                            Float.parseFloat(split[2]),
                            Float.parseFloat(split[3])
                    ));
                } else if (line.startsWith("vt ")) {
                    String[] split = line.split("\\s+");
                    uvs.add(new float[]{
                            Float.parseFloat(split[1]),
                            Float.parseFloat(split[2])
                    });
                } else if (line.startsWith("f ")) {
                    String[] split = line.split("\\s+");
                    Vertex[] vertices = new Vertex[split.length - 1];
                    for (int i = 1; i < split.length; i++) {
                        String[] part = split[i].split("/");
                        Vector3f position = positions.get(Integer.parseInt(part[0]) - 1);
                        float[] uv = part.length > 1 && !part[1].isEmpty()
                                ? uvs.get(Integer.parseInt(part[1]) - 1)
                                : new float[]{0.0F, 0.0F};
                        vertices[i - 1] = new Vertex(position.x(), position.y(), position.z(), uv[0], uv[1]);
                    }
                    faces.add(new Face(vertices));
                }
            }
        }

        return new LegacyObjModel(faces);
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        PoseStack.Pose pose = poseStack.last();
        for (Face face : faces) {
            for (Vertex vertex : face.vertices) {
                vertexConsumer.vertex(pose.pose(), vertex.x, vertex.y, vertex.z)
                        .color(255, 255, 255, 255)
                        .uv(vertex.u, vertex.v)
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(pose.normal(), face.normal.x(), face.normal.y(), face.normal.z())
                        .endVertex();
            }
        }
    }

    private record Vertex(float x, float y, float z, float u, float v) {
    }

    private static class Face {
        private final Vertex[] vertices;
        private final Vector3f normal;

        private Face(Vertex[] vertices) {
            this.vertices = vertices;
            this.normal = calculateNormal(vertices);
        }

        private static Vector3f calculateNormal(Vertex[] vertices) {
            if (vertices.length < 3) {
                return new Vector3f(0.0F, 1.0F, 0.0F);
            }

            Vector3f a = new Vector3f(vertices[0].x, vertices[0].y, vertices[0].z);
            Vector3f b = new Vector3f(vertices[1].x, vertices[1].y, vertices[1].z);
            Vector3f c = new Vector3f(vertices[2].x, vertices[2].y, vertices[2].z);

            Vector3f edge1 = b.sub(a, new Vector3f());
            Vector3f edge2 = c.sub(a, new Vector3f());
            return edge1.cross(edge2).normalize();
        }
    }
}
