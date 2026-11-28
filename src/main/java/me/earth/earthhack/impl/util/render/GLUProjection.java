package me.earth.earthhack.impl.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * Projects camera-relative world coordinates to GUI coordinates. The archived
 * implementation read the fixed-function model-view/projection matrices with
 * GLU; 1.21.11 supplies JOML matrices through {@link RenderAdapter}, so the
 * projection is performed here without any GL calls.
 */
public final class GLUProjection
{
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private Matrix4f view;
    private Matrix4f projection;

    private Vector3D frustumPos = new Vector3D(0.0, 0.0, 0.0);
    private Vector3D[] frustum;
    private Vector3D[] invFrustum;
    private Vector3D viewVec = new Vector3D(0.0, 0.0, -1.0);
    private Vector3D lookVec = new Vector3D(0.0, 0.0, -1.0);

    private double displayWidth = 1.0;
    private double displayHeight = 1.0;
    private double widthScale = 1.0;
    private double heightScale = 1.0;
    private double bra = 45.0;
    private double bla = 315.0;
    private double tra = 135.0;
    private double tla = 225.0;
    private float fovX = 90.0F;
    private float fovY = 90.0F;

    private Line rb = new Line(0.0, 0.0, 0.0, 1.0, 0.0, 0.0);
    private Line tb = new Line(0.0, 0.0, 0.0, 1.0, 0.0, 0.0);
    private Line lb = new Line(0.0, 0.0, 0.0, 0.0, 1.0, 0.0);
    private Line bb = new Line(0.0, 0.0, 0.0, 1.0, 0.0, 0.0);

    private static GLUProjection instance;

    private GLUProjection() { }

    public static GLUProjection getInstance()
    {
        if (instance == null)
        {
            instance = new GLUProjection();
        }
        return instance;
    }

    /**
     * Updates the matrices from the active render event. Callers that already
     * have raw matrices can still use the legacy buffer overload below.
     */
    public void updateMatrices()
    {
        Camera camera = RenderAdapter.camera();
        if (camera == null)
        {
            return;
        }
        Quaternionf rotation = camera.getRotation();
        this.view = new Matrix4f().rotation(rotation).invert();
        this.projection = mc.gameRenderer.getBasicProjectionMatrix(
                mc.options.getFov().getValue());

        int framebufferWidth = RenderAdapter.window() == null
                ? mc.getWindow().getWidth()
                : RenderAdapter.window().getWidth();
        int framebufferHeight = RenderAdapter.window() == null
                ? mc.getWindow().getHeight()
                : RenderAdapter.window().getHeight();
        this.displayWidth = Math.max(1.0, framebufferWidth);
        this.displayHeight = Math.max(1.0, framebufferHeight);
        this.widthScale = (double) RenderAdapter.scaledWidth() / displayWidth;
        this.heightScale = (double) RenderAdapter.scaledHeight() / displayHeight;

        deriveCamera(camera.getCameraPos().x, camera.getCameraPos().y,
                camera.getCameraPos().z, camera.getYaw(), camera.getPitch());
    }

    /**
     * Compatibility overload for callers that already captured matrices.
     */
    public void updateMatrices(IntBuffer viewport,
                               FloatBuffer modelview,
                               FloatBuffer projection,
                               double widthScale,
                               double heightScale)
    {
        this.view = fromBuffer(modelview);
        this.projection = fromBuffer(projection);
        this.widthScale = widthScale;
        this.heightScale = heightScale;
        this.displayWidth = Math.max(1.0, viewport == null || viewport.limit() < 3
                ? mc.getWindow().getWidth() : viewport.get(2));
        this.displayHeight = Math.max(1.0, viewport == null || viewport.limit() < 4
                ? mc.getWindow().getHeight() : viewport.get(3));
        deriveCamera(0.0, 0.0, 0.0, mc.player == null ? 0.0F : mc.player.getYaw(),
                mc.player == null ? 0.0F : mc.player.getPitch());
    }

