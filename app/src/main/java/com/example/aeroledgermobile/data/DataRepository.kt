package com.example.aeroledgermobile.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class Transaction(
    val id: String,
    val date: String,
    val vendor: String,
    val description: String,
    val amount: Double,
    val scope: String,
    val category: String,
    val co2e: Double,
    val isFallback: Boolean,
    val auditorNotes: String
)

interface DataRepository {
  val transactions: Flow<List<Transaction>>
}

class DefaultDataRepository : DataRepository {
  override val transactions: Flow<List<Transaction>> = flow {
    emit(listOf(
      Transaction(
        "TXN-84920", 
        "2026-05-10", 
        "Metro Fuels Ltd.", 
        "Diesel fuel purchase for heavy backup generators - 1,500 liters", 
        1950.0, 
        "Scope 1", 
        "Stationary Combustion", 
        4.02, 
        false, 
        "Verified via fuel delivery receipt #F-93021. Direct fuel combustion."
      ),
      Transaction(
        "TXN-84921", 
        "2026-05-12", 
        "Pacific Power & Light", 
        "Facility electricity consumption - Meter #A-301 - 4,800 kWh", 
        720.0, 
        "Scope 2", 
        "Purchased Electricity", 
        1.85, 
        false, 
        "Utility statement matching invoice #UT-49201. Location-based factor applied."
      ),
      Transaction(
        "TXN-84922", 
        "2026-05-14", 
        "Global Airways Corp", 
        "Flight tickets: BOM to MUC round-trip for ESG audit team", 
        1450.0, 
        "Scope 3", 
        "Category 6: Business Travel", 
        1.46, 
        false, 
        "Flight routing BOM-MUC mapped. DEFRA conversion factor applied."
      ),
      Transaction(
        "TXN-84924", 
        "2026-05-18", 
        "Apex Office Supplies", 
        "Bulk purchase of stationary, print paper, and general office desks", 
        1200.0, 
        "Scope 3", 
        "Category 1: Purchased Goods", 
        0.29, 
        true, 
        "WARNING: Activity data missing. Fallback to spend-based EEIO estimation."
      )
    ))
  }
}
