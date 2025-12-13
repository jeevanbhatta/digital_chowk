package com.nepal.digitalchok

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ReviewDialogFragment : BottomSheetDialogFragment() {

    private var workerId: String = ""
    private var workerName: String = ""
    private var selectedRating: Int = 0
    private var onReviewSubmitted: (() -> Unit)? = null

    companion object {
        fun newInstance(workerId: String, workerName: String): ReviewDialogFragment {
            return ReviewDialogFragment().apply {
                this.workerId = workerId
                this.workerName = workerName
            }
        }
    }

    fun setOnReviewSubmittedListener(listener: () -> Unit) {
        onReviewSubmitted = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_review, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTitle = view.findViewById<android.widget.TextView>(R.id.tvTitle)
        val layoutStars = view.findViewById<LinearLayout>(R.id.layoutStars)
        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etComment = view.findViewById<TextInputEditText>(R.id.etComment)
        val btnSubmit = view.findViewById<MaterialButton>(R.id.btnSubmit)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btnCancel)

        tvTitle.text = getString(R.string.review_for, workerName)

        // Setup star rating
        val stars = mutableListOf<ImageView>()
        for (i in 1..5) {
            val star = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(64, 64).apply {
                    marginEnd = 8
                }
                setImageResource(R.drawable.ic_star_outline)
                setOnClickListener {
                    selectedRating = i
                    updateStars(stars, i)
                }
            }
            stars.add(star)
            layoutStars.addView(star)
        }

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val comment = etComment.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = getString(R.string.enter_your_name)
                return@setOnClickListener
            }

            if (selectedRating == 0) {
                Toast.makeText(requireContext(), R.string.select_rating, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (comment.isEmpty()) {
                etComment.error = getString(R.string.enter_your_review)
                return@setOnClickListener
            }

            // Save review
            ReviewManager.addReview(
                context = requireContext(),
                workerId = workerId,
                customerName = name,
                rating = selectedRating,
                comment = comment
            )

            Toast.makeText(requireContext(), R.string.review_submitted, Toast.LENGTH_SHORT).show()
            onReviewSubmitted?.invoke()
            dismiss()
        }

        btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun updateStars(stars: List<ImageView>, rating: Int) {
        stars.forEachIndexed { index, imageView ->
            imageView.setImageResource(
                if (index < rating) R.drawable.ic_star else R.drawable.ic_star_outline
            )
        }
    }
}

