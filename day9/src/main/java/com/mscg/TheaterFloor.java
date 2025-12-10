package com.mscg;

import com.mscg.utils.StreamUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record TheaterFloor(List<Position> redTiles)
{

	public static TheaterFloor parseInput(final BufferedReader in) throws IOException
	{
		try {
			final List<Position> redTiles = in.lines() //
					.filter(StreamUtils.nonEmptyString()).map(line -> {
						final var parts = line.split(",");
						return new Position(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
					}) //
					.toList();

			return new TheaterFloor(redTiles);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long findMaxRedArea()
	{
		final int totalRedTiles = redTiles().size();
		long currentMaxArea = Long.MIN_VALUE;
		for (int i = 0; i < totalRedTiles; i++) {
			final var corner1 = redTiles().get(i);
			for (int j = i + 1; j < totalRedTiles; j++) {
				final var corner2 = redTiles.get(j);
				final Rectangle rectangle = new Rectangle(corner1, corner2);
				currentMaxArea = Math.max(currentMaxArea, rectangle.area());
			}
		}

		return currentMaxArea;
	}

	sealed interface Segment
	{
		boolean contains(Position position);
	}

	public record Rectangle(Position corner1, Position corner2)
	{
		public long area()
		{
			return (Math.abs(corner1.x() - corner2().x()) + 1L) * (Math.abs(corner1.y() - corner2().y()) + 1L);
		}

		public Set<Position> corners()
		{
			final int minX = Math.min(corner1.x(), corner2().x());
			final int maxX = Math.max(corner1.x(), corner2().x());
			final int minY = Math.min(corner1.y(), corner2().y());
			final int maxY = Math.max(corner1.y(), corner2().y());

			final var corners = HashSet.<Position>newHashSet(4);
			corners.add(new Position(minX, minY));
			corners.add(new Position(maxX, minY));
			corners.add(new Position(maxX, maxY));
			corners.add(new Position(minX, maxY));
			return Collections.unmodifiableSet(corners);
		}

		Set<Segment> perimeter()
		{
			final int minX = Math.min(corner1.x(), corner2().x());
			final int maxX = Math.max(corner1.x(), corner2().x());
			final int minY = Math.min(corner1.y(), corner2().y());
			final int maxY = Math.max(corner1.y(), corner2().y());

			final var perimeter = HashSet.<Segment>newHashSet(4);
			perimeter.add(new HorizontalSegment(minX, maxX, corner1.y()));
			perimeter.add(new HorizontalSegment(minX, maxX, corner2.y()));
			perimeter.add(new VerticalSegment(corner1.x(), minY, maxY));
			perimeter.add(new VerticalSegment(corner2.x(), minY, maxY));

			return Collections.unmodifiableSet(perimeter);
		}
	}

	public record Position(int x, int y)
	{
		public Position rotateCounterClockwise()
		{
			return new Position(-y, x);
		}

		public Position rotateClockwise()
		{
			return new Position(y, -x);
		}
	}

	record HorizontalSegment(int x1, int x2, int y) implements Segment
	{
		public HorizontalSegment
		{
			if (x1 > x2) {
				throw new IllegalArgumentException("x1 must be smaller than x2");
			}
		}

		@Override
		public boolean contains(final Position position)
		{
			return position.y() == y && x1 <= position.x() && position.x() <= x2;
		}
	}

	record VerticalSegment(int x, int y1, int y2) implements Segment
	{
		public VerticalSegment
		{
			if (y1 > y2) {
				throw new IllegalArgumentException("y1 must be smaller than y2");
			}
		}

		@Override
		public boolean contains(final Position position)
		{
			return position.x() == x && y1 <= position.y() && position.y() <= y2;
		}
	}

	record SegmentWithNormal(Segment segment, Position normal) {}
}
