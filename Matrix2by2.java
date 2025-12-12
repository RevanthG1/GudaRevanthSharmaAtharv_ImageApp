public class Matrix2by2 {
    // Matrix elements:
    // [ a  b ]
    // [ c  d ]
    private final double a, b, c, d;

    // Constructor
    public Matrix2by2(double a, double b, double c, double d) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    // Getters
    public double getA() { return a; }
    public double getB() { return b; }
    public double getC() { return c; }
    public double getD() { return d; }

    // Rotation matrices for row,col coordinates
    // 180° rotation: (r,c) → (-r,-c)
    public static Matrix2by2 rotation180() {
        return new Matrix2by2(-1, 0, 0, -1);
    }

    // 90° counterclockwise: (r,c) → (-c, r)
    public static Matrix2by2 rotation90CCW() {
        return new Matrix2by2(0, -1, 1, 0);
    }

    // 90° clockwise: (r,c) → (c, -r)
    public static Matrix2by2 rotation90CW() {
        return new Matrix2by2(0, 1, -1, 0);
    }

    // Unit test for Matrix2by2
    public static void unitTest() {
        System.out.println("=== Matrix2by2 Unit Tests ===");
        
        Vector1by2 v = new Vector1by2(2, 3);

        // Test 180° rotation
        Vector1by2 v180 = Vector1by2.multiply(v, Matrix2by2.rotation180());
        boolean test1 = (v180.getR() == -2 && v180.getC() == -3);
        System.out.println("180° rotation test: " + (test1 ? "PASSED" : "FAILED") + " (Expected: (-2.0, -3.0), Got: " + v180 + ")");

        // Test 90° CCW rotation
        Vector1by2 v90ccw = Vector1by2.multiply(v, Matrix2by2.rotation90CCW());
        boolean test2 = (v90ccw.getR() == -3 && v90ccw.getC() == 2);
        System.out.println("90° CCW rotation test: " + (test2 ? "PASSED" : "FAILED") + " (Expected: (-3.0, 2.0), Got: " + v90ccw + ")");

        // Test 90° CW rotation
        Vector1by2 v90cw = Vector1by2.multiply(v, Matrix2by2.rotation90CW());
        boolean test3 = (v90cw.getR() == 3 && v90cw.getC() == -2);
        System.out.println("90° CW rotation test: " + (test3 ? "PASSED" : "FAILED") + " (Expected: (3.0, -2.0), Got: " + v90cw + ")");
        
        System.out.println();
    }

    @Override
    public String toString() {
        return "[" + a + " " + b + "; " + c + " " + d + "]";
    }
}
