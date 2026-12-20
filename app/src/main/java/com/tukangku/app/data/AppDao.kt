package com.tukangku.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Insert suspend fun insertUser(u: User): Long
    @Insert suspend fun insertWorker(w: Worker)
    @Insert suspend fun insertOrder(o: Order): Long
    @Insert suspend fun insertReview(r: Review)
    @Insert suspend fun insertChat(c: ChatMessage)
    @Update suspend fun updateWorker(w: Worker)

    @Query("SELECT * FROM pengguna WHERE email = :email LIMIT 1")
    suspend fun userByEmail(email: String): User?

    @Query("SELECT * FROM pengguna WHERE id = :id LIMIT 1")
    suspend fun userById(id: Long): User?

    @Query("SELECT COUNT(*) FROM pengguna")
    suspend fun userCount(): Int

    @Query("SELECT * FROM tukang WHERE userId = :id LIMIT 1")
    suspend fun workerById(id: Long): Worker?

    @Query("SELECT w.userId AS userId, u.name AS name, w.category AS category, w.address AS address, w.rate AS rate, w.rating AS rating, w.reviewCount AS reviewCount FROM tukang w INNER JOIN pengguna u ON u.id = w.userId WHERE w.category = :cat ORDER BY w.rating DESC")
    suspend fun workersByCategory(cat: String): List<WorkerInfo>

    @Query("SELECT w.userId AS userId, u.name AS name, w.category AS category, w.address AS address, w.rate AS rate, w.rating AS rating, w.reviewCount AS reviewCount FROM tukang w INNER JOIN pengguna u ON u.id = w.userId WHERE u.name LIKE '%' || :q || '%' OR w.category LIKE '%' || :q || '%' ORDER BY w.rating DESC")
    suspend fun searchWorkers(q: String): List<WorkerInfo>

    @Query("SELECT w.userId AS userId, u.name AS name, w.category AS category, w.address AS address, w.rate AS rate, w.rating AS rating, w.reviewCount AS reviewCount FROM tukang w INNER JOIN pengguna u ON u.id = w.userId WHERE w.userId = :id LIMIT 1")
    suspend fun workerInfo(id: Long): WorkerInfo?

    @Query("UPDATE tukang SET category = :cat, address = :addr, rate = :rate WHERE userId = :id")
    suspend fun updateWorkerProfile(id: Long, cat: String, addr: String, rate: Int)

    @Query("SELECT * FROM ulasan WHERE workerId = :id ORDER BY id DESC")
    suspend fun reviews(id: Long): List<Review>

    @Query("SELECT COUNT(*) FROM ulasan WHERE orderId = :orderId")
    suspend fun reviewCountForOrder(orderId: Long): Int

    @Query("SELECT o.*, cu.name AS customerName, wu.name AS workerName, w.category AS category FROM pesanan o INNER JOIN pengguna cu ON cu.id = o.customerId INNER JOIN pengguna wu ON wu.id = o.workerId INNER JOIN tukang w ON w.userId = o.workerId WHERE o.id = :id LIMIT 1")
    suspend fun orderView(id: Long): OrderView?

    @Query("SELECT o.*, cu.name AS customerName, wu.name AS workerName, w.category AS category FROM pesanan o INNER JOIN pengguna cu ON cu.id = o.customerId INNER JOIN pengguna wu ON wu.id = o.workerId INNER JOIN tukang w ON w.userId = o.workerId WHERE o.customerId = :uid ORDER BY o.id DESC")
    suspend fun ordersOfCustomer(uid: Long): List<OrderView>

    @Query("SELECT o.*, cu.name AS customerName, wu.name AS workerName, w.category AS category FROM pesanan o INNER JOIN pengguna cu ON cu.id = o.customerId INNER JOIN pengguna wu ON wu.id = o.workerId INNER JOIN tukang w ON w.userId = o.workerId WHERE o.workerId = :uid ORDER BY o.id DESC")
    suspend fun ordersOfWorker(uid: Long): List<OrderView>

    @Query("UPDATE pesanan SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: String)

    @Query("SELECT DISTINCT o.customerId AS customerId, o.workerId AS workerId, wu.name AS partnerName, (SELECT c.text FROM chat c WHERE c.customerId = o.customerId AND c.workerId = o.workerId ORDER BY c.time DESC, c.id DESC LIMIT 1) AS lastMessage FROM pesanan o INNER JOIN pengguna wu ON wu.id = o.workerId WHERE o.customerId = :uid")
    suspend fun threadsOfCustomer(uid: Long): List<ChatThread>

    @Query("SELECT DISTINCT o.customerId AS customerId, o.workerId AS workerId, cu.name AS partnerName, (SELECT c.text FROM chat c WHERE c.customerId = o.customerId AND c.workerId = o.workerId ORDER BY c.time DESC, c.id DESC LIMIT 1) AS lastMessage FROM pesanan o INNER JOIN pengguna cu ON cu.id = o.customerId WHERE o.workerId = :uid")
    suspend fun threadsOfWorker(uid: Long): List<ChatThread>

    @Query("SELECT * FROM chat WHERE customerId = :c AND workerId = :w ORDER BY time ASC, id ASC")
    fun messages(c: Long, w: Long): Flow<List<ChatMessage>>
}
