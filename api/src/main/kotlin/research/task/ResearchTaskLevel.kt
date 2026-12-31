package com.algorithmlx.ecr.api.research.task

data class ResearchTaskLevel(val id: String, val tasks: List<ResearchTaskDefinition>) {
    init {
        require(id.isNotBlank())
        require(tasks.isNotEmpty())
    }
}
