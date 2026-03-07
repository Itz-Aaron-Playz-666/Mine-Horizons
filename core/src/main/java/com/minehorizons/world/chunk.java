package com.minehorizons.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;

public class Chunk implements Disposable {
    public static final int SIZE = 16;
    private final byte[] voxels = new byte[SIZE * SIZE * SIZE];
    private Mesh mesh;
    private boolean dirty = true;
    private final int worldX, worldY, worldZ; // chunk coordinates in chunk-space

    public Chunk(int worldX, int worldY, int worldZ) {
        this.worldX = worldX;
        this.worldY = worldY;
        this.worldZ = worldZ;
    }

    private int idx(int x, int y, int z) {
        return x + SIZE * (y + SIZE * z);
    }

    public byte getVoxel(int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= SIZE || y >= SIZE || z >= SIZE) return 0;
        return voxels[idx(x, y, z)];
    }

    public void setVoxel(int x, int y, int z, byte id) {
        if (x < 0 || y < 0 || z < 0 || x >= SIZE || y >= SIZE || z >= SIZE) return;
        voxels[idx(x, y, z)] = id;
        dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    /**
     * Rebuilds mesh on the calling thread. For large worlds, call from a background thread
     * and then upload vertex buffers on the render thread.
     */
    public void rebuildMesh() {
        // Naive meshing: create a cube face for every exposed side.
        // For production use greedy meshing to reduce triangles.
        // Each vertex: position (x,y,z) and uv (u,v) -> 5 floats per vertex
        float[] vertices = new float[SIZE * SIZE * SIZE * 6 * 4 * 5]; // over-alloc
        int vpos = 0;
        int[] indices = new int[SIZE * SIZE * SIZE * 6 * 6]; // over-alloc
        int ipos = 0;
        int vertexCount = 0;

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                for (int z = 0; z < SIZE; z++) {
                    byte id = getVoxel(x, y, z);
                    if (id == 0) continue;
                    // check 6 neighbors; if neighbor is empty, add face
                    // face generation helper adds 4 vertices and 6 indices
                    // Example: +X face
                    if (getVoxel(x + 1, y, z) == 0) {
                        // addFaceXPlus(...)
                        // simplified: add 4 vertices (pos + uv) and 6 indices
                        // compute world-space positions using chunk origin
                        float wx = worldX * SIZE + x;
                        float wy = worldY * SIZE + y;
                        float wz = worldZ * SIZE + z;
                        // vertex 0
                        vertices[vpos++] = wx + 1; vertices[vpos++] = wy;     vertices[vpos++] = wz;
                        vertices[vpos++] = 1f;   vertices[vpos++] = 0f;
                        // vertex 1
                        vertices[vpos++] = wx + 1; vertices[vpos++] = wy + 1; vertices[vpos++] = wz;
                        vertices[vpos++] = 1f;   vertices[vpos++] = 1f;
                        // vertex 2
                        vertices[vpos++] = wx + 1; vertices[vpos++] = wy + 1; vertices[vpos++] = wz + 1;
                        vertices[vpos++] = 0f;   vertices[vpos++] = 1f;
                        // vertex 3
                        vertices[vpos++] = wx + 1; vertices[vpos++] = wy;     vertices[vpos++] = wz + 1;
                        vertices[vpos++] = 0f;   vertices[vpos++] = 0f;

                        indices[ipos++] = vertexCount;
                        indices[ipos++] = vertexCount + 1;
                        indices[ipos++] = vertexCount + 2;
                        indices[ipos++] = vertexCount;
                        indices[ipos++] = vertexCount + 2;
                        indices[ipos++] = vertexCount + 3;
                        vertexCount += 4;
                    }
                    // repeat for other 5 faces...
                }
            }
        }

        // Trim arrays to actual size
        float[] finalVerts = new float[vpos];
        System.arraycopy(vertices, 0, finalVerts, 0, vpos);
        int[] finalIdx = new int[ipos];
        System.arraycopy(indices, 0, finalIdx, 0, ipos);

        // Dispose old mesh
        if (mesh != null) mesh.dispose();

        // Create mesh with position and UV attributes
        mesh = new Mesh(true, vertexCount, finalIdx.length,
                new VertexAttribute(Usage.Position, 3, "a_position"),
                new VertexAttribute(Usage.TextureCoordinates, 2, "a_texCoord0"));
        mesh.setVertices(finalVerts);
        mesh.setIndices(finalIdx);

        dirty = false;
    }

    public void render() {
        if (mesh == null) return;
        mesh.render(null, GL20.GL_TRIANGLES);
    }

    @Override
    public void dispose() {
        if (mesh != null) mesh.dispose();
    }
}
