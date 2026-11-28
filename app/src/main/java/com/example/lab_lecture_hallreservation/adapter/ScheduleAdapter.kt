package com.example.lab_lecture_hallreservation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lab_lecture_hallreservation.R
import com.example.lab_lecture_hallreservation.data.ReservationDbHelper
import com.example.lab_lecture_hallreservation.databinding.ItemScheduleCardBinding
import com.example.lab_lecture_hallreservation.model.Reservation

/**
 * RecyclerView adapter for displaying today's lab and lecture hall schedule cards.
 */
class ScheduleAdapter(
    private val onCheckClick: (Reservation) -> Unit
) : RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

    private val items = mutableListOf<Reservation>()

    fun submitList(newItems: List<Reservation>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val binding = ItemScheduleCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScheduleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ScheduleViewHolder(
        private val binding: ItemScheduleCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(reservation: Reservation) {
            val context = binding.root.context
            binding.tvCourseCode.text = reservation.courseCode
            binding.tvSubject.text = reservation.subject
            binding.tvDate.text = reservation.reservationDate
            binding.tvTime.text = reservation.timeSlot
            binding.tvLocation.text = reservation.location
            binding.tvAcademicYear.text = reservation.academicYear
            binding.tvStatus.text = reservation.status

            when (reservation.status) {
                ReservationDbHelper.STATUS_CHECKED_IN -> {
                    binding.tvStatus.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.status_checked_in_bg)
                    )
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_checked_in_text)
                    )
                }
                ReservationDbHelper.STATUS_PENDING -> {
                    binding.tvStatus.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.status_pending_bg)
                    )
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_pending_text)
                    )
                }
                else -> {
                    binding.tvStatus.setBackgroundColor(
                        ContextCompat.getColor(context, R.color.status_confirmed_bg)
                    )
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_confirmed_text)
                    )
                }
            }

            binding.btnCheck.setOnClickListener {
                onCheckClick(reservation)
            }
            binding.root.setOnClickListener {
                onCheckClick(reservation)
            }
        }
    }
}
