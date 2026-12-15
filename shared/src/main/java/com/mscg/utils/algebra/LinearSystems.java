package com.mscg.utils.algebra;

import java.util.Arrays;

public final class LinearSystems
{

	/**
	 * Relative size, per unknown, below which a computed value counts as zero. It is well
	 * above machine precision (about 2e-16) because small pivots amplify rounding error.
	 * Raising it calls more nearly singular systems singular; lowering it risks mistaking
	 * rounding error for a real pivot.
	 */
	private static final double ZERO_TOLERANCE = 2e-13;

	/**
	 * Solves the square linear system {@code A x = b} using Gaussian elimination
	 * with partial pivoting and back substitution. The inputs are not modified.
	 *
	 * <p>To solve several systems that share the same A, call {@link #luDecomposition} once
	 * and then {@link #solve} for each b, which avoids repeating the elimination.
	 *
	 * <p>Values too small to distinguish from rounding error are treated as zero, so a
	 * nearly singular system may be reported as having no or infinitely many solutions.
	 *
	 * <p>Time complexity is O(n^3); memory usage is O(n^2) for the working copy.
	 *
	 * @param A the n x n coefficient matrix, one row per equation
	 * @param b the n constants, one per equation
	 * @return {@link Solution.Single}, {@link Solution.None} or {@link Solution.InfinitelyMany}
	 * @throws NullPointerException     if A, any row of A, or b is null
	 * @throws IllegalArgumentException if the dimensions do not match, the system is
	 *                                  empty, or an input is NaN or infinite
	 */
	public static Solution gaussianElimination(final double[][] A, final double[] b)
	{
		validateMatrix(A);
		validateConstants(b, A.length);

		final int n = b.length;
		if (A[0].length != n) {
			throw new IllegalArgumentException("A must be square, but it is %d x %d".formatted(n, A[0].length));
		}
		final double[][] m = new double[n][n];
		final double[] rhs = new double[n];
		final double[] columnMax = new double[n];
		final double[] rhsScale = new double[n]; // largest constant that contributed to each rhs[row]

		// Copy the system, scaling each equation so its largest coefficient is in [1, 2).
		// Scaling by powers of two avoids rounding error, and makes pivot choice and the
		// zero tests independent of the units each equation is written in.
		for (int row = 0; row < n; row++) {
			double rowMax = 0;
			for (final double value : A[row]) {
				rowMax = Math.max(rowMax, Math.abs(value));
			}
			final int shift = rowMax == 0 ? 0 : -Math.getExponent(rowMax);
			for (int col = 0; col < n; col++) {
				m[row][col] = Math.scalb(A[row][col], shift);
				columnMax[col] = Math.max(columnMax[col], Math.abs(m[row][col]));
			}
			rhs[row] = Math.scalb(b[row], shift);
			rhsScale[row] = Math.abs(rhs[row]);
		}

		// Forward elimination: reduce m to row echelon form. The rank is the number of
		// pivots found so far, and therefore also the row where the next pivot goes.
		final double tolerance = n * ZERO_TOLERANCE;
		int rank = 0;
		for (int col = 0; col < n; col++) {
			int pivotRow = rank;
			for (int row = rank + 1; row < n; row++) {
				if (Math.abs(m[row][col]) > Math.abs(m[pivotRow][col])) {
					pivotRow = row;
				}
			}
			// A pivot this small is indistinguishable from accumulated rounding error,
			// so the column has no pivot: look for this row's pivot in the next column.
			if (Math.abs(m[pivotRow][col]) <= tolerance * columnMax[col]) {
				continue;
			}
			swap(m, rank, pivotRow);
			swap(rhs, rank, pivotRow);
			swap(rhsScale, rank, pivotRow);

			for (int row = rank + 1; row < n; row++) {
				final double factor = m[row][col] / m[rank][col];
				if (factor == 0) {
					continue;
				}
				// Entries below the pivot are never read again, so they are not zeroed.
				for (int k = col + 1; k < n; k++) {
					m[row][k] -= factor * m[rank][k];
				}
				rhs[row] -= factor * rhs[rank];
				rhsScale[row] = Math.max(rhsScale[row], rhsScale[rank]);
			}
			rank++;
			if (rank == n) {
				break;
			}
		}

		// Rows without a pivot now read 0 = rhs[row], a contradiction unless rhs[row] is zero.
		for (int row = rank; row < n; row++) {
			if (Math.abs(rhs[row]) > tolerance * rhsScale[row]) {
				return Solution.None.INSTANCE;
			}
		}
		if (rank < n) {
			return Solution.InfinitelyMany.INSTANCE;
		}

		return new Solution.Single(backSubstitution(m, rhs));
	}