    private void deriveCamera(double camX, double camY, double camZ,
                              double yaw, double pitch)
    {
        if (projection == null)
        {
            return;
        }
        float projectionY = projection.m11();
        if (Math.abs(projectionY) > 1.0e-6F)
        {
            float radians = (float) Math.atan(1.0F / projectionY) * 2.0F;
            fovY = (float) Math.toDegrees(radians);
        }
        fovX = (float) Math.toDegrees(2.0 * Math.atan(
                (displayWidth / displayHeight) * Math.tan(Math.toRadians(fovY) / 2.0)));

        frustumPos = new Vector3D(camX, camY, camZ);
        frustum = getFrustum(camX, camY, camZ, yaw, pitch, fovY, 1.0,
                displayWidth / displayHeight);
        invFrustum = getFrustum(camX, camY, camZ, yaw - 180.0, -pitch, fovY, 1.0,
                displayWidth / displayHeight);
        viewVec = getRotationVector(yaw, pitch).normalized();
        lookVec = viewVec.copy();

        double diagonal = Math.sqrt(displayWidth * widthScale * displayWidth * widthScale
                + displayHeight * heightScale * displayHeight * heightScale);
        bra = Math.toDegrees(Math.acos((displayHeight * heightScale) / diagonal));
        bla = 360.0 - bra;
        tra = bla - 180.0;
        tla = bra + 180.0;

        double scaledWidth = displayWidth * widthScale;
        double scaledHeight = displayHeight * heightScale;
        rb = new Line(scaledWidth, 0.0, 0.0, 0.0, 1.0, 0.0);
        tb = new Line(0.0, 0.0, 0.0, 1.0, 0.0, 0.0);
        lb = new Line(0.0, 0.0, 0.0, 0.0, 1.0, 0.0);
        bb = new Line(0.0, scaledHeight, 0.0, 1.0, 0.0, 0.0);
    }

    private static Matrix4f fromBuffer(FloatBuffer buffer)
    {
        if (buffer == null || buffer.limit() < 16)
        {
            return null;
        }
        buffer.rewind();
        Matrix4f matrix = new Matrix4f();
        for (int column = 0; column < 4; column++)
        {
            for (int row = 0; row < 4; row++)
            {
                matrix.set(column, row, buffer.get());
            }
        }
        return matrix;
    }

    /**
     * Projects camera-relative coordinates to scaled GUI coordinates.
     */
    public Projection project(double x, double y, double z,
                              ClampMode clampModeOutside,
                              boolean extrudeInverted)
    {
        if (view == null || projection == null)
        {
            return new Projection(0.0, 0.0, Projection.Type.FAIL);
        }

        Vector4f clip = new Vector4f((float) x, (float) y, (float) z, 1.0F);
        projection.mul(view, new Matrix4f()).transform(clip);
        if (Math.abs(clip.w) < 1.0e-6F)
        {
            return new Projection(0.0, 0.0, Projection.Type.FAIL);
        }

        boolean behind = clip.w < 0.0F;
        double ndcX = clip.x / clip.w;
        double ndcY = clip.y / clip.w;
        double ndcZ = clip.z / clip.w;
        double screenWidth = displayWidth * widthScale;
        double screenHeight = displayHeight * heightScale;
        double guiX = (ndcX * 0.5 + 0.5) * screenWidth;
        double guiY = (-ndcY * 0.5 + 0.5) * screenHeight;

        boolean inside = !behind
                && ndcX >= -1.0 && ndcX <= 1.0
                && ndcY >= -1.0 && ndcY <= 1.0
                && clip.z >= -clip.w && clip.z <= clip.w;
        if (inside)
        {
            return new Projection(guiX, guiY, ndcZ, Projection.Type.INSIDE);
        }

        Projection.Type outsideType = behind
                ? Projection.Type.INVERTED
                : Projection.Type.OUTSIDE;
        if (extrudeInverted && behind)
        {
            guiX = screenWidth - guiX;
            guiY = screenHeight - guiY;
        }
        if (clampModeOutside == null || clampModeOutside == ClampMode.NONE)
        {
            return new Projection(guiX, guiY, outsideType);
        }

        if (clampModeOutside == ClampMode.ORTHOGONAL)
        {
            guiX = Math.max(0.0, Math.min(screenWidth, guiX));
            guiY = Math.max(0.0, Math.min(screenHeight, guiY));
            return new Projection(guiX, guiY, outsideType);
        }

        double centerX = screenWidth / 2.0;
        double centerY = screenHeight / 2.0;
        double dx = guiX - centerX;
        double dy = guiY - centerY;
        if (Math.abs(dx) < 1.0e-6 && Math.abs(dy) < 1.0e-6)
        {
            return new Projection(centerX, centerY, outsideType);
        }

        Line vectorLine = new Line(centerX, centerY, 0.0, dx, dy, 0.0);
        double angle = Math.toDegrees(Math.acos(dy / Math.sqrt(dx * dx + dy * dy)));
        if (dx < 0.0)
        {
            angle = 360.0 - angle;
        }
        Vector3D intersect;
        if (angle >= bra && angle < tra)
        {
            intersect = rb.intersect(vectorLine);
        }
        else if (angle >= tra && angle < tla)
        {
            intersect = tb.intersect(vectorLine);
        }
        else if (angle >= tla && angle < bla)
        {
            intersect = lb.intersect(vectorLine);
        }
        else
        {
            intersect = bb.intersect(vectorLine);
        }
        return new Projection(intersect.x, intersect.y, outsideType);
    }

