package com.yallaseva.models_api.listing.home_page.res

import com.yallaseva.models_api.listing.all_category.res.CategoryDetails

data class HomeItemData(
    val banner: ArrayList<HomeBanner>,
    val category: ArrayList<CategoryDetails>
)