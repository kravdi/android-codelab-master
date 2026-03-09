package com.sap.codelab.view.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.sap.codelab.databinding.RecyclerviewMemoBinding
import com.sap.codelab.model.Memo

/**
 * Adapter containing a set of memos.
 */
internal class MemoAdapter(
    private val onClick: (Memo) -> Unit,
    private val onCheckedChanged: (Memo, Boolean) -> Unit
) : ListAdapter<Memo, MemoViewHolder>(MemoDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoViewHolder {
        return MemoViewHolder(RecyclerviewMemoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: MemoViewHolder, position: Int) {
        holder.update(getItem(position), onClick, onCheckedChanged)
    }
}

private object MemoDiffCallback : DiffUtil.ItemCallback<Memo>() {
    override fun areItemsTheSame(oldItem: Memo, newItem: Memo): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Memo, newItem: Memo): Boolean = oldItem == newItem
}
