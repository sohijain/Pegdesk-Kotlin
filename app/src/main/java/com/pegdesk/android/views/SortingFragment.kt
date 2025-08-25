package com.pegdesk.android.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pegdesk.android.R
import com.pegdesk.android.databinding.BottomSheetDialogSortingBinding
import com.pegdesk.android.databinding.ItemSortBinding
import com.pegdesk.android.enums.SortOption

class SortingFragment : BottomSheetDialogFragment() {

    private val sortingList: List<SortOption> = SortOption.values().asList()
    private var _binding: BottomSheetDialogSortingBinding? = null
    private val binding get() = _binding!!

    var onItemSelected: ((sortOption: SortOption) -> Unit)? = null

    companion object {
        private const val SORT_KEY = "SORT_KEY"

        fun newInstance(sortOption: SortOption) = SortingFragment().apply {
            arguments = Bundle().apply {
                putInt(SORT_KEY, sortOption.ordinal)
            }
        }
    }

    private lateinit var selectedSortOption: SortOption

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            val ordinal = it.getInt(SORT_KEY, 0)
            selectedSortOption = SortOption.values()[ordinal]
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetDialogSortingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.sortingRV.layoutManager = LinearLayoutManager(requireContext())
        binding.sortingRV.adapter = SortAdapter()

        binding.cancelTxt.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class SortAdapter : RecyclerView.Adapter<SortAdapter.ViewHolder>() {

        private val defaultColor: Int by lazy {
            ContextCompat.getColor(requireContext(), R.color.black)
        }
        private val selectedColor: Int by lazy {
            ContextCompat.getColor(requireContext(), R.color.primary)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemSortBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bindItem(position)
        }

        override fun getItemCount(): Int = sortingList.size

        inner class ViewHolder(private val binding: ItemSortBinding) : RecyclerView.ViewHolder(binding.root) {

            init {
                binding.root.setOnClickListener {
                    onItemSelected?.invoke(sortingList[bindingAdapterPosition])
                    dismiss()
                }
            }

            fun bindItem(position: Int) {
                with(sortingList[position]) {
                    binding.itemTV.text = title
                    binding.itemTV.setTextColor(
                        if (ordinal == selectedSortOption.ordinal) selectedColor else defaultColor
                    )
                }
            }
        }
    }
}
