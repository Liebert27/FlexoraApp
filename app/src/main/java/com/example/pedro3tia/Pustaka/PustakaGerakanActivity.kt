package com.example.pedro3tia.Pustaka

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityPustakaGerakanBinding
import com.google.android.material.tabs.TabLayoutMediator

class PustakaGerakanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPustakaGerakanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPustakaGerakanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Toolbar dengan tombol kembali
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Pustaka Gerakan"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // 1. Inisialisasi adapter
        val tabsAdapter = PustakaTabsAdapter(this)

        // 2. Pasang adapter ke ViewPager2
        binding.viewPager.adapter = tabsAdapter

        // 3. Hubungkan TabLayout dan ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Gerakan"
                1 -> tab.text = "Program"
            }
        }.attach()
    }
}
