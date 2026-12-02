package com.mscg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public record GardnerRobot(char[] program)
{

	public static GardnerRobot parseInput(final BufferedReader in) throws IOException
	{
		try {
			return new GardnerRobot(in.readLine().toCharArray());
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long computeTravelDistance()
	{
		long totalDistance = 0;
		char currentWaypoint = 'r';
		for (final char waypoint : program) {
			final int startIndex = getWaypointIndex(currentWaypoint);
			final int destinationIndex = getWaypointIndex(waypoint);
			final long distance;
			if (startIndex == destinationIndex) {
				distance = 6;
			} else {
				distance = computeDistanceBetweenIndexes(destinationIndex, startIndex);
			}
			totalDistance += distance;
			currentWaypoint = waypoint;
		}
		return totalDistance;
	}

	public long rearrangeProgramAndComputeTravelDistance()
	{
		final Map<Character, Long> frequencyMap = new HashMap<>();
		for (final char waypoint : program) {
			frequencyMap.merge(waypoint, 1L, Long::sum);
		}
		long totalDistance = 0;
		char currentWaypoint = 'r';
		// consume all reds first
		totalDistance += frequencyMap.getOrDefault(currentWaypoint, 0L) * 6;
		frequencyMap.remove(currentWaypoint);
		while (!frequencyMap.isEmpty()) {
			final int currentIndex = getWaypointIndex(currentWaypoint);
			currentWaypoint = frequencyMap.keySet().stream() //
					.max(Comparator.comparingInt(waypoint -> {
						final int waypointIndex = getWaypointIndex(waypoint);
						return computeDistanceBetweenIndexes(waypointIndex, currentIndex);
					})) //
					.orElseThrow();
			final int waypointIndex = getWaypointIndex(currentWaypoint);
			final long distance = computeDistanceBetweenIndexes(waypointIndex, currentIndex);
			// consume all instances of the next waypoint
			totalDistance += distance + (frequencyMap.get(currentWaypoint) - 1) * 6;
			frequencyMap.remove(currentWaypoint);
		}
		return totalDistance;
	}

	private static int computeDistanceBetweenIndexes(final int destinationIndex, final int startIndex)
	{
		return (destinationIndex + 6 - startIndex) % 6;
	}

	private static int getWaypointIndex(final char waypoint)
	{
		return switch (waypoint) {
			case 'r' -> 0;
			case 'o' -> 1;
			case 'y' -> 2;
			case 'g' -> 3;
			case 'b' -> 4;
			case 'v' -> 5;
			default -> throw new IllegalArgumentException("Unsupported waypoint " + waypoint);
		};
	}

}
