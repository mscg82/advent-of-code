package com.mscg.utils;

import it.unimi.dsi.fastutil.ints.IntHash;

public enum IntHashDefaultStrategy implements IntHash.Strategy
{
	DEFAULT_STRATEGY;

	@Override
	public int hashCode(final int e)
	{
		return Integer.hashCode(e);
	}

	@Override
	public boolean equals(final int a, final int b)
	{
		return a == b;
	}
}
