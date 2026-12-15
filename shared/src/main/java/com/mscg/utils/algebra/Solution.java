package com.mscg.utils.algebra;

import java.util.Arrays;

/**
 * The outcome of solving a system of linear equations.
 */
public sealed interface Solution
{

	/**
	 * The system has exactly one solution.
	 *
	 * <p>The array is copied on the way in and out, so instances are immutable, and
	 * equality is based on the array's contents rather than its identity.
	 *
	 * @param values the value of each unknown, in column order
	 */
	record Single(double[] values) implements Solution
	{

		public Single
		{
			values = values.clone();
		}

		@Override
		public double[] values()
		{
			return values.clone();
		}

		@Override
		public boolean equals(final Object other)
		{
			return other instanceof final Single single && Arrays.equals(values, single.values);
		}

		@Override
		public int hashCode()
		{
			return Arrays.hashCode(values);
		}

		@Override
		public String toString()
		{
			return "Single[values=" + Arrays.toString(values) + "]";
		}
	}

	/**
	 * The equations contradict each other, so no solution exists.
	 */
	enum None implements Solution
	{
		INSTANCE;

		@Override
		public String toString()
		{
			return "None";
		}
	}

	/**
	 * The equations are consistent but do not determine every unknown.
	 */
	enum InfinitelyMany implements Solution
	{
		INSTANCE;

		@Override
		public String toString()
		{
			return "InfinitelyMany";
		}
	}
}