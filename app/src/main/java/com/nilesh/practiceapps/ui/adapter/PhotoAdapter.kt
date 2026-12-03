package com.nilesh.practiceapps.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.crossfade
import coil3.request.error
import com.nilesh.practiceapps.R
import com.nilesh.practiceapps.database.model.PhotoDetails
import com.nilesh.practiceapps.databinding.ItemPhotoBinding

/** XML (RecyclerView) list for the Photos screen. */
class PhotoAdapter : ListAdapter<PhotoDetails, PhotoAdapter.Holder>(Diff) {

    class Holder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val photo = getItem(position)
        with(holder.binding) {
            image.contentDescription = photo.title ?: root.context.getString(R.string.image_unavailable)
            image.load(photo.url) {
                crossfade(true)
                error(R.drawable.ic_broken_image)
            }
            badge.isVisible = photo.id != null
            badge.text = photo.id?.let { root.context.getString(R.string.photo_id, it) }
            title.isVisible = !photo.title.isNullOrBlank()
            title.text = photo.title
            description.isVisible = !photo.description.isNullOrBlank()
            description.text = photo.description
        }
    }

    private object Diff : DiffUtil.ItemCallback<PhotoDetails>() {
        override fun areItemsTheSame(a: PhotoDetails, b: PhotoDetails) = a.id == b.id
        override fun areContentsTheSame(a: PhotoDetails, b: PhotoDetails) = a == b
    }
}
