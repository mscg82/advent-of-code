package com.mscg;

import com.mscg.utils.LongHashDefaultStrategy;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenCustomHashMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public record Inventory(long[] elementIds)
{
	public static Inventory parseInput(final BufferedReader in) throws IOException
	{
		try {
			final long[] elementIds = in.lines() //
					.mapToLong(Long::parseLong) //
					.toArray();

			return new Inventory(elementIds);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long findMostCommonElements()
	{
		return findElements(inverseFrequencyMap -> inverseFrequencyMap.reversed().values());
	}

	public long findLeastCommonElements()
	{
		return findElements(NavigableMap::values);
	}

	private long findElements(
			final Function<NavigableMap<Long, List<Long>>, Collection<List<Long>>> inverseFrequencyMapValuesExtractor)
	{
		final var frequency = new Long2LongOpenCustomHashMap(LongHashDefaultStrategy.DEFAULT_STRATEGY);
		for (final long elementId : elementIds) {
			frequency.merge(elementId, 1, Long::sum);
		}

		final var inverseFrequencyMap = frequency.long2LongEntrySet().stream() //
				.collect(Collectors.groupingBy(Long2LongMap.Entry::getLongValue, //
						TreeMap::new, //
						Collectors.mapping(Long2LongMap.Entry::getLongKey, Collectors.toList())));

		return inverseFrequencyMapValuesExtractor.apply(inverseFrequencyMap).stream() //
				.flatMap(Collection::stream) //
				.limit(3) //
				.mapToLong(Long::longValue) //
				.reduce(1, (prod, next) -> prod * next);
	}

}
