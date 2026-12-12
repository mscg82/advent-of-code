package com.mscg.utils.bfs;

import lombok.NonNull;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@SuppressWarnings("java:S119")
public interface BfsVisitorBuilderStep7<NODE, NODE_ID, ADJACENT>
{

	default BfsVisitorBuilderStep8<NODE, NODE_ID, ADJACENT> withAllNextNodeMapper(
			Function<? super ADJACENT, ? extends NODE> nextNodeMapper)
	{
		return withNextNodeMapper((_, adj) -> Optional.of(nextNodeMapper.apply(adj)));
	}

	BfsVisitorBuilderStep8<NODE, NODE_ID, ADJACENT> withNextNodeMapper(
			@NonNull BiFunction<? super NODE, ? super ADJACENT, Optional<? extends NODE>> nextNodeMapper);

}
