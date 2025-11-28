package com.mohan.weather.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohan.weather.AnimatedComponent
import com.mohan.weather.Direction
import com.mohan.weather.color.AppColors
import com.mohan.weather.color.AppGradients
import org.jetbrains.compose.resources.painterResource
import weathermap.composeapp.generated.resources.Res
import weathermap.composeapp.generated.resources.night_moon

@Composable
fun OnboardingScreen(onStartClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.onboardingBackground)
    ) {
        BackgroundImage()
        TopWelcomeSection(Modifier.align(Alignment.TopCenter))
        BottomInfoSection(Modifier.align(Alignment.BottomCenter),onStartClick)
    }
}

@Composable
fun BackgroundImage() {
    Image(
        painter = painterResource(Res.drawable.night_moon),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .alpha(0.4f)
    )
}

@Composable
fun TopWelcomeSection(modifier: Modifier) {
    AnimatedComponent(Direction.TOP_TO_BOTTOM) { offset ->
        Column(
            modifier = modifier
                .then(Direction.TOP_TO_BOTTOM.modifier(offset))
                .fillMaxSize()
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(50.dp))
            Text(
                "Welcome to",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "WEATHER \nFORECAST",
                color = Color.White,
                fontSize = 44.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun BottomInfoSection(modifier: Modifier,onStartClick: () -> Unit) {
    AnimatedComponent(Direction.BOTTOM_TO_TOP) { offset ->
        Column(
            modifier = Modifier
                .then(Direction.BOTTOM_TO_TOP.modifier(offset))
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "We’re here to keep you updated on the weather, so you can plan your day.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 12.dp),
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(32.dp))

            PrimaryButton(
                text = "GET STARTED",
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartClick
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.primaryRed,
            contentColor = Color.White
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}


