package com.example.airlines.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.airlines.R
import com.example.airlines.data.SortField
import com.example.airlines.data.SortState
import com.example.airlines.viewmodel.MainViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ItemsListFragment : Fragment() {

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[MainViewModel::class.java]
    }

    private var categoryId: Int = 0
    private var categoryName: String = ""

    private lateinit var tvCategoryTitle: TextView
    private lateinit var tvHeaderNumber: TextView
    private lateinit var tvHeaderModel: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AircraftBriefAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            categoryId = it.getInt(ARG_CATEGORY_ID)
            categoryName = it.getString(ARG_CATEGORY_NAME, "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_items_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCategoryTitle = view.findViewById(R.id.tvCategoryTitle)
        tvHeaderNumber = view.findViewById(R.id.tvHeaderNumber)
        tvHeaderModel = view.findViewById(R.id.tvHeaderModel)
        recyclerView = view.findViewById(R.id.recyclerViewItems)

        tvCategoryTitle.text = categoryName

        // Сортировка теперь обычным тапом по заголовку колонки.
        tvHeaderNumber.setOnClickListener { viewModel.sortBy(SortField.NUMBER) }
        tvHeaderModel.setOnClickListener { viewModel.sortBy(SortField.MODEL) }

        adapter = AircraftBriefAdapter(
            // Тап по строке: всплывающее сообщение с доп. информацией.
            // Snackbar показывается ВНIZУ экрана, в отличие от Toast.
            onTap = { brief ->
                Snackbar.make(
                    recyclerView,
                    "Вместимость: ${brief.capacity} пассажиров",
                    Snackbar.LENGTH_SHORT
                ).show()
            },
            // Стрелка в строке: окно детализации.
            onOpenDetail = { brief -> openDetail(brief.id) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.itemsBrief(categoryId).collect { list ->
                        adapter.submitList(list)
                    }
                }
                // Стрелки сортировки прямо в заголовках колонок.
                launch {
                    viewModel.sortState.collect { state ->
                        tvHeaderNumber.text = headerText("Номер борта", SortField.NUMBER, state)
                        tvHeaderModel.text = headerText("Модель", SortField.MODEL, state)
                    }
                }
            }
        }
    }

    private fun headerText(base: String, field: SortField, state: SortState): String {
        if (state.field != field) return base
        return base + if (state.ascending) " ↑" else " ↓"
    }

    private fun openDetail(itemId: Int) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, AircraftDetailFragment.newInstance(itemId))
            .addToBackStack(null)
            .commit()
    }

    companion object {
        private const val ARG_CATEGORY_ID = "category_id"
        private const val ARG_CATEGORY_NAME = "category_name"

        @JvmStatic
        fun newInstance(categoryId: Int, categoryName: String) = ItemsListFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_CATEGORY_ID, categoryId)
                putString(ARG_CATEGORY_NAME, categoryName)
            }
        }
    }
}