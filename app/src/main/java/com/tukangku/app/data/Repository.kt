package com.tukangku.app.data

import com.tukangku.app.sha256

class Repository(val dao: AppDao) {

    suspend fun login(email: String, pass: String): User? {
        val u = dao.userByEmail(email.trim().lowercase()) ?: return null
        return if (u.passwordHash == pass.sha256()) u else null
    }

    /** Mengembalikan pesan error, atau null kalau berhasil. */
    suspend fun register(name: String, email: String, phone: String, pass: String, role: String): String? {
        val e = email.trim().lowercase()
        if (dao.userByEmail(e) != null) return "Email sudah terdaftar"
        val id = dao.insertUser(
            User(name = name.trim(), email = e, phone = phone.trim(), passwordHash = pass.sha256(), role = role)
        )
        if (role == Role.WORKER) dao.insertWorker(Worker(id, "Listrik", "", 50000, 0.0, 0))
        return null
    }

    suspend fun addReview(o: OrderView, rating: Int, comment: String, customerName: String) {
        dao.insertReview(
            Review(workerId = o.order.workerId, customerName = customerName, rating = rating,
                comment = comment, orderId = o.order.id)
        )
        val w = dao.workerById(o.order.workerId) ?: return
        val count = w.reviewCount + 1
        val newRating = (w.rating * w.reviewCount + rating) / count
        dao.updateWorker(w.copy(rating = newRating, reviewCount = count))
    }

    /** Mengisi data contoh saat aplikasi pertama kali dijalankan. */
    suspend fun seed() {
        if (dao.userCount() > 0) return
        val h = "123456".sha256()

        suspend fun customer(n: String, e: String, p: String) =
            dao.insertUser(User(name = n, email = e, phone = p, passwordHash = h, role = Role.CUSTOMER))

        suspend fun worker(n: String, cat: String, addr: String, rate: Int, rating: Double, cnt: Int): Long {
            val id = dao.insertUser(
                User(name = n, email = n.substringBefore(" ").lowercase() + "@mail.com",
                    phone = "08120000" + (1000 + cnt), passwordHash = h, role = Role.WORKER)
            )
            dao.insertWorker(Worker(id, cat, addr, rate, rating, cnt))
            return id
        }

        val adelia = customer("Adelia Putri", "adelia@mail.com", "081200000001")
        val rina = customer("Rina Putri", "rina@mail.com", "081200000002")
        val doni = customer("Doni Saputra", "doni@mail.com", "081200000003")

        val budi = worker("Budi Santoso", "Listrik", "Jl. Melati No. 3", 80000, 4.8, 24)
        worker("Andi Rahman", "Listrik", "Jl. Kenanga No. 8", 70000, 4.6, 18)
        worker("Dedi Pratama", "Listrik", "Jl. Anggrek No. 12", 65000, 4.5, 12)
        worker("Slamet Wijaya", "Listrik", "Jl. Cempaka No. 5", 60000, 4.3, 9)
        worker("Joko Susilo", "Pipa", "Jl. Flamboyan No. 4", 75000, 4.7, 15)
        worker("Agus Hartono", "Pipa", "Jl. Teratai No. 9", 65000, 4.4, 8)
        worker("Rudi Hermawan", "AC", "Jl. Mawar No. 21", 90000, 4.9, 20)
        worker("Hendra Gunawan", "AC", "Jl. Dahlia No. 6", 85000, 4.5, 11)
        worker("Bambang Wijoyo", "Bangunan", "Jl. Kamboja No. 2", 100000, 4.6, 14)
        worker("Eko Prasetyo", "Bangunan", "Jl. Sakura No. 15", 95000, 4.4, 7)

        dao.insertReview(Review(workerId = budi, customerName = "Rina", rating = 5, comment = "Rapi dan tepat waktu."))
        dao.insertReview(Review(workerId = budi, customerName = "Doni", rating = 5, comment = "Harga sesuai, kerja bagus."))

        dao.insertOrder(Order(customerId = rina, workerId = budi, address = "Jl. Mawar No. 5",
            schedule = "12 Des 2026, 09.00", description = "Stop kontak mati", rate = 80000, total = 160000, status = Status.MENUNGGU))
        dao.insertOrder(Order(customerId = doni, workerId = budi, address = "Jl. Dahlia No. 7",
            schedule = "13 Des 2026, 14.00", description = "Lampu teras mati", rate = 80000, total = 160000, status = Status.MENUNGGU))
        dao.insertOrder(Order(customerId = adelia, workerId = budi, address = "Jl. Mawar No. 5",
            schedule = "10 Des 2026, 09.00", description = "Pasang lampu dapur", rate = 80000, total = 160000, status = Status.DIPROSES))

        val t = System.currentTimeMillis() - 60000
        dao.insertChat(ChatMessage(customerId = adelia, workerId = budi, senderId = adelia, text = "Halo, kapan bisa datang?", time = t))
        dao.insertChat(ChatMessage(customerId = adelia, workerId = budi, senderId = budi, text = "Besok jam 9 ya, Bu.", time = t + 20000))
        dao.insertChat(ChatMessage(customerId = adelia, workerId = budi, senderId = adelia, text = "Baik, ditunggu.", time = t + 40000))
    }
}
