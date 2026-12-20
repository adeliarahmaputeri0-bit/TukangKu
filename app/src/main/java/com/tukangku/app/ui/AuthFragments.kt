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

class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.btnLogin.setOnClickListener {
            val email = b.etEmail.text.toString()
            val pass = b.etPass.text.toString()
            if (email.isBlank() || pass.isBlank()) {
                toast("Isi email dan kata sandi dulu")
                return@setOnClickListener
            }
            launch {
                val u = repo.login(email, pass)
                if (u == null) {
                    toast("Email atau kata sandi salah")
                } else {
                    session.save(u)
                    (requireActivity() as MainActivity).onLoggedIn()
                }
            }
        }
        b.tvRegister.setOnClickListener { go(R.id.registerFragment) }
    }
}

class RegisterFragment : BaseFragment<FragmentRegisterBinding>(FragmentRegisterBinding::inflate) {
    private var role = Role.CUSTOMER

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.header.bindHeader(this, "Daftar akun")
        updateRole()
        b.tvPelanggan.setOnClickListener { role = Role.CUSTOMER; updateRole() }
        b.tvTukang.setOnClickListener { role = Role.WORKER; updateRole() }
        b.btnRegister.setOnClickListener {
            val n = b.etName.text.toString()
            val e = b.etEmail.text.toString()
            val p = b.etPhone.text.toString()
            val pw = b.etPass.text.toString()
            if (n.isBlank() || e.isBlank() || p.isBlank() || pw.isBlank()) {
                toast("Lengkapi semua kolom")
            } else if (!e.contains("@")) {
                toast("Format email tidak valid")
            } else if (pw.length < 6) {
                toast("Kata sandi minimal 6 karakter")
            } else {
                launch {
                    val err = repo.register(n, e, p, pw, role)
                    if (err != null) {
                        toast(err)
                    } else {
                        toast("Akun berhasil dibuat, silakan masuk")
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

    private fun updateRole() {
        b.tvPelanggan.setBackgroundResource(if (role == Role.CUSTOMER) R.drawable.bg_role_on else R.drawable.bg_role_off)
        b.tvTukang.setBackgroundResource(if (role == Role.WORKER) R.drawable.bg_role_on else R.drawable.bg_role_off)
    }
}
