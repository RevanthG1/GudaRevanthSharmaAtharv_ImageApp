public class Vector1by2 {
    // Instance variables for row and column
    private final double r;
    private final double c;

    // Constructor
    public Vector1by2(double r, double c) {
        this.r = r;
        this.c = c;
    }

    // Getters
    public double getR() {
        return r;
    }

    public double getC() {
        return c;
    }

    // Static dot product function
    public static double dot(Vector1by2 v1, Vector1by2 v2) {
        return v1.r * v2.r + v1.c * v2.c;
    }

    // Static matrix multiply function: v * M  (1x2) * (2x2) → (1x2)
    public static Vector1by2 multiply(Vector1by2 v, Matrix2by2 m) {
        double newR = v.r * m.getA() + v.c * m.getC();
        double newC = v.r * m.getB() + v.c * m.getD();
        return new Vector1by2(newR, newC);
    }

    // Unit test for Vector1by2
    public static void unitTest() {
        System.out.println("=== Vector1by2 Unit Tests ===");
        
        // Test 1: Dot product
        Vector1by2 v1 = new Vector1by2(1, 2);
        Vector1by2 v2 = new Vector1by2(3, 4);
        double dp = Vector1by2.dot(v1, v2); // 1*3 + 2*4 = 11
        System.out.println("Dot product test: " + (dp == 11.0 ? "PASSED" : "FAILED") + " (Expected: 11.0, Got: " + dp + ")");

        // Test 2: Multiply with 90° rotation matrix
        Matrix2by2 m = new Matrix2by2(0, -1, 1, 0);
        Vector1by2 v3 = Vector1by2.multiply(new Vector1by2(1, 0), m);
        boolean test2 = (Math.abs(v3.getR() - 0.0) < 0.001 && Math.abs(v3.getC() - 1.0) < 0.001);
        System.out.println("Multiply test: " + (test2 ? "PASSED" : "FAILED") + " (Expected: (0.0, 1.0), Got: (" + v3.getR() + ", " + v3.getC() + "))");
        
        System.out.println();
    }

    @Override
    public String toString() {
        return "(" + r + ", " + c + ")";
    }
}
