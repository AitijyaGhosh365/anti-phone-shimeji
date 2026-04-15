package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.overlay.CatPalette
import com.example.myapplication.ui.components.SpriteAnimation

// ── Cat breed definitions ────────────────────────────────────────────────────

data class CatBreed(
    val name: String,
    val palette: CatPalette,
    val unlockCondition: String,
    val unlocked: Boolean,
)

private val allBreeds = listOf(
    CatBreed("Orange Tabby", CatPalette.ORANGE_TABBY, "Default", unlocked = true),
    CatBreed("Tuxedo", CatPalette.TUXEDO, "Complete onboarding", unlocked = true),
    CatBreed("Calico", CatPalette.CALICO, "3-day streak", unlocked = true),
    CatBreed("Russian Blue", CatPalette.RUSSIAN_BLUE, "Under 2h for 5 days", unlocked = false),
    CatBreed("Siamese", CatPalette.SIAMESE, "Use app for 2 weeks", unlocked = false),
    CatBreed("Black Cat", CatPalette.BLACK_CAT, "No midnight usage for 3 days", unlocked = false),
    CatBreed("Scottish Fold", CatPalette.SCOTTISH_FOLD, "Hit goal 10 days total", unlocked = false),
    CatBreed("Maine Coon", CatPalette.MAINE_COON, "Survive a month", unlocked = false),
    CatBreed("Sphinx", CatPalette.SPHINX, "Phone unused for 8h straight", unlocked = false),
    CatBreed("Bengal", CatPalette.BENGAL, "7-day streak", unlocked = false),
    CatBreed("Persian", CatPalette.PERSIAN, "Under 1h for 3 days", unlocked = false),
    CatBreed("Ragdoll", CatPalette.RAGDOLL, "30-day streak", unlocked = false),
    CatBreed("Golden Cat", CatPalette.GOLDEN, "Supporter exclusive", unlocked = false),
)

// ── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatsScreen(
    isPro: Boolean,
    onUpgradeTap: () -> Unit,
) {
    val unlockedCount = allBreeds.count { it.unlocked }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Your Cats", fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Active cat preview ───────────────────────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animated cat showcase — walks right then left
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpriteAnimation(
                                assetPath = "sprites/walk_right.png",
                                displaySize = 80.dp,
                                fps = 8,
                                palette = CatPalette.TUXEDO
                            )
                            Spacer(Modifier.width(8.dp))
                            SpriteAnimation(
                                assetPath = "sprites/meow_sit_front.png",
                                displaySize = 80.dp,
                                fps = 4,
                                palette = CatPalette.ORANGE_TABBY
                            )
                            Spacer(Modifier.width(8.dp))
                            SpriteAnimation(
                                assetPath = "sprites/walk_left.png",
                                displaySize = 80.dp,
                                fps = 8,
                                palette = CatPalette.RUSSIAN_BLUE
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Orange Tabby",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Active skin",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Collection header ────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Collection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "$unlockedCount/${allBreeds.size} unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Breed grid ───────────────────────────────────────────────
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(((allBreeds.size / 3 + 1) * 160).dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = false
                ) {
                    items(allBreeds) { breed ->
                        BreedCard(
                            breed = breed,
                            isPro = isPro,
                            onClick = { if (!breed.unlocked && !isPro) onUpgradeTap() }
                        )
                    }
                }
            }
        }
    }
}

// ── Breed Card ───────────────────────────────────────────────────────────────

@Composable
private fun BreedCard(
    breed: CatBreed,
    isPro: Boolean,
    onClick: () -> Unit,
) {
    val isLocked = !breed.unlocked && !isPro

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .then(if (isLocked) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (!isLocked) androidx.compose.foundation.BorderStroke(
            2.dp, MaterialTheme.colorScheme.primaryContainer
        ) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLocked) {
                // Locked state — silhouette
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "???",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    breed.unlockCondition,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 12.sp
                )
            } else {
                // Unlocked state — show animated cat in its breed color
                SpriteAnimation(
                    assetPath = "sprites/walk_right.png",
                    displaySize = 48.dp,
                    fps = 6,
                    palette = breed.palette
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    breed.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
