package com.mscg;

import com.mscg.utils.InputUtils;

import java.io.BufferedReader;
import java.io.IOException;

@SuppressWarnings({ "RedundantStringFormatCall", "java:S106" })
public class AdventDay7
{

	public static void main(final String[] args) throws Exception
	{
		part1();
		part2();
	}

	private static void part1() throws IOException
	{
		try (BufferedReader in = readInput()) {
			final var map = LocationsMap.parseInput(in);
			System.out.println("Part 1 - Answer %s".formatted(map.findPosition("SHOVEL")));
		}
	}

	private static void part2() throws IOException
	{
		try (BufferedReader in = readInput()) {
			final var map = LocationsMap.parseInput(in);
			System.out.println("Part 2 - Answer %s".formatted(map.findPosition("X")));
		}
	}

	private static BufferedReader readInput()
	{
		return InputUtils.readInput(AdventDay7.class.getResourceAsStream("/input.txt"));
	}

}
