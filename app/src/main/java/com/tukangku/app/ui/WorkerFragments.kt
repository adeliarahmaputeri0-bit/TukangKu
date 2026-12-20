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

// ---------- 11 Pesanan Masuk (tukang) ----------
class IncomingFragment : BaseFragment<FragmentIncomingBinding>(FragmentIncomingBinding::inflate) {
    private lateinit var adapter: BindAdapter<OrderView, ItemIncomingBinding>

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Pesanan masuk", false)
        adapter = BindAdapter<OrderView, ItemIncomingBinding>(ItemIncomingBinding::inflate) { ib, o ->
            ib.tvCustomer.text = o.customerName
            ib.tvDesc.text = o.order.description
            ib.tvAddress.text = o.order.address
            ib.tvSchedule.text = o.order.schedule
            val pending = o.order.status == Status.MENUNGGU
            ib.rowActions.visibility = if (pending) View.VISIBLE else View.GONE
            ib.tvStatus.visibility = if (pending) View.GONE else View.VISIBLE
            ib.tvStatus.text = Status.label(o.order.status)
            ib.btnAccept.setOnClickListener { changeStatus(o.order.id, Status.DIPROSES) }
            ib.btnReject.setOnClickListener { changeStatus(o.order.id, Status.DITOLAK) }
            ib.root.setOnClickListener { go(R.id.manageOrderFragment, bundleOf("orderId" to o.order.id)) }
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        load()
    }

    private fun changeStatus(id: Long, status: String) {
        launch {
            dao.setStatus(id, status)
            load()
        }
    }

    private fun load() {
        launch {
            val list = dao.ordersOfWorker(session.userId)
            adapter.items = list
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}

// ---------- 12 Kelola Pesanan (tukang) ----------
class ManageOrderFragment : BaseFragment<FragmentManageOrderBinding>(FragmentManageOrderBinding::inflate) {
    private var oid = 0L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        oid = arguments?.getLong("orderId") ?: 0L
        b.header.bindHeader(this, "Pesanan #$oid")
        load()
    }

    private fun setStatus(status: String) {
        launch {
            dao.setStatus(oid, status)
            load()
        }
    }

    private fun load() {
        launch {
            val o = dao.orderView(oid) ?: return@launch
            val st = o.order.status
            b.tvCustomer.text = o.customerName
            b.tvDesc.text = o.order.description
            b.tvDetail.text = "${o.order.address} · ${o.order.schedule}"
            b.tvTotal.text = "Total ${o.order.total.rupiah()}"
            val rejected = st == Status.DITOLAK
            b.stepsBox.visibility = if (rejected) View.GONE else View.VISIBLE
            b.tvRejected.visibility = if (rejected) View.VISIBLE else View.GONE
            b.steps.render(st)
            b.btnDone.visibility = if (st == Status.DIPROSES) View.VISIBLE else View.GONE
            b.rowDecide.visibility = if (st == Status.MENUNGGU) View.VISIBLE else View.GONE
            b.btnDone.setOnClickListener { setStatus(Status.SELESAI) }
            b.btnAccept.setOnClickListener { setStatus(Status.DIPROSES) }
            b.btnReject.setOnClickListener { setStatus(Status.DITOLAK) }
            b.btnChat.setOnClickListener {
                go(R.id.chatFragment, bundleOf(
                    "customerId" to o.order.customerId, "workerId" to o.order.workerId, "title" to o.customerName))
            }
        }
    }
}

// ---------- 13 Profil dan Tarif (tukang) ----------
class WorkerProfileFragment : BaseFragment<FragmentWorkerProfileBinding>(FragmentWorkerProfileBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Profil dan tarif", false)
        val cats = listOf("Listrik", "Pipa", "AC", "Bangunan")
        b.spCategory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, cats)

        launch {
            val w = dao.workerInfo(session.userId) ?: return@launch
            b.tvAvatar.text = w.name.initials()
            b.tvName.text = w.name
            b.tvRating.text = if (w.reviewCount == 0) "Belum ada rating" else "${w.rating.fmt()} rating"
            b.spCategory.setSelection(cats.indexOf(w.category).coerceAtLeast(0))
            b.etAddress.setText(w.address)
            b.etRate.setText(w.rate.toString())
        }

        b.btnSave.setOnClickListener {
            val rate = b.etRate.text.toString().toIntOrNull()
            if (rate == null || rate <= 0) {
                toast("Isi tarif dengan angka")
                return@setOnClickListener
            }
            launch {
                dao.updateWorkerProfile(session.userId, cats[b.spCategory.selectedItemPosition],
                    b.etAddress.text.toString().trim(), rate)
                toast("Profil tersimpan")
            }
        }
        b.btnLogout.setOnClickListener { (requireActivity() as MainActivity).logout() }
    }
}
