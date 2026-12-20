package com.tukangku.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.tukangku.app.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

abstract class BaseFragment<VB : ViewBinding>(
    private val inflateFn: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : Fragment() {

    private var _b: VB? = null
    protected val b: VB get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = inflateFn(i, c, false)
        return b.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }

    protected val app: App get() = requireActivity().application as App
    protected val repo get() = app.repo
    protected val dao get() = app.repo.dao
    protected val session get() = app.session

    protected fun go(id: Int, args: Bundle? = null, opts: NavOptions? = null) {
        findNavController().navigate(id, args, opts)
    }

    /** Coroutine yang otomatis berhenti saat layar ditutup. */
    protected fun launch(block: suspend CoroutineScope.() -> Unit) =
        viewLifecycleOwner.lifecycleScope.launch(block = block)
}

class BindAdapter<T, VB : ViewBinding>(
    private val inflateFn: (LayoutInflater, ViewGroup?, Boolean) -> VB,
    private val bind: (VB, T) -> Unit
) : RecyclerView.Adapter<BindAdapter.VH<VB>>() {

    var items: List<T> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    class VH<VB : ViewBinding>(val b: VB) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(inflateFn(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH<VB>, position: Int) = bind(holder.b, items[position])

    override fun getItemCount() = items.size
}
