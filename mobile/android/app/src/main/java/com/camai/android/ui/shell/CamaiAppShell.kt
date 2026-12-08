package com.camai.android.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.camai.core.designsystem.component.CamaiSnackbarHost
import com.camai.core.designsystem.component.CamaiTopAppBar
import com.camai.core.designsystem.component.CamaiTopBarVariant
import com.camai.core.designsystem.theme.CamaiTheme

@Composable
fun CamaiAppShell(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { topBar?.invoke() },
        bottomBar = { bottomBar?.invoke() },
        snackbarHost = { CamaiSnackbarHost(snackbarHostState) },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                content(innerPadding)
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CamaiAppShellPreview() {
    CamaiTheme {
        CamaiAppShell(
            topBar = {
                CamaiTopAppBar(
                    title = "CAMAI",
                    variant = CamaiTopBarVariant.Root,
                )
            },
        ) {
            Text(text = "Content")
        }
    }
}
