package com.camai.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.CamaiTheme

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    CamaiTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(CamaiSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun Buttons() {
    CamaiButton(text = "Start lesson", onClick = {})
    CamaiButton(text = "Continue", onClick = {}, style = CamaiButtonStyle.Secondary)
    CamaiButton(text = "Add note", onClick = {}, style = CamaiButtonStyle.Text)
    CamaiButton(text = "Delete", onClick = {}, style = CamaiButtonStyle.Destructive)
    CamaiButton(text = "Loading", onClick = {}, loading = true)
    CamaiButton(text = "Disabled", onClick = {}, enabled = false)
    Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm)) {
        CamaiButton(text = "Compact", onClick = {}, size = CamaiButtonSize.Compact)
        CamaiButton(text = "Small", onClick = {}, size = CamaiButtonSize.Small)
        CamaiIconButton(
            icon = Icons.Filled.Search,
            contentDescription = "Search",
            onClick = {},
        )
    }
}

@Preview(name = "Buttons light", showBackground = true)
@Preview(
    name = "Buttons dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ButtonsPreview() = PreviewSurface { Buttons() }

@Preview(name = "Buttons 200% font", showBackground = true, fontScale = 2f)
@Composable
private fun ButtonsFontScalePreview() = PreviewSurface { Buttons() }

@Preview(name = "Inputs light", showBackground = true)
@Preview(
    name = "Inputs dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun InputsPreview() = PreviewSurface {
    CamaiTextField(
        value = "",
        onValueChange = {},
        label = "Email",
        placeholder = "you@example.com",
    )
    CamaiTextField(
        value = "not-an-email",
        onValueChange = {},
        label = "Email",
        errorText = "Enter a valid email address",
    )
    CamaiPasswordField(value = "secret", onValueChange = {}, label = "Password")
    CamaiSearchField(value = "", onValueChange = {}, placeholder = "Search lessons")
}

@Preview(name = "Cards light", showBackground = true)
@Preview(
    name = "Cards dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun CardsPreview() = PreviewSurface {
    CamaiCard(onClick = {}) {
        Column(verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
            Text("Composition basics", style = MaterialTheme.typography.titleMedium)
            Text(
                "Frame with intention and lead the eye.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    CamaiCard(onClick = {}, style = CamaiCardStyle.Feature) {
        Text("Featured lab", style = MaterialTheme.typography.titleLarge)
    }
    CamaiSelectableCard(selected = true, onClick = {}) {
        Text("Selected lesson", style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(name = "Selection light", showBackground = true)
@Preview(
    name = "Selection dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SelectionPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm)) {
        CamaiChip(label = "Portrait", selected = true, onClick = {})
        CamaiChip(label = "Landscape", selected = false, onClick = {})
        CamaiChip(label = "Off", selected = false, onClick = {}, enabled = false)
    }
    CamaiSegmentedControl(
        options = listOf("Learn", "Practice"),
        selectedIndex = 0,
        onSelect = {},
    )
    CamaiTabRow(tabs = listOf("Overview", "Lessons", "Notes"), selectedIndex = 1, onSelect = {})
}

@Preview(name = "Feedback light", showBackground = true)
@Preview(
    name = "Feedback dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun FeedbackPreview() = PreviewSurface {
    CamaiBanner(message = "Your draft was saved.", severity = CamaiBannerSeverity.Success)
    CamaiBanner(
        message = "Upload failed. Check your connection.",
        severity = CamaiBannerSeverity.Error,
        title = "Photo Lab",
        actionLabel = "Retry",
        onAction = {},
    )
    CamaiLinearProgress(progress = 0.62f)
    CamaiLinearProgress(progress = null)
    Row(
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CamaiScoreRing(progress = 0.78f)
        CamaiCircularProgress(progress = null)
        Box(modifier = Modifier.width(160.dp)) { CamaiSkeleton(modifier = Modifier.height(16.dp)) }
    }
}

@Preview(name = "States light", showBackground = true)
@Preview(
    name = "States dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun StatesPreview() = PreviewSurface {
    CamaiEmptyState(
        icon = Icons.Filled.Person,
        title = "No photos yet",
        message = "Shots you capture appear here.",
        actionLabel = "Open camera",
        onAction = {},
    )
    CamaiErrorState(
        title = "Could not load",
        message = "Check your connection and try again.",
        retryLabel = "Retry",
        onRetry = {},
    )
    CamaiLoadingState(message = "Preparing your lesson…")
}

@Preview(name = "Images light", showBackground = true)
@Preview(
    name = "Images dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ImagesPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm)) {
        CamaiPhotoTile(
            modifier = Modifier.width(120.dp),
            selected = true,
            onClick = {},
            selectionContentDescription = "Selected photo",
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
        }
        CamaiGalleryTile(
            modifier = Modifier.width(120.dp),
            caption = "Golden hour",
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                )
            },
        )
    }
    CamaiImagePlaceholder(
        icon = Icons.Filled.Check,
        modifier = Modifier.width(120.dp),
        label = "No preview",
    )
    CamaiExifChipRow(
        items = listOf(
            CamaiExifChip(label = "ISO", value = "100"),
            CamaiExifChip(label = "f/", value = "1.8"),
            CamaiExifChip(label = "1/", value = "250"),
        ),
    )
}
