package com.khan.journalapplication.presentation.OnBoardingScreen


import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khan.journalapplication.R
import com.khan.journalapplication.ui.theme.JournalApplicationTheme
import kotlinx.coroutines.launch

data class OnboardingPage(
    @DrawableRes val drawing: Int,
    val title: String,
    val description: String
)

private val onboardingPages = listOf(
    OnboardingPage(
        drawing = R.drawable.onboarding_4,
        title = "Your space,\nyour thoughts.",
        description = "Write, reflect and understand\nyourself better."
    ),
    OnboardingPage(
        drawing = R.drawable.onboarding_2,
        title = "Your Privacy\n comes first.",
        description = "Capture your feelings and discover\nwhat matters to you."
    ),
    OnboardingPage(
        drawing = R.drawable.onboarding_3,
        title = "Build a mindful\nhabit.",
        description = "Turn a few quiet minutes into\nmeaningful personal growth."
    ),
    OnboardingPage(
        drawing = R.drawable.onboarding_4,
        title = "Your journal,\nyour journey.",
        description = "A private space created for\nyour thoughts and memories."
    )
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(
        pageCount = { onboardingPages.size }
    )

    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.app_background))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(
                    start = 34.dp,
                    end = 34.dp,
                    top = 20.dp,
                    bottom = 34.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                OnboardingPageContent(
                    page = onboardingPages[pageIndex]
                )
            }

            PageIndicator(
                pageCount = onboardingPages.size,
                selectedPage = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    if (isLastPage) {
                        onFinished()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(
                                pagerState.currentPage + 1
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF71380F),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLastPage) "Get Started" else "Next",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(page.drawing),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentScale = ContentScale.Fit
            )
        }

        Text(
            text = page.title,
            color = Color(0xFF4B2917),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            lineHeight = 45.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = page.description,
            color = Color(0xFF72543F),
            fontSize = 18.sp,
            lineHeight = 27.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(44.dp))
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    selectedPage: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val indicatorWidth by animateDpAsState(
                targetValue = if (index == selectedPage) 18.dp else 12.dp,
                label = "indicatorWidth"
            )

            Box(
                modifier = Modifier
                    .size(
                        width = indicatorWidth,
                        height = 10.dp
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (index == selectedPage) {
                            Color(0xFF874615)
                        } else {
                            Color(0xFFE9D7BA)
                        }
                    )
            )
        }
    }
}

@Preview(
    name = "Onboarding Screen",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun OnboardingScreenPreview() {
    JournalApplicationTheme {
        OnboardingScreen(onFinished = {})
    }
}
