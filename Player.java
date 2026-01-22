public class Player {
    // Movement vectors
    private final Vector3f position;
    private final Vector3f desiredVelocity;
    private final Vector3f forward;
    private final Vector3f right;

    private static final float jumpForce = 9.8f;
    private static final float gravity = -9.8f;
    private float upVelocity;

    // Movement variables
    private static final float speed = 5.0f;
    private static final float sprintModifier = 3.5f;
    private boolean isJumping = false;


    // Camera variables
    private final Camera camera;
	private static final float EYE_HEIGHT = 2f ;

    // Constructor
    public Player(int x, int y, int z) {
        this.position = new Vector3f(x, y, z);
        this.desiredVelocity = new Vector3f();

        this.forward = new Vector3f();
        this.right = new Vector3f();

        this.camera = new Camera();
    }

    // Getters & Setters
    public Camera getCamera() {
        return camera;
    }

    public Vector3f getPosition() {
        return position;
    }

    // Applying movement to player
    public void move(double dt, float xAxis, float yAxis, boolean sprinting) {
        float rad = (float) Math.toRadians(camera.yaw);

        forward.set((float) Math.sin(rad), 0, (float) -Math.cos(rad));
        right.set((float) Math.cos(rad), 0, (float) Math.sin(rad));

        desiredVelocity.reset();

        float targetSpeed = speed * (sprinting ? sprintModifier : 1);

        desiredVelocity.x = forward.x * yAxis + right.x * xAxis;
        desiredVelocity.z = forward.z * yAxis + right.z * xAxis;

        if (desiredVelocity.lengthSquared() > 0) {
            desiredVelocity.normalize().mul(targetSpeed);
            position.add(desiredVelocity.mul((float) dt));
        }

        // Camera
        camera.x = position.x;
        camera.z = position.z;
    }

    public void jump() {
        if (!isJumping) {
            isJumping = true;
            upVelocity = jumpForce;
        }
    }

	public void updateY(double dt, float ground) {
        if (isJumping) {
            position.y += (float) (upVelocity * dt);
            upVelocity += (float) (gravity * dt);
            if (position.y < ground) {
                position.y = ground;
                isJumping = false;
            }
        } else {
            position.y = ground;
        }

        camera.y = position.y + EYE_HEIGHT;
	}

	public void turn(float dx, float dy) {
        camera.turn(dx, dy);
	}

}