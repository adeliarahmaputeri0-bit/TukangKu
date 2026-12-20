package com.tukangku.app

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.tukangku.app.data.Status
import com.tukangku.app.databinding.HeaderBinding
import com.tukangku.app.databinding.LayoutStepsBinding
import java.security.MessageDigest
import java.util.Locale

fun Int.rupiah(): String = "Rp" + String.format(Locale("id", "ID"), "%,d", this)

fun String.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(toByteArray()).joinToString("") { "%02x".format(it) }

fun String.initials(): String =
    trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }

fun String.firstName(): String = trim().split(" ").firstOrNull() ?: this

fun Double.fmt(): String = String.format(Locale.US, "%.1f", this)

fun ratingText(r: Double, count: Int): String = if (count == 0) "Baru" else r.fmt()

fun Context.toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()

fun Fragment.toast(m: String) {
    context?.toast(m)
}

fun starsText(ctx: Context, r: Int): CharSequence {
    val n = r.coerceIn(0, 5)
    val sb = SpannableStringBuilder("★★★★★")
    if (n > 0) sb.setSpan(ForegroundColorSpan(ContextCompat.getColor(ctx, R.color.gold)), 0, n, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    if (n < 5) sb.setSpan(ForegroundColorSpan(ContextCompat.getColor(ctx, R.color.line)), n, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    return sb
}

fun HeaderBinding.bindHeader(f: Fragment, title: String, back: Boolean = true) {
    tvTitle.text = title
    btnBack.visibility = if (back) View.VISIBLE else View.GONE
    btnBack.setOnClickListener { f.findNavController().popBackStack() }
}

private fun paintStep(circle: ImageView, label: TextView, done: Boolean, current: Boolean) {
    circle.setBackgroundResource(if (done) R.drawable.bg_step_done else R.drawable.bg_step_todo)
    circle.setImageResource(if (done) R.drawable.ic_check else 0)
    label.setTypeface(null, if (current) Typeface.BOLD else Typeface.NORMAL)
    label.setTextColor(ContextCompat.getColor(label.context, if (done) R.color.dark else R.color.gray))
}

fun LayoutStepsBinding.render(status: String) {
    val d2 = status == Status.DIPROSES || status == Status.SELESAI
    val d3 = status == Status.SELESAI
    paintStep(c1, t1, true, status == Status.MENUNGGU)
    paintStep(c2, t2, d2, status == Status.DIPROSES)
    paintStep(c3, t3, d3, status == Status.SELESAI)
    val on = ContextCompat.getColor(root.context, R.color.primary)
    val off = ContextCompat.getColor(root.context, R.color.line)
    line1.setBackgroundColor(if (d2) on else off)
    line2.setBackgroundColor(if (d3) on else off)
}
