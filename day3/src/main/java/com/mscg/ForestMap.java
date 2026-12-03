package com.mscg;

import com.mscg.utils.Position8Bits;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.function.Predicate.not;

public record ForestMap(List<List<Position8Bits>> trees, int rows, int columns)
{

	public static ForestMap parseInput(final BufferedReader in) throws IOException
	{
		try {
			final List<String> allLines = in.lines() //
					.map(String::trim) //
					.filter(not(String::isBlank)) //
					.toList();
			final int rows = allLines.size();
			final int columns = allLines.getFirst().length();
			final List<List<Position8Bits>> trees = new ArrayList<>();
			for (int y = 0; y < rows; y++) {
				final String line = allLines.get(y);
				final List<Position8Bits> row = new ArrayList<>();
				for (int x = 0; x < columns; x++) {
					if (line.charAt(x) == '#') {
						row.add(new Position8Bits(x, y));
					}
				}
				trees.add(List.copyOf(row));
			}

			return new ForestMap(List.copyOf(trees), rows, columns);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long countSquares()
	{
		long squares = 0;
		for (int top = 0, h = trees.size(); top < h; top++) {
			final var topRow = trees.get(top);
			for (int left = 0, l = topRow.size(); left < l; left++) {
				final var topLeft = topRow.get(left);
				for (int right = left + 1; right < l; right++) {
					final var topRight = topRow.get(right);
					final var distance = topRight.x() - topLeft.x();
					if (top + distance < h) {
						final var bottomRow = trees.get(top + distance);
						final Set<Integer> bottomXs = bottomRow.stream() //
								.map(Position8Bits::x) //
								.collect(Collectors.toUnmodifiableSet());
						if (bottomXs.contains(topLeft.x()) && bottomXs.contains(topRight.x())) {
							squares++;
						}
					}
				}
			}
		}
		return squares;
	}

}