	/**
	 * Computes the LU decomposition of a matrix, using Gaussian elimination with partial
	 * pivoting. Rectangular and singular matrices are supported. The input is not modified.
	 *
	 * <p>Time complexity is O(m n min(m, n)).
	 *
	 * @param A the m x n matrix to decompose
	 * @return the factors L and U, and the row order they apply to
	 * @throws NullPointerException     if A or any row of A is null
	 * @throws IllegalArgumentException if A is empty, has rows of different lengths, or
	 *                                  contains a NaN or infinite value
	 */
	public static LUDecomposition luDecomposition(final double[][] A)
	{
		validateMatrix(A);

		final int m = A.length;
		final int n = A[0].length;
		final int maxRank = Math.min(m, n);
		final double[][] L = new double[m][maxRank];
		final double[][] U = copy(A); // starts as A and is reduced to row echelon form
		final int[] permutation = new int[m];

		// Comparing coefficients relative to the largest one in their row makes pivot choice
		// and the zero test independent of the units each equation is written in. Powers of
		// two are used because multiplying by them does not round.
		final double[] rowScale = new double[m];
		final double[] columnMax = new double[n];
		for (int row = 0; row < m; row++) {
			permutation[row] = row;
			final double rowMax = maxAbs(U[row]);
			rowScale[row] = rowMax == 0 ? 1 : Math.scalb(1.0, -Math.getExponent(rowMax));
			for (int col = 0; col < n; col++) {
				columnMax[col] = Math.max(columnMax[col], Math.abs(U[row][col]) * rowScale[row]);
			}
		}

		// The rank is the number of pivots found so far, and therefore also the row where
		// the next pivot goes.
		final double tolerance = Math.max(m, n) * ZERO_TOLERANCE;
		int rank = 0;
		for (int col = 0; col < n && rank < m; col++) {
			int pivotRow = rank;
			double pivotSize = 0;
			for (int row = rank; row < m; row++) {
				final double size = Math.abs(U[row][col]) * rowScale[row];
				if (size > pivotSize) {
					pivotSize = size;
					pivotRow = row;
				}
			}
			// A pivot this small is indistinguishable from accumulated rounding error,
			// so the column has no pivot: look for this row's pivot in the next column.
			if (pivotSize <= tolerance * columnMax[col]) {
				for (int row = rank; row < m; row++) {
					U[row][col] = 0;
				}
				continue;
			}
			swap(U, rank, pivotRow);
			swap(L, rank, pivotRow);
			swap(permutation, rank, pivotRow);
			swap(rowScale, rank, pivotRow);

			for (int row = rank + 1; row < m; row++) {
				final double factor = U[row][col] / U[rank][col];
				U[row][col] = 0;
				if (factor == 0) {
					continue;
				}
				L[row][rank] = factor;
				for (int k = col + 1; k < n; k++) {
					U[row][k] -= factor * U[rank][k];
				}
			}
			rank++;
		}

		for (int i = 0; i < maxRank; i++) {
			L[i][i] = 1;
		}
		// Any rows of U beyond this are all zero, because there are no more pivots.
		return new LUDecomposition(L, Arrays.copyOf(U, maxRank), permutation);
	}

	/**
	 * Solves {@code A x = b} given the LU decomposition of A, which may be rectangular. The
	 * inputs are not modified.
	 *
	 * <p>With more equations than unknowns, the result is {@link Solution.None} unless some
	 * x satisfies every equation; no least-squares approximation is made.
	 *
	 * <p>Time complexity is O((m + n) min(m, n)).
	 *
	 * @param lu the decomposition of the m x n coefficient matrix A
	 * @param b  the m constants, in the original order of the equations
	 * @return {@link Solution.Single}, {@link Solution.None} or {@link Solution.InfinitelyMany}
	 * @throws NullPointerException     if lu or b is null
	 * @throws IllegalArgumentException if b has the wrong length or contains a NaN or
	 *                                  infinite value
	 */
	public static Solution solve(final LUDecomposition lu, final double[] b)
	{
		final double[][] L = lu.sharedL();
		final double[][] U = lu.sharedU();
		final int[] permutation = lu.permutation();
		final int m = L.length;
		final int n = U[0].length;
		validateConstants(b, m);

		final double[] y = new double[m];
		for (int row = 0; row < m; row++) {
			y[row] = b[permutation[row]];
		}
		final double[] constants = y.clone();

		// Forward substitution: solve L y = b. Rows below the last row of U have no unknown
		// of their own, so there y[row] is what remains of the constant.
		for (int row = 0; row < m; row++) {
			for (int col = 0; col < Math.min(row, U.length); col++) {
				y[row] -= L[row][col] * y[col];
			}
		}

		final int rank = lu.rank();
		if (rank < m && !isConsistent(L, U, rank, constants, y)) {
			return Solution.None.INSTANCE;
		}
		if (rank < n) {
			return Solution.InfinitelyMany.INSTANCE;
		}
		return new Solution.Single(backSubstitution(U, y));
	}

