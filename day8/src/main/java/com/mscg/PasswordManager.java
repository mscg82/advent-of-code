package com.mscg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import static java.util.function.Predicate.not;

public record PasswordManager(String seed, long offset, int length)
{

	public static PasswordManager parseInput(final BufferedReader in) throws IOException
	{
		try {
			final List<String> allLines = in.lines() //
					.filter(not(String::isBlank))  //
					.toList();
			final String seed = allLines.get(0).split(": ")[1];
			final long offset = Long.parseLong(allLines.get(1).split(": ")[1]);
			final int length = Integer.parseInt(allLines.get(2).split(": ")[1]);

			return new PasswordManager(seed, offset, length);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public String buildPassword(final long additionalOffset)
	{
		final StringBuilder sb = new StringBuilder(length);
		final long start = additionalOffset + offset;
		for (int i = 0; i < length; i++) {
			sb.append(findChar(start + i));
		}
		return sb.toString();
	}

	private char findChar(final long position)
	{
		final int L = seed.length();
		long k = position;
		while (k > L) {
			final long m = k - L;
			final long N = (long) Math.ceil((Math.sqrt(8 * m + 1) - 1) / 2);
			k = L + N * (N + 3) / 2 - k; // compute the source index for k-th char
		}

		return seed.charAt((int) (k - 1));
	}

}
