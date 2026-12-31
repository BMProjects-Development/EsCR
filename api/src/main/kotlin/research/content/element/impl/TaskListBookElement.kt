package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data class TaskListBookElement(val research: Identifier, val level: Int): BookElement {
    override val type: Identifier = ResearchIds.TASK_LIST
}
