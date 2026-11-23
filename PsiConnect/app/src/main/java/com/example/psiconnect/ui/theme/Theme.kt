package com.example.psiconnect.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PsiConnectColors = lightColorScheme(
    primary = AzulVioleta,
    secondary = AzulClaro,
    background = Fundo,
    surface = Branco,
    onPrimary = Branco,
    onSecondary = Branco,
    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal
)

@Composable
fun PsiConnectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PsiConnectColors,
        typography = Typography,
        content = content
    )
}