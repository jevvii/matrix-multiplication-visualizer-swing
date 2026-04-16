import java.util.Arrays;

/**
 * Shared state for matrices A and B, analogous to the React MatrixContext.
 */
public class MatrixContext {
    private int[][] matrixA;
    private int[][] matrixB;

    public MatrixContext() {
        reset();
    }

    public void reset() {
        matrixA = new int[][]{{1, 2}, {3, 4}};
        matrixB = new int[][]{{1, 2}, {3, 4}};
    }

    public int[][] getMatrixA() { return matrixA; }
    public int[][] getMatrixB() { return matrixB; }

    public void setMatrixA(int[][] m) { matrixA = deepCopy(m); }
    public void setMatrixB(int[][] m) { matrixB = deepCopy(m); }

    static int[][] deepCopy(int[][] m) {
        int[][] c = new int[m.length][];
        for (int i = 0; i < m.length; i++) c[i] = Arrays.copyOf(m[i], m[i].length);
        return c;
    }

    static int[][] createMatrix(int rows, int cols, int defaultVal) {
        int[][] m = new int[rows][cols];
        for (int[] r : m) Arrays.fill(r, defaultVal);
        return m;
    }
}
