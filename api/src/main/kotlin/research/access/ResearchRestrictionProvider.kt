package com.algorithmlx.ecr.api.research.access

import net.minecraft.resources.Identifier

fun interface ResearchRestrictionProvider<T : Any> {
    fun requirements(target: T, action: ResearchAction): Collection<Identifier>
}
