package com.example.airlines.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.airlines.R
import com.example.airlines.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class AircraftDetailFragment : Fragment() {

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[MainViewModel::class.java]
    }

    private var itemId: Int = 0

    private lateinit var btnBack: ImageButton
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvTailNumber: TextView
    private lateinit var tvModel: TextView
    private lateinit var tvCapacity: TextView
    private lateinit var tvAirline: TextView
    private lateinit var tvYear: TextView
    private lateinit var tvRange: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var tvCrew: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvCargo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        itemId = arguments?.getInt(ARG_ITEM_ID) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_aircraft_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnBack = view.findViewById(R.id.btnBack)
        tvDetailTitle = view.findViewById(R.id.tvDetailTitle)
        tvTailNumber = view.findViewById(R.id.tvTailNumber)
        tvModel = view.findViewById(R.id.tvModel)
        tvCapacity = view.findViewById(R.id.tvCapacity)
        tvAirline = view.findViewById(R.id.tvAirline)
        tvYear = view.findViewById(R.id.tvYear)
        tvRange = view.findViewById(R.id.tvRange)
        tvSpeed = view.findViewById(R.id.tvSpeed)
        tvCrew = view.findViewById(R.id.tvCrew)
        tvStatus = view.findViewById(R.id.tvStatus)
        tvCargo = view.findViewById(R.id.tvCargo)

        // Стрелка назад: возвращаемся на список элементов.
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val aircraft = viewModel.aircraftFull(itemId)
            if (aircraft == null) {
                Toast.makeText(requireContext(), "Элемент не найден", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
                return@launch
            }
            tvDetailTitle.text = "Борт ${aircraft.tailNumber}"
            tvTailNumber.text = aircraft.tailNumber
            tvModel.text = aircraft.model
            tvCapacity.text = "${aircraft.capacity} пассажиров"
            tvAirline.text = aircraft.airline
            tvYear.text = aircraft.yearManufactured.toString()
            tvRange.text = "${aircraft.rangeKm} км"
            tvSpeed.text = "${aircraft.cruiseSpeedKmH} км/ч"
            tvCrew.text = "${aircraft.crewSize} чел"
            tvStatus.text = aircraft.status
            tvCargo.text = "${aircraft.cargoKg} кг"
        }
    }

    companion object {
        private const val ARG_ITEM_ID = "item_id"

        @JvmStatic
        fun newInstance(itemId: Int) = AircraftDetailFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_ITEM_ID, itemId)
            }
        }
    }
}