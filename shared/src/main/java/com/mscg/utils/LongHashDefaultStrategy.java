package com.mscg.utils;

import it.unimi.dsi.fastutil.longs.LongHash;

public enum LongHashDefaultStrategy implements LongHash.Strategy
{

	DEFAULT_STRATEGY;

	@Override
	public int hashCode(final long e)
	{
		return Long.hashCode(e);
	}

	@Override
	public boolean equals(final long a, final long b)
	{
		return a == b;
	}
}
