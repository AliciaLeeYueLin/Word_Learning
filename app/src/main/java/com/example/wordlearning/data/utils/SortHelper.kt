package com.example.wordlearning.data.utils

enum class SortOption(val label: String) {
    TITLE_ASC("Title (A-Z)"),
    TITLE_DESC("Title (Z-A)"),
    DATE_ASC("Date (Oldest First)"),
    DATE_DESC("Date (Newest First)"),
}
object SortHelper {
    val DEFAULT_SORT = SortOption.DATE_DESC

    fun sortTitle (current: SortOption): SortOption{
        return if (current == SortOption.TITLE_ASC){
            SortOption.TITLE_DESC
        }else{
            SortOption.TITLE_ASC
        }
    }

    fun sortDate (current: SortOption): SortOption{
        return if (current == SortOption.DATE_ASC){
            SortOption.DATE_DESC
        }else{
            SortOption.DATE_ASC
        }
    }
}