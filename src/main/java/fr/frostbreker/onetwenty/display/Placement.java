package fr.frostbreker.onetwenty.display;

/** How a display moves, turns and stretches its content: a move, a turn, a scale and a second turn, or one whole matrix. Turns are x, y, z, w. */
public final class Placement {
    public static final Placement NONE = new Placement(new float[]{0, 0, 0}, new float[]{0, 0, 0, 1}, new float[]{1, 1, 1}, new float[]{0, 0, 0, 1}, null);
    final float[] move;
    final float[] left;
    final float[] scale;
    final float[] right;
    /** Sixteen numbers, row after row, or null. */
    final float[] whole;

    Placement(float[] move, float[] left, float[] scale, float[] right, float[] whole) {
        this.move = move;
        this.left = left;
        this.scale = scale;
        this.right = right;
        this.whole = whole;
    }

    static Placement whole(float[] matrix) {
        return new Placement(null, null, null, null, matrix);
    }

    /** The matrix, row after row. */
    public float[] matrix() {
        if (this.whole != null) {
            return this.whole;
        }
        float[] l = turn(this.left);
        float[] r = turn(this.right);
        float[] out = new float[16];
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                for (int i = 0; i < 3; i++) {
                    out[row * 4 + column] += l[row * 3 + i] * this.scale[i] * r[i * 3 + column];
                }
            }
            out[row * 4 + 3] = this.move[row];
        }
        out[15] = 1;
        return out;
    }

    /** The turn alone, for the light on the faces, row after row. */
    public float[] normals() {
        float[] out = new float[16];
        out[15] = 1;
        if (this.whole == null) {
            float[] l = turn(this.left);
            float[] r = turn(this.right);
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    for (int i = 0; i < 3; i++) {
                        out[row * 4 + column] += l[row * 3 + i] * r[i * 3 + column];
                    }
                }
            }
            return out;
        }
        for (int column = 0; column < 3; column++) {
            float length = (float) Math.sqrt(this.whole[column] * this.whole[column] + this.whole[4 + column] * this.whole[4 + column] + this.whole[8 + column] * this.whole[8 + column]);
            for (int row = 0; row < 3; row++) {
                out[row * 4 + column] = length == 0 ? 0 : this.whole[row * 4 + column] / length;
            }
        }
        return out;
    }

    /** The place between this one and another. */
    Placement towards(Placement other, float part) {
        if (part >= 1) {
            return other;
        }
        if (this.whole != null || other.whole != null) {
            return whole(mix(this.matrix(), other.matrix(), part));
        }
        return new Placement(mix(this.move, other.move, part), turnTowards(this.left, other.left, part), mix(this.scale, other.scale, part),
                turnTowards(this.right, other.right, part), null);
    }

    private static float[] mix(float[] a, float[] b, float part) {
        float[] out = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + (b[i] - a[i]) * part;
        }
        return out;
    }

    private static float[] turnTowards(float[] a, float[] b, float part) {
        double dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
        float side = dot < 0 ? -1 : 1;
        dot = Math.abs(dot);
        double from = 1 - part;
        double to = part;
        if (dot < 0.9995) {
            double angle = Math.acos(dot);
            from = Math.sin(from * angle) / Math.sin(angle);
            to = Math.sin(to * angle) / Math.sin(angle);
        }
        float[] out = new float[4];
        for (int i = 0; i < 4; i++) {
            out[i] = (float) (a[i] * from + b[i] * side * to);
        }
        return out;
    }

    /** The turn of an angle in radians around an axis. */
    static float[] around(float x, float y, float z, float angle) {
        double length = Math.sqrt(x * x + y * y + z * z);
        if (length == 0) {
            return new float[]{0, 0, 0, 1};
        }
        float sin = (float) (Math.sin(angle / 2) / length);
        return new float[]{x * sin, y * sin, z * sin, (float) Math.cos(angle / 2)};
    }

    private static float[] turn(float[] q) {
        float length = q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3];
        float s = length == 0 ? 0 : 2 / length;
        float x = q[0];
        float y = q[1];
        float z = q[2];
        float w = q[3];
        return new float[]{
                1 - s * (y * y + z * z), s * (x * y - z * w), s * (x * z + y * w),
                s * (x * y + z * w), 1 - s * (x * x + z * z), s * (y * z - x * w),
                s * (x * z - y * w), s * (y * z + x * w), 1 - s * (x * x + y * y)};
    }
}
