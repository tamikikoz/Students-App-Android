package com.study.studentsapp

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.divider.MaterialDividerItemDecoration

fun RecyclerView.addDefaultDivider(orientation: Int = LinearLayoutManager.VERTICAL) {
    val dividerItemDecoration = MaterialDividerItemDecoration(context, orientation)
    dividerItemDecoration.setDividerColorResource(context, R.color.divider)
    this.addItemDecoration(dividerItemDecoration)
}