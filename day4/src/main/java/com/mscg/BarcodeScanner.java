package com.mscg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import static java.util.function.Predicate.not;

public record BarcodeScanner(List<String> codes)
{

	public static BarcodeScanner parseInput(final BufferedReader in) throws IOException
	{
		try {
			return new BarcodeScanner(in.lines() //
					.filter(not(String::isBlank)) //
					.toList());
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long findTotalPrintCost()
	{
		return codes.stream() //
				.mapToLong(BarcodeScanner::computePrintingCost) //
				.sum();
	}

	public long findGlobalPrintingCost()
	{
		String globalCode = String.join("", codes);
		return computePrintingCost(globalCode);
	}

	private static int computePrintingCost(final String barcode)
	{
		final var trimmedBarcode = barcode.replace('?', ' ').stripTrailing();
		if (trimmedBarcode.length() <= 1) {
			// single char or completely unreadable barcode, one character can generate it
			return 1;
		}

		final int length = trimmedBarcode.length();
		for (int l = 1; l < length; l++) {
			final var sequence = new char[l];
			for (int i = 0; i < l; i++) {
				sequence[i] = trimmedBarcode.charAt(i);
			}
			boolean matches = true;
			for (int i = l; i < length; i++) {
				final char c = trimmedBarcode.charAt(i);
				if (c != ' ') {
					final int pos = i % l;
					final char targetChar = sequence[pos];
					if (targetChar == ' ') {
						sequence[pos] = c;
					} else if (c != targetChar) {
						matches = false;
						break;
					}
				}
			}
			if (matches) {
				return l;
			}
		}
		return length;
	}

}
