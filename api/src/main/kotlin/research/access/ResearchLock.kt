package com.algorithmlx.ecr.api.research.access

import net.minecraft.resources.Identifier

enum class ResearchTargetType {
    ITEM,
    BLOCK,
    ENTITY
}

enum class ResearchAction {
    USE,
    ATTACK,
    BREAK,
    PLACE,
    INTERACT
}

data class ResearchLock(val targetType: ResearchTargetType, val target: Identifier, val actions: Set<ResearchAction> = setOf(ResearchAction.USE, ResearchAction.INTERACT))
