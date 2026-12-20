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

// ---------- 10 Chat ----------
class ChatFragment : BaseFragment<FragmentChatBinding>(FragmentChatBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val cid = arguments?.getLong("customerId") ?: 0L
        val wid = arguments?.getLong("workerId") ?: 0L
        b.header.bindHeader(this, arguments?.getString("title") ?: "Chat")
        val me = session.userId

        val adapter = BindAdapter<ChatMessage, ItemChatBinding>(ItemChatBinding::inflate) { ib, m ->
            val mine = m.senderId == me
            ib.tvMsg.text = m.text
            ib.tvMsg.setBackgroundResource(if (mine) R.drawable.bg_bubble_right else R.drawable.bg_bubble_left)
            ib.tvMsg.setTextColor(ContextCompat.getColor(ib.root.context, if (mine) R.color.white else R.color.dark))
            val lp = ib.tvMsg.layoutParams as FrameLayout.LayoutParams
            lp.gravity = if (mine) Gravity.END else Gravity.START
            ib.tvMsg.layoutParams = lp
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.messages(cid, wid).collect { list ->
                    adapter.items = list
                    if (list.isNotEmpty()) b.rv.scrollToPosition(list.size - 1)
                }
            }
        }

        b.btnSend.setOnClickListener {
            val t = b.etMsg.text.toString().trim()
            if (t.isEmpty()) return@setOnClickListener
            b.etMsg.text.clear()
            launch {
                dao.insertChat(ChatMessage(customerId = cid, workerId = wid, senderId = me,
                    text = t, time = System.currentTimeMillis()))
            }
        }
    }
}

// ---------- Tab Chat ----------
class ChatListFragment : BaseFragment<FragmentChatListBinding>(FragmentChatListBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Chat", false)
        val adapter = BindAdapter<ChatThread, ItemThreadBinding>(ItemThreadBinding::inflate) { ib, t ->
            ib.tvAvatar.text = t.partnerName.initials()
            ib.tvName.text = t.partnerName
            ib.tvLast.text = t.lastMessage ?: "Ketuk untuk memulai percakapan"
            ib.root.setOnClickListener {
                go(R.id.chatFragment, bundleOf(
                    "customerId" to t.customerId, "workerId" to t.workerId, "title" to t.partnerName))
            }
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        launch {
            val list = if (session.role == Role.WORKER) dao.threadsOfWorker(session.userId)
            else dao.threadsOfCustomer(session.userId)
            adapter.items = list
            b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
