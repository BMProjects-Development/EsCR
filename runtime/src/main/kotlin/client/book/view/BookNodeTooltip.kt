package com.algorithmlx.ecr.client.book.view

import com.algorithmlx.ecr.api.ModId
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookText
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.api.research.task.ResearchTaskDefinition
import com.algorithmlx.ecr.api.research.task.impl.CraftingResearchTask
import com.algorithmlx.ecr.api.research.task.impl.ExperienceResearchTask
import com.algorithmlx.ecr.client.book.access.BookAccess
import kotlin.math.*
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence

class BookNodeTooltip(private val access: BookAccess) {
    fun render(graphics: GuiGraphicsExtractor, entry: BookEntry, mouseX: Int, mouseY: Int) {
        val font = Minecraft.getInstance().font
        val description = entry.description?.takeUnless { it.value.isBlank() }?.component()?.copy()?.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        if (description == null) {
            graphics.setComponentTooltipForNextFrame(font, nodeTooltip(entry), mouseX, mouseY)
            return
        }

        val components = mutableListOf<ClientTooltipComponent>()
        components += ClientTooltipComponent.create(entry.title.component(entry.titleShadow).visualOrderText)
        font.split(description, (NODE_TOOLTIP_DESCRIPTION_WIDTH / NODE_TOOLTIP_DESCRIPTION_SCALE).toInt()).forEach { line -> components += SmallTextTooltipComponent(line) }
        nodeTooltip(entry, includeTitle = false).forEach { line -> components += ClientTooltipComponent.create(line.visualOrderText) }

        graphics.tooltip(font, components, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, false)
    }

    private fun nodeTooltip(entry: BookEntry, includeTitle: Boolean = true): List<Component> = buildList {
        if (includeTitle) add(entry.title.component(entry.titleShadow))
        val missing = missingRequirements(entry)
        if (missing.visible.isNotEmpty() || missing.hidden > 0) {
            add(Component.translatable("screen.$ModId.research_book.task.requires"))
            missing.visible.forEach { add(Component.literal(" - ").append(it)) }
            if (missing.hidden > 0) add(Component.translatable("screen.$ModId.research_book.task.more", missing.hidden))
        }
        access.activeTaskProgress(entry).filter { !it.first.hidden }.forEach { (definition, progress) ->
            add(Component.empty().append(taskTitle(definition)).append(Component.literal(": ${progress.current}/${progress.required}")))
        }
    }

    private class SmallTextTooltipComponent(private val line: FormattedCharSequence): ClientTooltipComponent {
        override fun getHeight(font: Font): Int = (font.lineHeight * NODE_TOOLTIP_DESCRIPTION_SCALE).roundToInt().coerceAtLeast(1)

        override fun getWidth(font: Font): Int = (font.width(line) * NODE_TOOLTIP_DESCRIPTION_SCALE).roundToInt().coerceAtLeast(1)

        override fun extractText(graphics: GuiGraphicsExtractor, font: Font, x: Int, y: Int) {
            graphics.pose().pushMatrix()
            graphics.pose().translate(x.toFloat(), y.toFloat())
            graphics.pose().scale(NODE_TOOLTIP_DESCRIPTION_SCALE, NODE_TOOLTIP_DESCRIPTION_SCALE)
            graphics.text(font, line, 0, 0, 0xFFA0A0A0.toInt())
            graphics.pose().popMatrix()
        }
    }

    private fun missingRequirements(entry: BookEntry): MissingRequirements {
        val visible = mutableListOf<Component>()
        var hidden = 0
        val snapshot = ResearchCatalog.snapshot()

        entry.dependencies.forEach { dependencyId ->
            if (ClientResearchState.has(dependencyId)) return@forEach
            val dependency = snapshot.entries[dependencyId]
            if (dependency != null && !access.isVisible(dependency)) hidden++
            else visible += researchRequirementComponent(dependencyId, null)
        }

        entry.requirements.forEach { requirement ->
            if (ClientResearchState.requirementMet(entry.id, requirement)) return@forEach
            val target = snapshot.entries[requirement.researchId(entry.id)]
            if (target != null && !access.isVisible(target)) hidden++
            else visible += researchRequirementComponent(requirement.researchId(entry.id), requirement.task)
        }

        return MissingRequirements(visible, hidden)
    }

    private fun researchRequirementComponent(research: Identifier, taskId: String?): Component {
        val entry = ResearchCatalog.snapshot().entries[research]
        val title = entry?.title?.component(entry.titleShadow) ?: Component.literal(research.toString())
        return if (taskId == null)
            Component.translatable("screen.$ModId.research_book.research", title)
        else {
            val taskTitle = entry?.taskDefinitions?.firstOrNull { it.id == taskId }?.let(::taskTitle)
                ?: if (taskId.startsWith("task_")) Component.translatable("screen.$ModId.research_book.task")
                else Component.literal(taskId)
            Component.translatable("screen.$ModId.research_book.task").append(String.format(": %s / %s", title, taskTitle))
        }
    }

    private fun taskTitle(definition: ResearchTaskDefinition): Component =
        definition.title?.component() ?: when (val task = definition.task) {
            is CraftingResearchTask -> {
                Component.literal(task.recipe.toString())
            }

            is ExperienceResearchTask -> {
                if (task.levels) Component.translatable("screen.$ModId.research_book.experience.levels")
                else Component.translatable("screen.$ModId.research_book.experience")
            }

            else -> {
                Component.translatable("screen.$ModId.research_book.task")
            }
        }

    private data class MissingRequirements(val visible: List<Component>, val hidden: Int)

    companion object {
        private const val NODE_TOOLTIP_DESCRIPTION_WIDTH = 160
        private const val NODE_TOOLTIP_DESCRIPTION_SCALE = 0.75f
    }
}

fun BookText.component(shadow: Boolean = false): Component {
    val component = if (translated) Component.translatable(value) else Component.literal(value)
    return if (shadow) component else component.withoutShadow()
}
