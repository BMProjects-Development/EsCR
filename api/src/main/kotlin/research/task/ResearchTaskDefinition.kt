package com.algorithmlx.ecr.api.research.task

import com.algorithmlx.ecr.api.research.content.BookText
import com.algorithmlx.ecr.api.research.task.impl.OpenResearchTask

data class ResearchTaskDefinition(val id: String, val task: ResearchTask, val title: BookText? = null, val hidden: Boolean = task is OpenResearchTask) {
    init {
        require(id.isNotBlank())
    }
}
