package com.telog1204.kashikari.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.ui.theme.AppColors
import java.math.BigInteger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = AppColors.current.screenBackground,
        // 固定の背景色はテーマの配色に含まれず文字色が決まらないため、明示する
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = { TopAppBar(title = { Text("貸し借り") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BalanceCard(balance)
        }
    }
}

@Composable
private fun BalanceCard(balance: BigInteger) {
    val colors = AppColors.current
    val amountColor = when (balance.signum()) {
        1 -> colors.plusContent
        -1 -> colors.minusContent
        else -> Color.Unspecified
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("残り", style = MaterialTheme.typography.titleSmall)
            Text(
                text = MoneyFormat.signed(balance),
                color = amountColor,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