    public boolean[] doFrustumCheck(Vector3D[] frustumCorners,
                                    Vector3D frustumPos,
                                    double x, double y, double z)
    {
        Vector3D point = new Vector3D(x, y, z);
        boolean c1 = crossPlane(new Vector3D[]{frustumPos, frustumCorners[3], frustumCorners[0]}, point);
        boolean c2 = crossPlane(new Vector3D[]{frustumPos, frustumCorners[0], frustumCorners[1]}, point);
        boolean c3 = crossPlane(new Vector3D[]{frustumPos, frustumCorners[1], frustumCorners[2]}, point);
        boolean c4 = crossPlane(new Vector3D[]{frustumPos, frustumCorners[2], frustumCorners[3]}, point);
        return new boolean[]{c1, c2, c3, c4};
    }

    public boolean crossPlane(Vector3D[] plane, Vector3D point)
    {
        Vector3D zero = new Vector3D(0.0, 0.0, 0.0);
        Vector3D e0 = plane[1].sub(plane[0]);
        Vector3D e1 = plane[2].sub(plane[0]);
        Vector3D normal = e0.cross(e1).snormalize();
        double d = zero.sub(normal).dot(plane[2]);
        return normal.dot(point) + d >= 0.0;
    }

    public Vector3D[] getFrustum(double x, double y, double z,
                                 double rotationYaw, double rotationPitch,
                                 double fov, double farDistance,
                                 double aspectRatio)
    {
        double hFar = 2.0 * Math.tan(Math.toRadians(fov / 2.0)) * farDistance;
        double wFar = hFar * aspectRatio;
        Vector3D view = getRotationVector(rotationYaw, rotationPitch).snormalize();
        Vector3D up = getRotationVector(rotationYaw, rotationPitch - 90.0).snormalize();
        Vector3D right = getRotationVector(rotationYaw + 90.0, 0.0).snormalize();
        Vector3D camPos = new Vector3D(x, y, z);
        Vector3D look = view.add(camPos);
        Vector3D fc = new Vector3D(look.x * farDistance,
                look.y * farDistance, look.z * farDistance);
        Vector3D topLeft = new Vector3D(
                fc.x + up.x * hFar / 2.0 - right.x * wFar / 2.0,
                fc.y + up.y * hFar / 2.0 - right.y * wFar / 2.0,
                fc.z + up.z * hFar / 2.0 - right.z * wFar / 2.0);
        Vector3D downLeft = new Vector3D(
                fc.x - up.x * hFar / 2.0 - right.x * wFar / 2.0,
                fc.y - up.y * hFar / 2.0 - right.y * wFar / 2.0,
                fc.z - up.z * hFar / 2.0 - right.z * wFar / 2.0);
        Vector3D topRight = new Vector3D(
                fc.x + up.x * hFar / 2.0 + right.x * wFar / 2.0,
                fc.y + up.y * hFar / 2.0 + right.y * wFar / 2.0,
                fc.z + up.z * hFar / 2.0 + right.z * wFar / 2.0);
        Vector3D downRight = new Vector3D(
                fc.x - up.x * hFar / 2.0 + right.x * wFar / 2.0,
                fc.y - up.y * hFar / 2.0 + right.y * wFar / 2.0,
                fc.z - up.z * hFar / 2.0 + right.z * wFar / 2.0);
        return new Vector3D[]{topLeft, downLeft, downRight, topRight};
    }

    public Vector3D[] getFrustum()
    {
        return frustum;
    }

    public float getFovX()
    {
        return fovX;
    }

    public float getFovY()
    {
        return fovY;
    }

    public Vector3D getLookVector()
    {
        return lookVec;
    }

    public Vector3D getCamPos()
    {
        return frustumPos;
    }

    public Vector3D getRotationVector(double rotYaw, double rotPitch)
    {
        double c = Math.cos(-rotYaw * 0.017453292F - Math.PI);
        double s = Math.sin(-rotYaw * 0.017453292F - Math.PI);
        double nc = -Math.cos(-rotPitch * 0.017453292F);
        double ns = Math.sin(-rotPitch * 0.017453292F);
        return new Vector3D(s * nc, ns, c * nc);
    }

    public static final class Line
    {
        public double x;
        public double y;
        public double z;
        public double dx;
        public double dy;
        public double dz;

        public Line(double x, double y, double z,
                    double dx, double dy, double dz)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
        }

