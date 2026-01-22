public class Camera {
    // Camera variables
    public float yaw;
    public float pitch;

    public float x;
    public float y;
    public float z;

    private static final float SENSITIVITY = 0.1f;

    // Constructor
    public Camera() {
        this.yaw = (float) -90;//(1 * Math.PI / 4);
        this.pitch = (float) 200;

        this.x = 0;
        this.y = 0;
        this.z = 0;
    }

    public void turn(float dx, float dy) {
        yaw += dx * SENSITIVITY;
        pitch -= dy * SENSITIVITY;

        // Clamping pitch
        if (pitch > 230) pitch = 230;
        if (pitch < 150) pitch = 150;
    }

}