package com.mscg.utils.algebra;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import java.util.stream.Collectors;

public class EquationsSystems
{

	public static <T> List<Double> solveForVariable(final List<Equation<T>> equations, final T targetVariable)
	{
		final int constantsCount = verifyConstantsConsistency(equations);

		final List<T> allVariables = findAllVariables(equations, targetVariable);

		final double[][] fullMatrix = buildMatrix(equations, allVariables);
		final LUDecomposition full = LinearSystems.luDecomposition(fullMatrix);
		final LUDecomposition reduced;
		final List<Integer> pivotIndexes = findPivots(full.U());
		if (pivotIndexes.size() != allVariables.size()) {
			// Variables without a pivot will be removed
			final List<T> pivotVariables = pivotIndexes.stream() //
					.map(allVariables::get) //
					.toList();

			// The target column must still be present in the pivot lists
			if (pivotVariables.isEmpty() || !pivotVariables.getLast().equals(targetVariable)) {
				throw new IllegalArgumentException("Target variable does not have a fixed position");
			}

			// This reduced LU decomposition can now be solved
			final double[][] reducedMatrix = buildMatrix(equations, pivotVariables);
			reduced = LinearSystems.luDecomposition(reducedMatrix);
		} else {
			reduced = full;
		}

		final List<Double> results = new ArrayList<>(constantsCount);
		for (int i = 0; i < constantsCount; i++) {
			final int currentConstant = i;
			final double[] b = equations.stream() //
					.mapToDouble(equation -> equation.constants().get(currentConstant)) //
					.toArray();

			final Solution solution = LinearSystems.solve(reduced, b);
			if (!(solution instanceof Solution.Single(final double[] values))) {
				throw new IllegalArgumentException("Unable to compute value for target variable");
			}

			results.add(values[values.length - 1]);
		}
		return List.copyOf(results);
	}

	private EquationsSystems()
	{
		throw new UnsupportedOperationException("EquationsSystems cannot be instantiated");
	}

	private static <T> int verifyConstantsConsistency(final List<Equation<T>> equations)
	{
		if (equations.isEmpty()) {
			throw new IllegalArgumentException("Equations list cannot be empty");
		}

		final int constantsCount = equations.getFirst().constants().size();
		for (int i = 1; i < equations.size(); i++) {
			final List<Double> constants = equations.get(i).constants();
			if (constantsCount != constants.size()) {
				throw new IllegalArgumentException(
						"Equation " + i + " does not have the expected number of constants (actual " + constants.size() + //
								", expected:" + constantsCount + ")");
			}
		}
		return constantsCount;
	}

	private static <T> List<T> findAllVariables(final List<Equation<T>> equations, final T targetVariable)
	{
		final SequencedSet<T> allVariablesSet = equations.stream() //
				.flatMap(Equation::variables) //
				.collect(Collectors.toCollection(LinkedHashSet::new));
		// move the target at the end of the list of variables
		if (!allVariablesSet.remove(targetVariable)) {
			throw new IllegalArgumentException("Invalid target variable " + targetVariable);
		}
		allVariablesSet.addLast(targetVariable);
		return new ArrayList<>(allVariablesSet);
	}

	private static <T> double[][] buildMatrix(final List<Equation<T>> equations, final Collection<T> variables)
	{
		final double[][] A = new double[equations.size()][variables.size()];
		for (int row = 0; row < A.length; row++) {
			int col = 0;
			for (final T variable : variables) {
				A[row][col] = equations.get(row).coefficients().getOrDefault(variable, 0.0);
				col++;
			}
		}
		return A;
	}

	/**
	 * Returns the column of the first non-zero value in each row that has one.
	 */
	private static List<Integer> findPivots(final double[][] U)
	{
		final List<Integer> result = new ArrayList<>();
		for (final double[] row : U) {
			for (int col = 0; col < row.length; col++) {
				if (row[col] != 0) {
					result.add(col);
					break;
				}
			}
		}
		return result;
	}

}
