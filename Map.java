import java.awt.Color;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

public class Map {
    private final int mapSize;
    private final List<Triangle> map;
    private float[][] heightMap;

    private final float yScale;
    private final float scale;
    private final float mapCentre;

    private final int MAX_TRIS;
    private final TerrainChunk root;

    // Random variables
    private final float noiseOffsetX;
    private final float noiseOffsetZ;

    public Map(int mapSize, float yScale) {
        this.mapSize = mapSize;
        this.scale = 1f;
        this.yScale = yScale * this.scale;
        this.mapCentre = (mapSize - 1) / 2.0f;

        Random rng = new Random();
        noiseOffsetX = rng.nextFloat() * 10_000f;
        noiseOffsetZ = rng.nextFloat() * 10_000f;

        this.map = generateTriangles();

        this.MAX_TRIS = Math.max(mapSize, 64);
        this.root = new TerrainChunk(-mapCentre, mapCentre, -mapCentre, mapCentre, new ArrayList<>(this.map));
        subdivide(this.root);
    }
    
    // Getters & Setters
    public float[][] getHeightMap() {
        return heightMap;
    }

    public float getMapCentre() {
        return mapCentre;
    }

    public float getYScale() {
        return yScale;
    }

    public int getMapSize() { return mapSize; }

    public List<Triangle> getMap() { return map; }

    public TerrainChunk getRoot() { return root; }
    
    // Generating triangles for the map
    public List<Triangle> generateTriangles() {
        // Getting map of heights
        heightMap = generateNoise(mapSize);

        // Creating 2 triangles for each square on the grid
        List<Triangle> tris = new ArrayList<>();
        for (int i = 0; i < mapSize - 1; i++) {
        	for (int j = 0; j < mapSize - 1; j++) {
                float shade = (float) ((heightMap[i][j] + 1) / 2.0);
                Color c = new Color(shade, shade, shade);

                Vector3f v00 = new Vector3f(i - mapCentre, heightMap[i][j] * yScale, j - mapCentre);
                Vector3f v10 = new Vector3f((i + 1) - mapCentre, heightMap[i + 1][j] * yScale, j - mapCentre);
                Vector3f v01 = new Vector3f(i - mapCentre, heightMap[i][j + 1] * yScale, (j + 1) - mapCentre);
                Vector3f v11 = new Vector3f((i + 1) - mapCentre, heightMap[i + 1][j + 1] * yScale, (j + 1) - mapCentre);

                tris.add(new Triangle(v00, v10, v01, c));
                tris.add(new Triangle(v10, v11, v01, c));
            }
        }

        return tris;
    }

	// Generating noise map
    private float[][] generateNoise(int size) {
        float[][] array = new float[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                float x = (i + noiseOffsetX);
                float z = (j + noiseOffsetZ);
                array[i][j] = fbm(x, z);
            }
        }

        return array;
    }

    private float fbm(float x, float z) {
        int octaves = 5;
        float lacunarity = 2.0f;
        float persistence = 0.5f;

        float frequency = 0.02f / scale;
        float amplitude = 1.0f;

        float height = 0.0f;
        float maxAmplitude = 0.0f;

        for (int i = 0; i < octaves; i++) {
            height += Noise.noise(x * frequency, z * frequency, 1f) * amplitude;
            maxAmplitude += amplitude;

            frequency *= lacunarity;
            amplitude *= persistence;
        }

        return height / maxAmplitude;
    }

    private void subdivide(TerrainChunk node) {
        if (node.triangles.size() <= MAX_TRIS) {
            return;
        }

        node.children = new TerrainChunk[4];

        float midX = (node.minX + node.maxX) / 2f;
        float midZ = (node.minZ + node.maxZ) / 2f;

        node.children[0] = new TerrainChunk(node.minX, midX, node.minZ, midZ);
        node.children[1] = new TerrainChunk(midX, node.maxX, node.minZ, midZ);
        node.children[2] = new TerrainChunk(node.minX, midX, midZ, node.maxZ);
        node.children[3] = new TerrainChunk(midX, node.maxX, midZ, node.maxZ);

        for (Triangle t : node.triangles) {
            for (TerrainChunk child : node.children) {
                if (child.intersects(t)) {
                    child.triangles.add(t);
                }
            }
        }

        node.triangles.clear();

        for (TerrainChunk child : node.children) {
            subdivide(child);
        }
    }
}