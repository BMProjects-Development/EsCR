package com.algorithmlx.ecr.api.research.task

data class ResearchTaskProgress(val current: Int, val required: Int) {
    val complete: Boolean get() = current >= required
}
