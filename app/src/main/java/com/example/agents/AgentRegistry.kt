package com.example.agents

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.XrAmber
import com.example.ui.theme.XrAmberContainer
import com.example.ui.theme.XrCoral
import com.example.ui.theme.XrCoralContainer
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrCyanContainer
import com.example.ui.theme.XrEmerald
import com.example.ui.theme.XrEmeraldContainer
import com.example.ui.theme.XrIndigo
import com.example.ui.theme.XrMagenta
import com.example.ui.theme.XrOrange
import com.example.ui.theme.XrRoyalBlue
import com.example.ui.theme.XrTeal
import com.example.ui.theme.XrViolet
import com.example.ui.theme.XrVioletContainer

enum class AgentRole(
    val title: String,
    val code: String,
    val summary: String,
    val silentByDefault: Boolean = true,
    val defaultQuickCommand: String
) {
    ADMIN(
        title = "Admin",
        code = "SYS-01",
        summary = "Coordinates routing, approvals, and exports.",
        silentByDefault = false,
        defaultQuickCommand = "Audit pending queue and summarize status"
    ),
    SEO_SEARCH(
        title = "SEO Search",
        code = "SEO-02",
        summary = "Keyword clustering, SERP notes, and query drafts.",
        silentByDefault = true,
        defaultQuickCommand = "Cluster long-tail queries for XR retail"
    ),
    POS(
        title = "POS",
        code = "POS-03",
        summary = "Register totals, SKU checks, and receipt summaries.",
        silentByDefault = true,
        defaultQuickCommand = "Verify active register subtotal and SKUs"
    ),
    MULTIMEDIA(
        title = "Multimedia",
        code = "MED-04",
        summary = "Media queues, transcode specs, and asset tags.",
        silentByDefault = true,
        defaultQuickCommand = "Prepare H.265 1080p transcode spec batch"
    ),
    VIO(
        title = "Vio",
        code = "VIO-05",
        summary = "Voice/intent hooks and local automation triggers.",
        silentByDefault = true,
        defaultQuickCommand = "Check active voice trigger bindings"
    );

    val accentColor: Color
        get() = when (this) {
            ADMIN -> XrCyan
            SEO_SEARCH -> XrEmerald
            POS -> XrAmber
            MULTIMEDIA -> XrCoral
            VIO -> XrViolet
        }

    val secondaryAccentColor: Color
        get() = when (this) {
            ADMIN -> XrRoyalBlue
            SEO_SEARCH -> XrTeal
            POS -> XrOrange
            MULTIMEDIA -> XrMagenta
            VIO -> XrIndigo
        }

    val gradientColors: List<Color>
        get() = listOf(accentColor, secondaryAccentColor)

    val containerColor: Color
        get() = when (this) {
            ADMIN -> XrCyanContainer
            SEO_SEARCH -> XrEmeraldContainer
            POS -> XrAmberContainer
            MULTIMEDIA -> XrCoralContainer
            VIO -> XrVioletContainer
        }

    val icon: ImageVector
        get() = when (this) {
            ADMIN -> Icons.Rounded.AdminPanelSettings
            SEO_SEARCH -> Icons.Rounded.QueryStats
            POS -> Icons.Rounded.PointOfSale
            MULTIMEDIA -> Icons.Rounded.PermMedia
            VIO -> Icons.Rounded.GraphicEq
        }
}

object AgentRegistry {
    val all: List<AgentRole> = AgentRole.entries

    fun fromName(name: String): AgentRole =
        AgentRole.entries.firstOrNull { it.name == name } ?: AgentRole.ADMIN
}
