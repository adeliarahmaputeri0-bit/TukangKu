package com.tukangku.app

import android.app.Application
import android.content.Context
import com.tukangku.app.data.AppDatabase
import com.tukangku.app.data.Repository
import com.tukangku.app.data.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    lateinit var repo: Repository
    lateinit var session: Session

    override fun onCreate() {
        super.onCreate()
        repo = Repository(AppDatabase.get(this).dao())
        session = Session(this)
        CoroutineScope(Dispatchers.IO).launch { repo.seed() }
    }
}

/** Menyimpan siapa yang sedang login (SharedPreferences). */
class Session(ctx: Context) {
    private val p = ctx.getSharedPreferences("session", Context.MODE_PRIVATE)

    val userId: Long get() = p.getLong("userId", 0L)
    val role: String get() = p.getString("role", "") ?: ""
    val name: String get() = p.getString("name", "") ?: ""
    val isLoggedIn: Boolean get() = userId != 0L

    fun save(u: User) {
        p.edit().putLong("userId", u.id).putString("role", u.role).putString("name", u.name).apply()
    }

    fun clear() {
        p.edit().clear().apply()
    }
}
