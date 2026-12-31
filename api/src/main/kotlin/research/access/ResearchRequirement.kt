package com.algorithmlx.ecr.api.research.access

import net.minecraft.resources.Identifier

data class ResearchRequirement(val research: Identifier? = null, val task: String? = null) {
    init {
        require(research != null || !task.isNullOrBlank())
    }

    fun researchId(owner: Identifier): Identifier = research ?: owner
}
