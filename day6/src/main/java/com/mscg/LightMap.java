package com.mscg;

import com.mscg.utils.bfs.BfsVisitor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import static java.util.function.Predicate.not;

public record LightMap(Map<Long, Set<Long>> adjacencyMap)
{

	public static LightMap parseInput(final BufferedReader in) throws IOException
	{
		try {
			final Map<Long, Set<Long>> adjacencyMap = new LinkedHashMap<>();
			in.lines() //
					.filter(not(String::isBlank)) //
					.forEach(line -> {
						final String[] parts = line.split("-");
						final long nodeId = Long.parseLong(parts[0]);
						final Set<Long> adjacents = Arrays.stream(parts[1].split(",")) //
								.map(Long::parseLong) //
								.collect(Collectors.toCollection(LinkedHashSet::new));
						adjacencyMap.computeIfAbsent(nodeId, _ -> new LinkedHashSet<>()) //
								.addAll(adjacents);
						adjacents.forEach(adjacent -> adjacencyMap.computeIfAbsent(adjacent, _ -> new LinkedHashSet<>()) //
								.add(nodeId));
					});

			adjacencyMap.replaceAll((_, adjacents) -> Collections.unmodifiableSet(adjacents));

			return new LightMap(Collections.unmodifiableMap(adjacencyMap));
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long findCenterLight()
	{
		final BfsVisitor<Status, Long, Long> bfsVisitor = buildBfsVisitor();

		final BfsVisitor.VisitResult<Status> result = bfsVisitor.visitFrom(new Status(-1, 0));
		final Status centerNode = result.stream() //
				.max(Comparator.comparingLong(Status::distance)) //
				.orElseThrow(() -> new IllegalStateException("Center node not found"));

		return centerNode.node();
	}

	public String findNodePosition(final long nodeId)
	{
		final Map<Long, Position> nodePositions = extractNodePositions();

		final Mapping orientationMapping = fitOrientation(nodePositions, Map.of( //
				1L, new Position(47, 30), //
				2L, new Position(29, 59), //
				3L, new Position(56, 35)));

		final Position globalPosition = orientationMapping.apply(nodePositions.get(nodeId));

		return globalPosition.x() + "," + globalPosition.y();
	}

	private BfsVisitor<Status, Long, Long> buildBfsVisitor()
	{
		return BfsVisitor.<Status, Long, Long>builder() //
				.withDefaultVisitedNodesAllocator() //
				.withDefaultVisitedNodeAccumulatorAllocator() //
				.withDefaultQueueAllocator() //
				.withNodeIdExtractor(Status::node) //
				.withSimpleAdjacentMapper(status -> {
							if (status.node() < 0) { // fake root node, it's adjacent to all boundary nodes
								return adjacencyMap.entrySet().stream() //
										.filter(entry -> entry.getValue().size() < 4) // extract only boundary nodes
										.map(Map.Entry::getKey);
							}
							return adjacencyMap.getOrDefault(status.node(), Set.of()).stream();
						}, //
						Function.identity()) //
				.withoutIntermediateResultBuilder() //
				.withNextNodeMapper((status, adjacent) -> Optional.of(new Status(adjacent, status.distance() + 1))) //
				.build();
	}

	private Map<Long, Position> extractNodePositions()
	{
		final List<Long> corners = adjacencyMap.entrySet().stream() //
				.filter(entry -> entry.getValue().size() == 2) //
				.map(Map.Entry::getKey) //
				.toList();

		final BfsVisitor<Status, Long, Long> bfsVisitor = buildBfsVisitor();

		final long cornerA = corners.getFirst();

		final Map<Long, Long> dA = bfsVisitor.visitFrom(new Status(cornerA, 0)).stream() //
				.collect(Collectors.toMap(Status::node, Status::distance));

		final long cornerB = corners.stream() //
				.filter(corner -> cornerA != corner) //
				.min(Comparator.comparingLong(corner -> dA.getOrDefault(corner, Long.MAX_VALUE))) //
				.orElseThrow(() -> new IllegalStateException("Corner B not found"));

		final Map<Long, Long> dB = bfsVisitor.visitFrom(new Status(cornerB, 0)).stream() //
				.collect(Collectors.toMap(Status::node, Status::distance));

		final long w = dA.get(cornerB);

		return adjacencyMap.keySet().stream() //
				.collect(Collectors.toMap(Function.identity(), node -> {
					final long x = (dA.get(node) - dB.get(node) + w) / 2;
					final long y = (dA.get(node) + dB.get(node) - w) / 2;
					return new Position(x, y);
				}));
	}

	private Mapping fitOrientation(final Map<Long, Position> localCoordinates, final Map<Long, Position> knownCoordinates)
	{
		for (final boolean swap : new boolean[] { false, true }) {
			for (final int sx : new int[] { 1, -1 }) {
				for (final int sy : new int[] { 1, -1 }) {
					final Set<Position> shifts = new HashSet<>();
					for (final var e : knownCoordinates.entrySet()) {
						final Position localPosition = e.getValue();
						final Position p = localCoordinates.get(e.getKey());
						final long x = swap ? p.y() : p.x();
						final long y = swap ? p.x() : p.y();
						shifts.add(new Position(localPosition.x() - sx * x, localPosition.y() - sy * y));
					}
					if (shifts.size() == 1) { // all known nodes agree on one shift
						final Position s = shifts.iterator().next();
						return new Mapping(swap, sx, sy, s.x(), s.y());
					}
				}
			}
		}
		throw new IllegalArgumentException("no orientation matches the known positions");
	}

	private record Status(long node, long distance) {}

	private record Position(long x, long y) {}

	private record Mapping(boolean swap, long sx, long sy, long dx, long dy) implements UnaryOperator<Position>
	{

		@Override
		public Position apply(final Position position)
		{
			final long x = swap ? position.y() : position.x();
			final long y = swap ? position.x() : position.y();
			return new Position(sx * x + dx, sy * y + dy);
		}

	}

}
