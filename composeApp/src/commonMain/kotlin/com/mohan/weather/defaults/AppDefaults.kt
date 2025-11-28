package com.mohan.weather.defaults

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mohan.weather.color.AppColors

object AppDefaults {
    val buttonColors
        @Composable get() = ButtonDefaults.buttonColors(
            containerColor = AppColors.primaryBlueTop,
            contentColor = Color.White
        )

    val textFieldColors
        @Composable get() = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppColors.textFieldBorder,
            unfocusedBorderColor = AppColors.textFieldBorder.copy(alpha = 0.6f),
            focusedLabelColor = AppColors.textFieldBorder,
            unfocusedLabelColor = AppColors.textFieldBorder.copy(alpha = 0.7f),
            cursorColor = AppColors.textFieldBorder,
            focusedContainerColor = AppColors.textFieldBackground,
            unfocusedContainerColor = AppColors.textFieldBackground,
        )

    val cardColors
        @Composable get() = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
}