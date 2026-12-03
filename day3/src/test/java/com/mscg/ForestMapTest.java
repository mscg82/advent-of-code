package com.mscg;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

class ForestMapTest
{

	@Test
	void testCountRotatedTrees_01() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				#...#
				.....
				.....
				.....
				#...#"""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(1, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_02() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				.#...
				....#
				.....
				#....
				...#."""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(1, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_03() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				..#..
				.....
				#...#
				.....
				..#.."""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(1, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_04() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				....#..
				.......
				#......
				.......
				......#
				.......
				..#...."""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(1, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_05() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				#..#..#
				.......
				.......
				#..#..#
				.......
				.......
				#..#..#"""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(6, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_06() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				..#....
				....#..
				.#....#
				...#...
				#....#.
				..#....
				....#.."""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(6, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_07() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				#.###
				.##.#
				##.##
				.#.#.
				.##.#"""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(5, forestMap.countRotatedSquares());
	}

	@Test
	void testCountRotatedTrees_08() throws IOException
	{
		final var input = new BufferedReader(new StringReader("""
				#######
				#######
				#######
				#######
				#######
				#######
				#######"""));
		final var forestMap = ForestMap.parseInput(input);
		Assertions.assertEquals(196, forestMap.countRotatedSquares());
	}

}