        public Vector3D intersect(Line line)
        {
            double[] d = new double[]{
                    line.x - x, line.y - y, line.z - z};
            double determinant = dx * line.dy - dy * line.dx;
            if (Math.abs(determinant) < 1.0e-9)
            {
                return new Vector3D(0.0, 0.0, 0.0);
            }
            double t = (d[0] * line.dy - d[1] * line.dx) / determinant;
            return new Vector3D(x + dx * t, y + dy * t, z + dz * t);
        }
    }

    public static final class Vector3D
    {
        public double x;
        public double y;
        public double z;

        public Vector3D(double x, double y, double z)
        {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public Vector3D copy()
        {
            return new Vector3D(x, y, z);
        }

        public Vector3D intersect(Line line)
        {
            Vector3D zero = new Vector3D(0.0, 0.0, 0.0);
            Vector3D n = zero.cross(new Vector3D(line.dx, line.dy, line.dz));
            double d = n.dot(new Vector3D(line.x, line.y, line.z));
            double t = (d - n.dot(this)) / (n.dot(new Vector3D(0.0, 0.0, 1.0)) == 0.0 ? 1.0 : 1.0);
            return new Vector3D(x, y + t, z);
        }

        public Vector3D intersectPlane(Vector3D pointOnPlane, Vector3D planeNormal)
        {
            double denominator = planeNormal.dot(new Vector3D(1.0, 0.0, 0.0));
            double distance = -planeNormal.dot(pointOnPlane);
            if (denominator == 0.0)
            {
                return copy();
            }
            double t = (distance - planeNormal.dot(this)) / denominator;
            return new Vector3D(x + t, y, z);
        }

        public Vector3D add(Vector3D v)
        {
            return new Vector3D(x + v.x, y + v.y, z + v.z);
        }

        public Vector3D add(double addX, double addY, double addZ)
        {
            return new Vector3D(x + addX, y + addY, z + addZ);
        }

        public Vector3D sub(Vector3D v)
        {
            return new Vector3D(x - v.x, y - v.y, z - v.z);
        }

        public Vector3D sub(double subX, double subY, double subZ)
        {
            return new Vector3D(x - subX, y - subY, z - subZ);
        }

        public Vector3D normalized()
        {
            double length = length();
            return length == 0.0 ? copy()
                    : new Vector3D(x / length, y / length, z / length);
        }

        public double dot(Vector3D v)
        {
            return x * v.x + y * v.y + z * v.z;
        }

        public Vector3D cross(Vector3D v)
        {
            return new Vector3D(y * v.z - z * v.y,
                    z * v.x - x * v.z,
                    x * v.y - y * v.x);
        }

        public Vector3D mul(double m)
        {
            return new Vector3D(x * m, y * m, z * m);
        }

        public Vector3D div(double d)
        {
            return new Vector3D(x / d, y / d, z / d);
        }

        public double length()
        {
            return Math.sqrt(x * x + y * y + z * z);
        }

        public Vector3D sadd(Vector3D v)
        {
            x += v.x;
            y += v.y;
            z += v.z;
            return this;
        }

        public Vector3D sadd(double addX, double addY, double addZ)
        {
            x += addX;
            y += addY;
            z += addZ;
            return this;
        }

        public Vector3D ssub(Vector3D v)
        {
            x -= v.x;
            y -= v.y;
            z -= v.z;
            return this;
        }

        public Vector3D ssub(double subX, double subY, double subZ)
        {
            x -= subX;
            y -= subY;
            z -= subZ;
            return this;
        }

        public Vector3D snormalize()
        {
            double length = length();
            if (length != 0.0)
            {
                x /= length;
                y /= length;
                z /= length;
            }
            return this;
        }

        public Vector3D scross(Vector3D v)
        {
            double nx = y * v.z - z * v.y;
            double ny = z * v.x - x * v.z;
            double nz = x * v.y - y * v.x;
            x = nx;
            y = ny;
            z = nz;
            return this;
        }

        public Vector3D smul(double m)
        {
            x *= m;
            y *= m;
            z *= m;
            return this;
        }

        public Vector3D sdiv(double d)
        {
            x /= d;
            y /= d;
            z /= d;
            return this;
        }

        @Override
        public String toString()
        {
            return "(X: " + x + " Y: " + y + " Z: " + z + ")";
        }
    }

    public static final class Projection
    {
        public enum Type
        {
            INSIDE, OUTSIDE, INVERTED, FAIL
        }

        private final double x;
        private final double y;
        private final double z;
        private final Type type;

        public Projection(double x, double y, Type type)
        {
            this(x, y, 0.0, type);
        }

        public Projection(double x, double y, double z, Type type)
        {
            this.x = x;
            this.y = y;
            this.z = z;
            this.type = type;
        }

        public double getX()
        {
            return x;
        }

        public double getY()
        {
            return y;
        }

        public double getZ()
        {
            return z;
        }

        public Type getType()
        {
            return type;
        }

        public boolean isType(Type type)
        {
            return this.type == type;
        }
    }

    public enum ClampMode
    {
        ORTHOGONAL, DIRECT, NONE
    }
}
