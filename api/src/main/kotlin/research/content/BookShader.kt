package com.algorithmlx.ecr.api.research.content

import net.minecraft.resources.Identifier

data class BookShader(val vertex: Identifier, val fragment: Identifier = vertex)
