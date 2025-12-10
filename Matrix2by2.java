/**
 * Matrix2by2 class represents a 2x2 transformation matrix.
 * Used for image rotation transformations.
 * 
 * Matrix format: [a  b]
 *                [c  d]
 * 
 * @author PLTW Image App
 */
public class Matrix2by2 {
    // Matrix elements
    private final double a;
    private final double b;
    private final double c;
    private final double d;
    
    /**
     * Constructor for a 2x2 matrix
     * @param a top-left element
     * @param b top-right element
     * @param c bottom-left element
     * @param d bottom-right element
     */
    public Matrix2by2(double a, double b, double c, double d) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }
    
    /**
     * Getter for element a (top-left)
     * @return element a
     */
    public double getA() {
        return a;
    }
    
    /**
     * Getter for element b (top-right)
     * @return element b
     */
    public double getB() {
        return b;
    }
    
    /**
     * Getter for element c (bottom-left)
     * @return element c
     */
    public double getC() {
        return c;
    }
    
    /**
     * Getter for element d (bottom-right)
     * @return element d
     */
    public double getD() {
        return d;
    }
    
    /**
     * Creates a rotation matrix for 180 degrees rotation
     * Rotation matrix: [-1  0]
     *                  [ 0 -1]
     * @return Matrix2by2 for 180 degree rotation
     */
    public static Matrix2by2 rotation180() {
        return new Matrix2by2(-1, 0, 0, -1);
    }
    
    /**
     * Creates a rotation matrix for 90 degrees counterclockwise rotation
     * Rotation matrix: [ 0  1]
     *                  [-1  0]
     * @return Matrix2by2 for 90 degree counterclockwise rotation
     */
    public static Matrix2by2 rotation90Counterclockwise() {
        return new Matrix2by2(0, 1, -1, 0);
    }
    
    /**
     * Creates a rotation matrix for 90 degrees clockwise rotation
     * Rotation matrix: [ 0 -1]
     *                  [ 1  0]
     * @return Matrix2by2 for 90 degree clockwise rotation
     */
    public static Matrix2by2 rotation90Clockwise() {
        return new Matrix2by2(0, -1, 1, 0);
    }
    
    /**
     * Creates a rotation matrix for 90 degrees counterclockwise rotation (shorthand)
     * Same as rotation90Counterclockwise()
     * @return Matrix2by2 for 90 degree counterclockwise rotation
     */
    public static Matrix2by2 rotation90CCW() {
        return rotation90Counterclockwise();
    }
    
    /**
     * Creates a rotation matrix for 90 degrees clockwise rotation (shorthand)
     * Same as rotation90Clockwise()
     * @return Matrix2by2 for 90 degree clockwise rotation
     */
    public static Matrix2by2 rotation90CW() {
        return rotation90Clockwise();
    }
    
    /**
     * Unit test for Matrix2by2 class
     * Tests matrix creation, getters, and rotation matrices
     */
    public static void unitTest() {
        System.out.println("=== Matrix2by2 Unit Tests ===");
        
        // Test 1: Basic matrix creation and getters
        Matrix2by2 m1 = new Matrix2by2(1, 2, 3, 4);
        boolean test1 = (m1.getA() == 1.0 && m1.getB() == 2.0 && 
                        m1.getC() == 3.0 && m1.getD() == 4.0);
        System.out.println("Matrix creation test: " + (test1 ? "PASSED" : "FAILED"));
        
        // Test 2: 180 degree rotation matrix
        Matrix2by2 rot180 = Matrix2by2.rotation180();
        boolean test2 = (rot180.getA() == -1.0 && rot180.getB() == 0.0 &&
                        rot180.getC() == 0.0 && rot180.getD() == -1.0);
        System.out.println("180° rotation matrix test: " + (test2 ? "PASSED" : "FAILED"));
        
        // Test 3: 90 degree counterclockwise rotation matrix
        Matrix2by2 rot90CCW = Matrix2by2.rotation90Counterclockwise();
        boolean test3 = (rot90CCW.getA() == 0.0 && rot90CCW.getB() == 1.0 &&
                        rot90CCW.getC() == -1.0 && rot90CCW.getD() == 0.0);
        System.out.println("90° counterclockwise rotation matrix test: " + (test3 ? "PASSED" : "FAILED"));
        
        // Test 4: 90 degree clockwise rotation matrix
        Matrix2by2 rot90CW = Matrix2by2.rotation90Clockwise();
        boolean test4 = (rot90CW.getA() == 0.0 && rot90CW.getB() == -1.0 &&
                        rot90CW.getC() == 1.0 && rot90CW.getD() == 0.0);
        System.out.println("90° clockwise rotation matrix test: " + (test4 ? "PASSED" : "FAILED"));
        
        // Test 5: Verify rotation matrices work with vector multiplication
        Vector1by2 v1 = new Vector1by2(1, 0);
        Vector1by2 result180 = Vector1by2.multiply(v1, rot180);
        boolean test5 = (Math.abs(result180.getR() - (-1.0)) < 0.001 && 
                        Math.abs(result180.getC() - 0.0) < 0.001);
        System.out.println("180° rotation with vector test: " + (test5 ? "PASSED" : "FAILED"));
        
        Vector1by2 result90CCW = Vector1by2.multiply(v1, rot90CCW);
        boolean test6 = (Math.abs(result90CCW.getR() - 0.0) < 0.001 && 
                        Math.abs(result90CCW.getC() - (-1.0)) < 0.001);
        System.out.println("90° CCW rotation with vector test: " + (test6 ? "PASSED" : "FAILED"));
        
        Vector1by2 result90CW = Vector1by2.multiply(v1, rot90CW);
        boolean test7 = (Math.abs(result90CW.getR() - 0.0) < 0.001 && 
                        Math.abs(result90CW.getC() - 1.0) < 0.001);
        System.out.println("90° CW rotation with vector test: " + (test7 ? "PASSED" : "FAILED"));
        
        System.out.println();
    }
    
    /**
     * String representation of the matrix
     * @return string representation
     */
    @Override
    public String toString() {
        return "[" + a + "  " + b + "]\n[" + c + "  " + d + "]";
    }
}

