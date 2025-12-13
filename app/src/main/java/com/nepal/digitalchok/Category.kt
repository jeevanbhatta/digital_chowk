package com.nepal.digitalchok

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class Category(
    val id: String,
    @StringRes val nameResId: Int,
    @DrawableRes val iconResId: Int,
    val workerCount: Int = 0
) {
    companion object {
        fun getDefaultCategories(): List<Category> = listOf(
            Category("plumber", R.string.category_plumber, R.drawable.ic_category_plumber, 15),
            Category("electrician", R.string.category_electrician, R.drawable.ic_category_electrician, 12),
            Category("carpenter", R.string.category_carpenter, R.drawable.ic_category_carpenter, 8),
            Category("painter", R.string.category_painter, R.drawable.ic_category_painter, 10),
            Category("mason", R.string.category_mason, R.drawable.ic_category_mason, 6),
            Category("cleaner", R.string.category_cleaner, R.drawable.ic_category_cleaner, 20),
            Category("gardener", R.string.category_gardener, R.drawable.ic_category_gardener, 5),
            Category("driver", R.string.category_driver, R.drawable.ic_category_driver, 18),
            Category("cook", R.string.category_cook, R.drawable.ic_category_cook, 7),
            Category("tailor", R.string.category_tailor, R.drawable.ic_category_tailor, 4),
            Category("mechanic", R.string.category_mechanic, R.drawable.ic_category_mechanic, 9),
            Category("helper", R.string.category_helper, R.drawable.ic_category_helper, 25)
        )
    }
}

