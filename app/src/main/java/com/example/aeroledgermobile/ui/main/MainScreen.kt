package com.example.aeroledgermobile.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.aeroledgermobile.data.DefaultDataRepository
import com.example.aeroledgermobile.data.Transaction
import com.example.aeroledgermobile.theme.AeroLedgerMobileTheme

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(DefaultDataRepository()) },
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  when (state) {
    MainScreenUiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Color(0xFF0D9488))
      }
    }
    is MainScreenUiState.Success -> {
      MainScreen(data = (state as MainScreenUiState.Success).data, modifier = modifier)
    }
    is MainScreenUiState.Error -> {
      Text("Error loading data: ${(state as MainScreenUiState.Error).throwable.message}")
    }
  }
}

@Composable
internal fun MainScreen(data: List<Transaction>, modifier: Modifier = Modifier) {
  // Aggregate KPIs
  val totalCo2e = data.sumOf { it.co2e }
  
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0B0F19)) // Premium dark blue-gray
  ) {
    // Header Branding
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0D9488)),
          contentAlignment = Alignment.Center
        ) {
          Text("AL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "AeroLedger Mobile",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
          Text(
            text = "RLS-Isolated Compliance Audit",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp
          )
        }
      }
    }

    // KPI Carbon Overview Card
    Card(
      colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("CO2e Footprint (Ingested)", color = Color(0xFF94A3B8), fontSize = 13.sp)
          Text("Tally/QuickBooks", color = Color(0xFF0D9488), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = String.format("%.2f", totalCo2e),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("metric tons", color = Color(0xFF94A3B8), fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Divider(color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(12.dp))

        // Scopes pills
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          ScopePill("Scope 1", data.filter { it.scope == "Scope 1" }.sumOf { it.co2e }, Color(0xFFEF4444))
          ScopePill("Scope 2", data.filter { it.scope == "Scope 2" }.sumOf { it.co2e }, Color(0xFFF59E0B))
          ScopePill("Scope 3", data.filter { it.scope == "Scope 3" }.sumOf { it.co2e }, Color(0xFF3B82F6))
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Ingested Ledger Records (${data.size})",
      color = Color.White,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      modifier = Modifier.padding(bottom = 8.dp)
    )

    // Scrollable Ingestion List
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f)
    ) {
      items(data) { transaction ->
        TransactionCard(transaction)
      }
    }
  }
}

@Composable
fun ScopePill(label: String, value: Double, color: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .clip(RoundedCornerShape(20.dp))
      .background(Color(0xFF0F172A))
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(RoundedCornerShape(50.dp))
        .background(color)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = "$label: ${String.format("%.1f", value)}t",
      color = Color(0xFFCBD5E1),
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold
    )
  }
}

@Composable
fun TransactionCard(txn: Transaction) {
  var expanded by remember { mutableStateOf(false) }
  
  val scopeColor = when (txn.scope) {
    "Scope 1" -> Color(0xFFEF4444)
    "Scope 2" -> Color(0xFFF59E0B)
    else -> Color(0xFF3B82F6)
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { expanded = !expanded }
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = txn.id,
          fontFamily = FontFamily.Monospace,
          color = Color(0xFF94A3B8),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = txn.date,
          color = Color(0xFF64748B),
          fontSize = 12.sp
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
      
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = txn.vendor,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          modifier = Modifier.weight(1f)
        )
        Text(
          text = "+${String.format("%.2f", txn.co2e)} t",
          color = Color(0xFF10B981),
          fontWeight = FontWeight.ExtraBold,
          fontSize = 16.sp
        )
      }

      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = txn.description,
        color = Color(0xFF94A3B8),
        fontSize = 12.sp,
        maxLines = if (expanded) 4 else 1
      )

      Spacer(modifier = Modifier.height(8.dp))
      
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(scopeColor.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = txn.scope,
            color = scopeColor,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
          )
        }
        
        Text(
          text = "$${String.format("%.2f", txn.amount)} USD",
          color = Color(0xFF64748B),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold
        )
      }

      // Expandable Audit details
      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
          Divider(color = Color(0xFF334155))
          Spacer(modifier = Modifier.height(8.dp))
          
          Text(
            text = "AUDIT TRAIL LOG",
            color = Color(0xFF0D9488),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
          )
          
          Spacer(modifier = Modifier.height(4.dp))
          
          Text(
            text = txn.auditorNotes,
            color = Color(0xFFCBD5E1),
            fontSize = 12.sp,
            lineHeight = 16.sp
          )
          
          if (txn.isFallback) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFF59E0B).copy(alpha = 0.1f))
                .padding(6.dp)
            ) {
              Text(
                text = "⚠️ Spend-based fallback index applied. High calculation uncertainty.",
                color = Color(0xFFF59E0B),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
  AeroLedgerMobileTheme {
    MainScreen(
      listOf(
        Transaction(
          "TXN-84920", 
          "2026-05-10", 
          "Metro Fuels Ltd.", 
          "Diesel fuel purchase - 1,500 liters", 
          1950.0, 
          "Scope 1", 
          "Stationary Combustion", 
          4.02, 
          false, 
          "Direct fuel combustion."
        )
      )
    )
  }
}
