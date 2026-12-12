package com.mscg;

import com.mscg.utils.bfs.BfsVisitor;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import static java.util.function.Predicate.not;

public record Microwave(List<Command> commands)
{
	public static Microwave parseInput(final BufferedReader in) throws IOException
	{
		try {
			final List<Command> commands = in.lines() //
					.flatMap(line -> Arrays.stream(line.split(" "))) //
					.filter(not(String::isBlank)) //
					.map(command -> {
						if (!command.startsWith("[") || !command.endsWith("]")) {
							throw new IllegalArgumentException("Invalid command: " + command);
						}
						final String strippedCommand = command.substring(1, command.length() - 1);
						if (strippedCommand.equals("oct")) {
							return Command.Octal.OCTAL;
						} else if (strippedCommand.equals("bksp")) {
							return Command.Backspace.BACKSPACE;
						} else if (strippedCommand.charAt(0) == '*') {
							return new Command.Multiply(Integer.parseInt(strippedCommand.substring(1)));
						} else if (strippedCommand.charAt(0) == '/') {
							return new Command.Divide(Integer.parseInt(strippedCommand.substring(1)));
						} else if (strippedCommand.contains("->")) {
							final String[] parts = strippedCommand.split("->");
							return new Command.Replace(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
						} else {
							return new Command.Append(Integer.parseInt(strippedCommand));
						}
					}) //
					.toList();
			return new Microwave(commands);
		} catch (final UncheckedIOException e) {
			throw e.getCause();
		}
	}

	public long sumNumbersFromThreeStrokes()
	{
		final var possibleValues = new LongOpenHashSet();
		possibleValues.add(0L);

		final var sequences = new ArrayList<List<Command>>();
		commands.stream() //
				.map(List::of) //
				.forEach(sequences::add);

		commands.stream() //
				.flatMap(command1 -> commands.stream() //
						.map(command2 -> List.of(command1, command2))) //
				.forEach(sequences::add);

		commands.stream() //
				.flatMap(command1 -> commands.stream() //
						.flatMap(command2 -> commands.stream() //
								.map(command3 -> List.of(command1, command2, command3)))) //
				.forEach(sequences::add);
		for (final List<Command> sequence : sequences) {
			long value = 0;
			for (final Command command : sequence) {
				value = Command.execute(command, value);
			}
			possibleValues.add(value);
		}

		return possibleValues.longStream() //
				.sum();
	}

	public long sumAllPossibleValues()
	{
		final var bfsVisitor = BfsVisitor.<Long, Long, Long>builder() //
				.withDefaultVisitedNodesAllocator() //
				.withDefaultVisitedNodeAccumulatorAllocator() //
				.withDefaultQueueAllocator() //
				.withNodeIdExtractor(Function.identity()) //
				.withSimpleAdjacentMapper( //
						node -> commands.stream() //
								.map(command -> Command.execute(command, node)), //
						Function.identity()) //
				.withoutIntermediateResultBuilder() //
				.withAllNextNodeMapper(Function.identity()) //
				.build();

		final BfsVisitor.VisitResult<Long> result = bfsVisitor.visitFrom(0L);
		return result.stream() //
				.mapToLong(Long::longValue) //
				.sum();
	}

	public sealed interface Command
	{

		static long execute(final Command command, final long currentValue)
		{
			final long newValue = switch (command) {
				case Append(final int value) -> currentValue * 10 + value;

				case Multiply(final int factor) -> currentValue * factor;

				case Divide(final int factor) -> currentValue / factor;

				case Replace(final int origin, final int destination) -> {
					if (currentValue == 0) {
						yield origin == 0 ? destination : 0;
					}
					long value = currentValue;
					long result = 0;
					long factor = 1;
					while (value != 0) {
						final int digit = (int) (value % 10);
						value /= 10;
						final int digitToAdd = digit == origin ? destination : digit;
						result = result + digitToAdd * factor;
						factor *= 10;
					}
					yield result;
				}

				case Octal _ -> {
					long value = currentValue;
					long result = 0;
					long factor = 1;
					while (value != 0) {
						final int digit = (int) (value % 8);
						value /= 8;
						result = result + digit * factor;
						factor *= 10;
					}
					yield result;
				}

				case Backspace _ -> currentValue / 10;
			};
			return newValue > 9999 ? currentValue : newValue;
		}

		record Append(int value) implements Command {}

		record Multiply(int factor) implements Command {}

		record Divide(int divisor) implements Command {}

		record Replace(int origin, int destination) implements Command {}

		enum Octal implements Command
		{
			OCTAL
		}

		enum Backspace implements Command
		{
			BACKSPACE
		}

	}

}
