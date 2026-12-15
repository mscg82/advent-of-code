package com.mscg;

import com.mscg.utils.algebra.Equation;
import com.mscg.utils.algebra.EquationsSystems;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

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
		final List<Equation<String>> equations = buildEquations(positionTypes);

		final List<Double> solution = EquationsSystems.solveForVariable(equations, targetNode);

		final double targetX = solution.getFirst();
		final double targetY = solution.getLast();

		return ((long) targetX) + "," + ((long) targetY);
	}

	private static List<Equation<String>> buildEquations(final List<PositionType> positionTypes)
	{
		return positionTypes.stream() //
				.map(positionType -> switch (positionType) {
					case final Exact e -> // N = position
							new Equation<>(Map.of( //
									e.node(), 1.0), //
									List.of((double) e.position().x(), (double) e.position().y()));

					case final Relative r -> // N = S + O => N - S = O
							new Equation<>(Map.of( //
									r.node(), 1.0, //
									r.source(), -1.0), //
									List.of((double) r.offset().x(), (double) r.offset().y()));

					case final Between b -> // N = (L + R) / 2 => 2N - L - R = 0
							new Equation<>(Map.of( //
									b.node(), 2.0, //
									b.left(), -1.0, //
									b.right(), -1.0), //
									List.of(0.0, 0.0));
				}) //
				.toList();
	}

	private sealed interface PositionType {}

	private record Position(long x, long y)
	{

		public static Position parse(final String xStr, final String yStr)
		{
			final long x = Long.parseLong(xStr.startsWith("+") ? xStr.substring(1) : xStr);
			final long y = Long.parseLong(yStr.startsWith("+") ? yStr.substring(1) : yStr);
			return new Position(x, y);
		}

	}

	private record Exact(String node, Position position) implements PositionType {}

	private record Relative(String node, String source, Position offset) implements PositionType {}

	private record Between(String node, String left, String right) implements PositionType {}

}
