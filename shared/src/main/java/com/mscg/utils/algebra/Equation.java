package com.mscg.utils.algebra;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public record Equation<T>(Map<T, Double> coefficients, List<Double> constants)
{

	public Stream<T> variables()
	{
		return coefficients.keySet().stream();
	}

}
