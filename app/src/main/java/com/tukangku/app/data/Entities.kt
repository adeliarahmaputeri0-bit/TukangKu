package com.tukangku.app.data

import androidx.room.Entity
import androidx.room.Embedded
import androidx.room.Index
import androidx.room.PrimaryKey

object Role {
    const val CUSTOMER = "CUSTOMER"
    const val WORKER = "WORKER"
}

object Status {
    const val MENUNGGU = "MENUNGGU"
    const val DIPROSES = "DIPROSES"
    const val SELESAI = "SELESAI"
    const val DITOLAK = "DITOLAK"

    fun label(s: String) = when (s) {
        MENUNGGU -> "Menunggu"
        DIPROSES -> "Diproses"
        SELESAI -> "Selesai"
        else -> "Ditolak"
    }
}

@Entity(tableName = "pengguna", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val role: String
)

@Entity(tableName = "tukang")
data class Worker(
    @PrimaryKey val userId: Long,
    val category: String,
    val address: String,
    val rate: Int,
    val rating: Double,
    val reviewCount: Int
)

@Entity(tableName = "pesanan")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val workerId: Long,
    val address: String,
    val schedule: String,
    val description: String,
    val rate: Int,
    val total: Int,
    val status: String
)

@Entity(tableName = "ulasan")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workerId: Long,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val orderId: Long = 0
)

@Entity(tableName = "chat")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val workerId: Long,
    val senderId: Long,
    val text: String,
    val time: Long
)

// Hasil query gabungan (bukan tabel)
data class WorkerInfo(
    val userId: Long,
    val name: String,
    val category: String,
    val address: String,
    val rate: Int,
    val rating: Double,
    val reviewCount: Int
)

data class OrderView(
    @Embedded val order: Order,
    val customerName: String,
    val workerName: String,
    val category: String
)

data class ChatThread(
    val customerId: Long,
    val workerId: Long,
    val partnerName: String,
    val lastMessage: String?
)
