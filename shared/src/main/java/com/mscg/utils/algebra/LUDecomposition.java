package com.mscg.utils.algebra;

import java.util.Arrays;

/**
 * The factors of an m x n matrix A, with its rows reordered, such that row {@code i} of
 * {@code L * U} equals row {@code permutation[i]} of A, up to rounding.
 *
 * <p>The reordering comes from pivoting. It is needed because some matrices have no LU
 * decomposition in their original row order, and others only a very inaccurate one.
 *
 * <p>Arrays are copied on the way in and out, so instances are immutable, and equality
 * is based on the arrays' contents.
 *
 * @param L           m x min(m, n), with ones on the diagonal and zeros above it
 * @param U           min(m, n) x n and in row echelon form: each row starts with more zeros
 *                    than the one above, and all-zero rows come last. The number of rows
 *                    that are not all zero is the rank of A.
 * @param permutation the original index in A of each of the m rows
 */
public record LUDecomposition(double[][] L, double[][] U, int[] permutation)
{

	/**
	 * @throws IllegalArgumentException if a component does not have the form described above
	 */
	public LUDecomposition
	{
		L = LinearSystems.copy(L);
		U = LinearSystems.copy(U);
		permutation = permutation.clone();
		checkForm(L, U, permutation);
	}

	@Override
	public double[][] L()
	{
		return LinearSystems.copy(L);
	}

	@Override
	public double[][] U()
	{
		return LinearSystems.copy(U);
	}

	@Override
	public int[] permutation()
	{
		return permutation.clone();
	}

	@Override
	public boolean equals(final Object other)
	{
		return other instanceof final LUDecomposition lu && Arrays.deepEquals(L, lu.L) && Arrays.deepEquals(U,
				lu.U) && Arrays.equals(permutation, lu.permutation);
	}

	@Override
	public int hashCode()
	{
		return Arrays.deepHashCode(new Object[] { L, U, permutation });
	}

	@Override
	public String toString()
	{
		return "LUDecomposition[L=%s, U=%s, permutation=%s]".formatted(Arrays.deepToString(L), Arrays.deepToString(U),
				Arrays.toString(permutation));
	}

	/**
	 * Returns L without copying it, for use within this package. Callers must not modify it.
	 */
	double[][] sharedL()
	{
		return L;
	}

	/**
	 * Returns U without copying it, for use within this package. Callers must not modify it.
	 */
	double[][] sharedU()
	{
		return U;
	}

	/**
	 * The number of linearly independent equations: the rows of U that are not all zero.
	 */
	int rank()
	{
		final int n = U[0].length;
		int rank = U.length;
		while (rank > 0 && leadingZeros(U[rank - 1], 0, n) == n) {
			rank--;
		}
		return rank;
	}

	private static void checkForm(final double[][] L, final double[][] U, final int[] permutation)
	{
		final int m = permutation.length;
		final int n = U.length == 0 ? 0 : U[0].length;
		final int size = Math.min(m, n);
		if (size == 0 || L.length != m || U.length != size) {
			throw new IllegalArgumentException(
					"For an m x n matrix, L must be m x min(m, n), U must be min(m, n) x n" + " and permutation must have m elements");
		}
		checkPermutation(permutation);
		checkL(L, size);
		checkU(U, n);
	}

	private static void checkPermutation(final int[] permutation)
	{
		final boolean[] seen = new boolean[permutation.length];
		for (final int original : permutation) {
			if (original < 0 || original >= seen.length || seen[original]) {
				throw new IllegalArgumentException("permutation must contain each row index exactly once");
			}
			seen[original] = true;
		}
	}

	private static void checkL(final double[][] L, final int columns)
	{
		for (int row = 0; row < L.length; row++) {
			if (L[row].length != columns) {
				throw new IllegalArgumentException("Every row of L must have min(m, n) elements");
			}
			if (row < columns && (L[row][row] != 1 || leadingZeros(L[row], row + 1, columns) != columns)) {
				throw new IllegalArgumentException("L must have ones on the diagonal and zeros above it");
			}
		}
	}

	private static void checkU(final double[][] U, final int columns)
	{
		int previousZeros = -1;
		for (final double[] row : U) {
			if (row.length != columns) {
				throw new IllegalArgumentException("All rows of U must have the same length");
			}
			final int zeros = leadingZeros(row, 0, columns);
			if (zeros <= previousZeros && zeros != columns) {
				throw new IllegalArgumentException("U must be in row echelon form");
			}
			previousZeros = zeros;
		}
	}

	/**
	 * Returns the index of the first non-zero value in [from, to), or {@code to} if none.
	 */
	private static int leadingZeros(final double[] values, final int from, final int to)
	{
		int i = from;
		while (i < to && values[i] == 0) {
			i++;
		}
		return i;
	}
}