package com.example.cardvalidator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.cardvalidator.ui.theme.CardValidatorTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import androidx.compose.animation.core.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CardValidatorTheme(darkTheme = true) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    CardValidatorScreen()
                }
            }
        }
    }
}

private fun luhnCheck(number: String): Boolean {
    val digits = number.filter { it.isDigit() }
    if (digits.length !in 13..19) return false
    var sum = 0
    var doubleIt = false
    for (i in digits.length - 1 downTo 0) {
        var d = Character.getNumericValue(digits[i])
        if (doubleIt) {
            d *= 2
            if (d > 9) d -= 9
        }
        sum += d
        doubleIt = !doubleIt
    }
    return sum % 10 == 0
}

private class CreditCardVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.filter { it.isDigit() }.take(19)

        val out = buildString {
            trimmed.forEachIndexed { index, c ->
                append(c)
                // Ajouter un espace après chaque groupe de 4 chiffres, sauf à la fin
                if ((index + 1) % 4 == 0 && index != trimmed.lastIndex) {
                    append(' ')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                // Calculer combien d'espaces ont été insérés AVANT cette position
                val spaces = (0 until offset).count { (it + 1) % 4 == 0 }
                val transformed = offset + spaces
                return transformed.coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                // Compter les espaces dans la partie transformée
                val spaces = (0 until offset).count { (it + 1) % 5 == 0 }
                val original = offset - spaces
                return original.coerceAtLeast(0).coerceAtMost(trimmed.length)
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}



@Composable
fun GradientGlow(modifier: Modifier = Modifier, color1: Color, color2: Color) {
    val infinite = rememberInfiniteTransition(label = "glow")
    val animatedAlpha by infinite.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(
                Brush.radialGradient(
                    colors = listOf(color1.copy(alpha = animatedAlpha), color2.copy(alpha = 0f)),
                    radius = 380f
                )
            )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardValidatorScreen() {
    val focus = LocalFocusManager.current
    var input by rememberSaveable { mutableStateOf("") }
    val digits = remember(input) { input.filter { it.isDigit() }.take(19) }
    val isValid by remember(digits) { mutableStateOf(luhnCheck(digits)) }

    val borderColor by animateColorAsState(
        targetValue = if (digits.isEmpty()) MaterialTheme.colorScheme.outlineVariant
        else if (isValid) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.error,
        animationSpec = tween(250), label = "border"
    )

    val glowColor1 = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val glowColor2 = MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Signature ambient glow
        GradientGlow(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
                .zIndex(0f),
            color1 = glowColor1,
            color2 = glowColor2
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 120.dp)
                .zIndex(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Validateur de carte bancaire",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Saisie avec formatage et validation Luhn en temps réel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(24.dp))

            Surface(
                tonalElevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = "Numéro de carte",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = input,
                        onValueChange = { new ->
                            val filtered = new.filter { it.isDigit() }
                            input = filtered.take(19)
                        },
                        placeholder = { Text("1234 5678 9012 3456") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        visualTransformation = CreditCardVisualTransformation(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = borderColor,
                            unfocusedIndicatorColor = borderColor.copy(alpha = 0.5f),
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        trailingIcon = {
                            when {
                                digits.isEmpty() -> {}
                                isValid -> Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                else -> Icon(Icons.Rounded.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    AnimatedVisibility(visible = digits.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val label = if (isValid) "Valide" else "Invalide"
                            val badgeColors = if (isValid) BadgeDefaults.containerColor else MaterialTheme.colorScheme.error
                            val textColor = if (isValid) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
                            Badge(containerColor = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) {
                                Text(label, color = textColor)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isValid) "Le numéro passe l’algorithme de Luhn" else "Ne passe pas l’algorithme de Luhn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { input = "" },
                            colors = ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Effacer") }

                        Button(
                            onClick = { focus.clearFocus() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) { Text("Vérifier") }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCardValidator() {
    CardValidatorTheme(darkTheme = true) {
        CardValidatorScreen()
    }
}
