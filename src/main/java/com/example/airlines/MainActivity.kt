package com.example.airlines

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.airlines.data.Category
import com.example.airlines.fragments.ItemsListFragment
import com.example.airlines.viewmodel.MainViewModel
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[MainViewModel::class.java]
    }

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle

    private var currentCategoryId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Отодвигаем ВСЁ содержимое окна ниже статус-бара и навигационной панели:
        // на новом Android приложение по умолчанию рисуется под ними,
        // из-за чего время и зарядка перекрывали заголовок.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        toggle = ActionBarDrawerToggle(
            this, drawerLayout,
            R.string.drawer_open, R.string.drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        navigationView.setNavigationItemSelectedListener { item ->
            openCategory(item.itemId, item.title.toString())
            navigationView.setCheckedItem(item.itemId)
            drawerLayout.closeDrawers()
            true
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.categories.collect { categories ->
                    rebuildMenu(categories)
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }

    private fun rebuildMenu(categories: List<Category>) {
        val menu = navigationView.menu
        menu.clear()
        categories.forEach { category ->
            menu.add(0, category.id, Menu.NONE, category.name)
        }
        if (currentCategoryId == null && categories.isNotEmpty()) {
            val first = categories.first()
            currentCategoryId = first.id
            navigationView.setCheckedItem(first.id)
            showItemsList(first.id, first.name)
        }
    }

    private fun openCategory(categoryId: Int, categoryName: String) {
        if (categoryId == currentCategoryId) return
        currentCategoryId = categoryId
        showItemsList(categoryId, categoryName)
    }

    private fun showItemsList(categoryId: Int, categoryName: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ItemsListFragment.newInstance(categoryId, categoryName))
            .commit()
    }
}