	private LinearSystems()
	{
		throw new UnsupportedOperationException("LinearSystems cannot be instantiated");
	}

	static double[][] copy(final double[][] matrix)
	{
		final double[][] result = new double[matrix.length][];
		for (int row = 0; row < matrix.length; row++) {
			result[row] = matrix[row].clone();
		}
		return result;
	}

	/**
	 * Solves {@code U x = rhs}, where U is square and upper triangular with no zeros on the
	 * diagonal, working from the last unknown to the first. Values below the diagonal, and
	 * any elements of rhs beyond the size of U, are ignored.
	 */
	private static double[] backSubstitution(final double[][] U, final double[] rhs)
	{
		final double[] x = Arrays.copyOf(rhs, U.length);
		for (int row = x.length - 1; row >= 0; row--) {
			for (int col = row + 1; col < x.length; col++) {
				x[row] -= U[row][col] * x[col];
			}
			x[row] /= U[row][row];
		}
		return x;
	}

	/**
	 * Checks the equations left without a pivot. Each reads {@code 0 = y[row]}, a contradiction
	 * unless y[row] is zero, allowing for the rounding error it may have accumulated.
	 */
	private static boolean isConsistent(final double[][] L, final double[][] U, final int rank, final double[] constants,
			final double[] y)
	{
		final int m = y.length;
		final double tolerance = Math.max(m, U[0].length) * ZERO_TOLERANCE;
		final double[] pivotRowSize = new double[rank];
		// Largest constant that contributed to each y[row], relative to its row's coefficients.
		final double[] contribution = new double[m];

		for (int row = 0; row < m; row++) {
			double rowSize = 0;
			if (row < rank) {
				pivotRowSize[row] = maxAbs(U[row]);
				rowSize = pivotRowSize[row];
			}

			// Estimate the size of the original coefficients in this row of A = L U.
			for (int col = 0; col < Math.min(row, rank); col++) {
				if (L[row][col] != 0) {
					rowSize = Math.max(rowSize, Math.abs(L[row][col]) * pivotRowSize[col]);
					contribution[row] = Math.max(contribution[row], contribution[col]);
				}
			}
			if (rowSize == 0) { // the equation had no coefficients at all: 0 = constant
				if (y[row] != 0) {
					return false;
				}
				continue;
			}
			contribution[row] = Math.max(contribution[row], Math.abs(constants[row]) / rowSize);
			if (row >= rank && Math.abs(y[row]) / rowSize > tolerance * contribution[row]) {
				return false;
			}
		}
		return true;
	}

	private static void validateMatrix(final double[][] A)
	{
		if (A.length == 0 || A[0].length == 0) {
			throw new IllegalArgumentException("A must have at least one row and one column");
		}
		final int n = A[0].length;
		for (int row = 0; row < A.length; row++) {
			if (A[row].length != n) {
				throw new IllegalArgumentException(
						"All rows of A must have the same length: row %d has %d elements, expected %d".formatted(row, A[row].length,
								n));
			}
			if (!Arrays.stream(A[row]).allMatch(Double::isFinite)) {
				throw new IllegalArgumentException("Row %d of A contains a NaN or infinite value".formatted(row));
			}
		}
	}

	private static void validateConstants(final double[] b, final int m)
	{
		if (b.length != m) {
			throw new IllegalArgumentException("A has %d rows but b has %d elements".formatted(m, b.length));
		}
		if (!Arrays.stream(b).allMatch(Double::isFinite)) {
			throw new IllegalArgumentException("b contains a NaN or infinite value");
		}
	}

	private static double maxAbs(final double[] values)
	{
		double max = 0;
		for (final double value : values) {
			max = Math.max(max, Math.abs(value));
		}
		return max;
	}

	private static void swap(final double[][] rows, final int i, final int j)
	{
		final double[] row = rows[i];
		rows[i] = rows[j];
		rows[j] = row;
	}

	private static void swap(final double[] values, final int i, final int j)
	{
		final double value = values[i];
		values[i] = values[j];
		values[j] = value;
	}

	private static void swap(final int[] values, final int i, final int j)
	{
		final int value = values[i];
		values[i] = values[j];
		values[j] = value;
	}
}
