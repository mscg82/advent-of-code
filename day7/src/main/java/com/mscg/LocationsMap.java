package com.mscg;

import com.mscg.utils.algebra.LUDecomposition;
import com.mscg.utils.algebra.LinearSystems;
import com.mscg.utils.algebra.Solution;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;

public record LocationsMap(List<PositionType> positionTypes)
{

	private static final Pattern AT_POSITON_PATTERN = Pattern.compile("^(\\w+) is at ([-+]?\\d+),([-+]?\\d+)$");

	private static final Pattern RELATIVE_POSITON_PATTERN = Pattern.compile("^(\\w+) is ([-+]?\\d+),([-+]?\\d+) from (\\w+)$");

	private static final Pattern BETWEEN_PATTERN = Pattern.compile("^(\\w+) is between (\\w+) and (\\w+)$");

	public static LocationsMap parseInput(final BufferedReader in) throws IOException
	{
		try {
			final var positionTypes = in.lines() //
					.filter(not(String::isBlank)) //
					.map(line -> {
						var matcher = AT_POSITON_PATTERN.matcher(line);
						if (matcher.matches()) {
							return new Exact(matcher.group(1), Position.parse(matcher.group(2), matcher.group(3)));
						}

						matcher = RELATIVE_POSITON_PATTERN.matcher(line);
						if (matcher.matches()) {
							return new Relative(matcher.group(1), matcher.group(4),
									Position.parse(matcher.group(2), matcher.group(3)));
						}

						matcher = BETWEEN_PATTERN.matcher(line);
						if (matcher.matches()) {
							return new Between(matcher.group(1), matcher.group(2), matcher.group(3));
						}

						throw new IllegalArgumentException("Invalid line " + line);
					}) //
					.map(PositionType.class::cast) //
					.toList();

			return new LocationsMap(positionTypes);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public String findPosition(final String targetNode)
	{
		final List<Equation> equations = buildEquations(positionTypes);

		final List<String> allVariables = findAllVariables(targetNode, equations);

		final double[][] fullMatrix = buildMatrix(equations, allVariables);
		final LUDecomposition full = LinearSystems.luDecomposition(fullMatrix);
		// Variables without a pivot will be removed
		final List<Integer> pivotIndexes = findPivots(full.U());
		final List<String> pivotVariables = pivotIndexes.stream() //
				.map(allVariables::get) //
				.toList();

		// The target column must still be present in the pivot lists
		if (pivotVariables.isEmpty() || !pivotVariables.getLast().equals(targetNode)) {
			return "Target node does not have a fixed position";
		}

		// This reduced LU decomposition can now be solved
		final double[][] reducedMatrix = buildMatrix(equations, pivotVariables);
		final LUDecomposition reduced = LinearSystems.luDecomposition(reducedMatrix);

		final double[] constantsX = equations.stream() //
				.mapToDouble(equation -> equation.constants().getFirst()) //
				.toArray();
		final double[] constantsY = equations.stream() //
				.mapToDouble(equation -> equation.constants().getLast()) //
				.toArray();

		final Solution solutionX = LinearSystems.solve(reduced, constantsX);
		final Solution solutionY = LinearSystems.solve(reduced, constantsY);

		if (!(solutionX instanceof Solution.Single(final double[] valuesX)) || //
				!(solutionY instanceof Solution.Single(final double[] valuesY))) {
			throw new IllegalStateException("Unable to compute position for target node");
		}

		final double targetX = valuesX[valuesX.length - 1];
		final double targetY = valuesY[valuesY.length - 1];

		return ((long) targetX) + "," + ((long) targetY);
	}

	private static List<Equation> buildEquations(final List<PositionType> positionTypes)
	{
		return positionTypes.stream() //
				.map(positionType -> switch (positionType) {
					case final Exact e -> // N = position
							new Equation(Map.of( //
									e.node(), 1.0), //
									List.of((double) e.position().x(), (double) e.position().y()));

					case final Relative r -> // N = S + O => N - S = O
							new Equation(Map.of( //
									r.node(), 1.0, //
									r.source(), -1.0), //
									List.of((double) r.offset().x(), (double) r.offset().y()));

					case final Between b -> // N = (L + R) / 2 => 2N - L - R = 0
							new Equation(Map.of( //
									b.node(), 2.0, //
									b.left(), -1.0, //
									b.right(), -1.0), //
									List.of(0.0, 0.0));
				}) //
				.toList();
	}

	private static List<String> findAllVariables(final String targetNode, final List<Equation> equations)
	{
		final SequencedSet<String> allVariablesSet = equations.stream() //
				.flatMap(Equation::variables) //
				.collect(Collectors.toCollection(LinkedHashSet::new));
		// move the target at the end of the list of variables
		if (!allVariablesSet.remove(targetNode)) {
			throw new IllegalArgumentException("Invalid target node " + targetNode);
		}
		allVariablesSet.addLast(targetNode);
		return new ArrayList<>(allVariablesSet);
	}

	private static double[][] buildMatrix(final List<Equation> equations, final Collection<String> variables)
	{
		final double[][] A = new double[equations.size()][variables.size()];
		for (int row = 0; row < A.length; row++) {
			int col = 0;
			for (final String variable : variables) {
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

	private sealed interface PositionType
	{

		String node();

	}

	private record Position(long x, long y)
	{

		public static Position parse(final String xStr, final String yStr)
		{
			final long x = Long.parseLong(xStr.startsWith("+") ? xStr.substring(1) : xStr);
			final long y = Long.parseLong(yStr.startsWith("+") ? yStr.substring(1) : yStr);
			return new Position(x, y);
		}

		public Position offset(final Position offset)
		{
			return new Position(x + offset.x, y + offset.y);
		}

		public Position alignedMiddlePoint(final Position other)
		{
			final long doubleMiddleX = x + other.x;
			final long doubleMiddleY = y + other.y;
			if (doubleMiddleX % 2 != 0 || doubleMiddleY % 2 != 0) {
				throw new IllegalStateException("Middle point is not integer aligned");
			}
			return new Position(doubleMiddleX / 2, doubleMiddleY / 2);
		}

	}

	private record Exact(String node, Position position) implements PositionType {}

	private record Relative(String node, String source, Position offset) implements PositionType {}

	private record Between(String node, String left, String right) implements PositionType {}

	private record Equation(Map<String, Double> coefficients, List<Double> constants)
	{

		public Stream<String> variables()
		{
			return coefficients.keySet().stream();
		}

	}

}
