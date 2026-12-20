package com.tukangku.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.LinearLayoutManager
import com.tukangku.app.*
import com.tukangku.app.data.*
import com.tukangku.app.databinding.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ---------- 03 Beranda ----------
class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Halo, ${session.name.firstName()}", false)
        mapOf(
            b.cardListrik to "Listrik", b.cardPipa to "Pipa",
            b.cardAc to "AC", b.cardBangunan to "Bangunan"
        ).forEach { (card, cat) ->
            card.setOnClickListener { go(R.id.workerListFragment, bundleOf("category" to cat)) }
        }
        b.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val q = b.etSearch.text.toString().trim()
                if (q.isNotEmpty()) go(R.id.workerListFragment, bundleOf("query" to q))
                true
            } else false
        }
    }
}

// ---------- 04 Daftar Tukang ----------
class WorkerListFragment : BaseFragment<FragmentWorkerListBinding>(FragmentWorkerListBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val cat = arguments?.getString("category").orEmpty()
        val q = arguments?.getString("query").orEmpty()
        b.header.bindHeader(this, if (q.isNotBlank()) "Hasil: $q" else "Tukang ${cat.lowercase()}")

        val adapter = BindAdapter<WorkerInfo, ItemWorkerBinding>(ItemWorkerBinding::inflate) { ib, w ->
            ib.tvAvatar.text = w.name.initials()
            ib.tvName.text = w.name
            ib.tvInfo.text = "${ratingText(w.rating, w.reviewCount)} · ${w.rate.rupiah()}/jam"
            ib.root.setOnClickListener { go(R.id.workerDetailFragment, bundleOf("workerId" to w.userId)) }
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        launch {
            val list = if (q.isNotBlank()) dao.searchWorkers(q) else dao.workersByCategory(cat)
            adapter.items = list
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

// ---------- 05 Detail Tukang ----------
class WorkerDetailFragment : BaseFragment<FragmentWorkerDetailBinding>(FragmentWorkerDetailBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Detail tukang")
        val wid = arguments?.getLong("workerId") ?: 0L
        launch {
            val w = dao.workerInfo(wid) ?: run {
                findNavController().popBackStack()
                return@launch
            }
            val addr = if (w.address.isBlank()) "" else " · ${w.address}"
            b.tvAvatar.text = w.name.initials()
            b.tvName.text = w.name
            b.tvInfo.text = "Tukang ${w.category.lowercase()}$addr"
            b.tvRating.text = ratingText(w.rating, w.reviewCount)
            b.tvRate.text = w.rate.rupiah()

            val list = dao.reviews(wid)
            b.tvNoReview.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            list.forEach { r ->
                val ib = ItemReviewBinding.inflate(layoutInflater, b.reviewBox, false)
                ib.tvName.text = r.customerName
                ib.tvStars.text = starsText(requireContext(), r.rating)
                ib.tvComment.text = r.comment
                b.reviewBox.addView(ib.root)
            }
            b.btnOrder.setOnClickListener { go(R.id.orderFormFragment, bundleOf("workerId" to wid)) }
        }
    }
}

// ---------- 06 Form Pesanan ----------
class OrderFormFragment : BaseFragment<FragmentOrderFormBinding>(FragmentOrderFormBinding::inflate) {
    private var worker: WorkerInfo? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Form pesanan")
        val wid = arguments?.getLong("workerId") ?: 0L
        launch {
            worker = dao.workerInfo(wid)
            worker?.let {
                b.tvRate.text = "${it.rate.rupiah()}/jam"
                b.tvTotal.text = (it.rate * 2).rupiah()
            }
        }
        b.etSchedule.setOnClickListener { pickDateTime() }
        b.btnSend.setOnClickListener {
            val w = worker ?: return@setOnClickListener
            val addr = b.etAddress.text.toString().trim()
            val sch = b.etSchedule.text.toString().trim()
            val desc = b.etDesc.text.toString().trim()
            if (addr.isEmpty() || sch.isEmpty() || desc.isEmpty()) {
                toast("Lengkapi alamat, jadwal, dan deskripsi")
                return@setOnClickListener
            }
            launch {
                val id = dao.insertOrder(
                    Order(customerId = session.userId, workerId = w.userId, address = addr, schedule = sch,
                        description = desc, rate = w.rate, total = w.rate * 2, status = Status.MENUNGGU)
                )
                go(R.id.orderStatusFragment, bundleOf("orderId" to id),
                    navOptions { popUpTo(R.id.homeFragment) { inclusive = false } })
            }
        }
    }

    private fun pickDateTime() {
        val c = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, mo, d ->
            TimePickerDialog(requireContext(), { _, h, min ->
                c.set(y, mo, d, h, min)
                val f = SimpleDateFormat("d MMM yyyy, HH.mm", Locale("id", "ID"))
                _binding()?.etSchedule?.setText(f.format(c.time))
            }, 9, 0, true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun _binding(): FragmentOrderFormBinding? = if (view != null) b else null
}

// ---------- 07 / 08 Status Pesanan ----------
class OrderStatusFragment : BaseFragment<FragmentOrderStatusBinding>(FragmentOrderStatusBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Status pesanan")
        val oid = arguments?.getLong("orderId") ?: 0L
        launch {
            val o = dao.orderView(oid) ?: return@launch
            val st = o.order.status
            val rejected = st == Status.DITOLAK
            b.tvAvatar.text = o.workerName.initials()
            b.tvName.text = o.workerName
            b.tvCat.text = "Tukang ${o.category.lowercase()}"
            b.tvTotal.text = o.order.total.rupiah()
            b.progressBox.visibility = if (rejected) View.GONE else View.VISIBLE
            b.rejectedBox.visibility = if (rejected) View.VISIBLE else View.GONE
            b.steps.render(st)
            b.btnChat.visibility = if (rejected) View.GONE else View.VISIBLE
            b.btnOther.visibility = if (rejected) View.VISIBLE else View.GONE
            val reviewed = dao.reviewCountForOrder(oid) > 0
            b.btnReview.visibility = if (st == Status.SELESAI && !reviewed) View.VISIBLE else View.GONE

            b.btnChat.setOnClickListener {
                go(R.id.chatFragment, bundleOf(
                    "customerId" to o.order.customerId, "workerId" to o.order.workerId, "title" to o.workerName))
            }
            b.btnReview.setOnClickListener { go(R.id.reviewFragment, bundleOf("orderId" to oid)) }
            b.btnOther.setOnClickListener {
                go(R.id.workerListFragment, bundleOf("category" to o.category),
                    navOptions { popUpTo(R.id.orderStatusFragment) { inclusive = true } })
            }
        }
    }
}

// ---------- 09 Beri Ulasan ----------
class ReviewFragment : BaseFragment<FragmentReviewBinding>(FragmentReviewBinding::inflate) {
    private var rating = 4

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Beri ulasan")
        val oid = arguments?.getLong("orderId") ?: 0L
        val stars = listOf(b.s1, b.s2, b.s3, b.s4, b.s5)
        stars.forEachIndexed { i, tv ->
            tv.setOnClickListener { rating = i + 1; paint(stars) }
        }
        paint(stars)
        launch {
            val o = dao.orderView(oid) ?: return@launch
            b.tvAvatar.text = o.workerName.initials()
            b.tvName.text = o.workerName
            b.btnSend.setOnClickListener {
                val comment = b.etComment.text.toString().trim()
                this@ReviewFragment.launch {
                    repo.addReview(o, rating, comment, session.name.firstName())
                    toast("Terima kasih atas ulasanmu")
                    findNavController().popBackStack()
                }
            }
        }
    }

    private fun paint(stars: List<android.widget.TextView>) {
        stars.forEachIndexed { i, tv ->
            tv.setTextColor(ContextCompat.getColor(requireContext(), if (i < rating) R.color.gold else R.color.line))
        }
    }
}

// ---------- Tab Pesanan (pelanggan) ----------
class OrderListFragment : BaseFragment<FragmentOrderListBinding>(FragmentOrderListBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Pesanan saya", false)
        val adapter = BindAdapter<OrderView, ItemOrderBinding>(ItemOrderBinding::inflate) { ib, o ->
            ib.tvName.text = o.workerName
            ib.tvStatus.text = Status.label(o.order.status)
            ib.tvDesc.text = o.order.description
            ib.tvSchedule.text = o.order.schedule
            ib.root.setOnClickListener { go(R.id.orderStatusFragment, bundleOf("orderId" to o.order.id)) }
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        launch {
            val list = dao.ordersOfCustomer(session.userId)
            adapter.items = list
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

// ---------- Tab Profil (pelanggan) ----------
class CustomerProfileFragment : BaseFragment<FragmentCustomerProfileBinding>(FragmentCustomerProfileBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Profil", false)
        launch {
            val u = dao.userById(session.userId) ?: return@launch
            b.tvAvatar.text = u.name.initials()
            b.tvName.text = u.name
            b.tvEmail.text = u.email
            b.tvPhone.text = u.phone
        }
        b.btnLogout.setOnClickListener { (requireActivity() as MainActivity).logout() }
    }
}
