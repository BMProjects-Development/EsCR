package com.algorithmlx.ecr.api.research.access

import net.minecraft.resources.Identifier

interface ResearchRestricted {
    fun requiredResearch(action: ResearchAction): Collection<Identifier>
}
