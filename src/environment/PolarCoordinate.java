package environment;

import java.util.Objects;
import java.util.Set;

/**
 * Polar coordinate with d:angle.
 * The distance must be +ve and angles must be inside: {0, 45, 90, 135, 180, 225, 270, 315}.
 * Comparable allows sorting based on distance first, then angle.
 */
public class PolarCoordinate implements Comparable<PolarCoordinate> {
    private static final Set<Integer> VALID_ANGLES = Set.of(
        0, 45, 90, 135, 180, 225, 270, 315
    );

    private final int d;
    private final int angle;

    /**
     * Constructs a new PolarCoordinate with the distance and angle.
     *
     * @param d                         the distance, must be non-negative.
     * @param angle                     the angle, inside {0, 45, 90, 135, 180, 225, 270, 315}.
     * @throws IllegalArgumentException if distance negative or angle invalid.
     */
    public PolarCoordinate(int d, int angle) throws IllegalArgumentException {
        if (d < 0) {
            throw new IllegalArgumentException("Distance d must be non-negative");
        }
        if (!VALID_ANGLES.contains(angle)) {
            throw new IllegalArgumentException("Angle must be one of " + VALID_ANGLES);
        }

        this.d = d;
        this.angle = angle;
    }

    /**
     * Get distance of polar coordinate.
     *
     * @return the distance.
     */
    public int getD() {
        return d;
    }

    /**
     * Get angle of polar coordinate.
     *
     * @return the angle.
     */
    public int getAngle() {
        return angle;
    }

    /**
     * ToString function is for printing purposes.
     * Formatted as "d:angle", e.g. "2:45".
     * 
     * @return a string representation of polar coordinate.
     */
    @Override
    public String toString() {
        return d + ":" + angle;
    }

    /**
     * Compares two polar coordinates.
     * Equal if they have the same distance and angle.
     *
     * @param o     the object to compare with (polar coordinate).
     * @return      true if the objects are equal, otherwise is false.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PolarCoordinate)) return false;
        PolarCoordinate that = (PolarCoordinate) o;
        return d == that.d && angle == that.angle;
    }

    /**
     * Hash code value for polar coordinate.
     *
     * @return the hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(d, angle);
    }

    /**
     * Compares two polar coordinates for ordering.
     * Order first by distance, then by angle.
     *
     * @param other     the other polar coordinate.
     * @return -ve, 0 or +ve for this coordinate <, =, or > than other.
     */
    @Override
    public int compareTo(PolarCoordinate other) {
        int cmp = Integer.compare(this.d, other.d);
        if (cmp != 0) {
            return cmp;
        }
        return Integer.compare(this.angle, other.angle);
    }
}
