package com.example.pract_22_2_var_10

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SavedTracksAdapter(
    private var tracks: List<MusicItem>,
    private val onItemClick: (MusicItem) -> Unit,
    private val onDeleteClick: (MusicItem) -> Unit
) : RecyclerView.Adapter<SavedTracksAdapter.SavedTrackViewHolder>() {

    class SavedTrackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.trackTitle)
        val artistTextView: TextView = itemView.findViewById(R.id.trackArtist)
        val albumTextView: TextView = itemView.findViewById(R.id.trackAlbum)
        val durationTextView: TextView = itemView.findViewById(R.id.trackDuration)
    }

    fun updateItems(newTracks: List<MusicItem>) {
        tracks = newTracks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedTrackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_track, parent, false)
        return SavedTrackViewHolder(view)
    }

    override fun onBindViewHolder(holder: SavedTrackViewHolder, position: Int) {
        val track = tracks[position]

        holder.titleTextView.text = track.title
        holder.artistTextView.text = track.artist
        holder.albumTextView.text = track.album

        val minutes = track.duration / 60000
        val seconds = (track.duration % 60000) / 1000
        holder.durationTextView.text = String.format("%d:%02d", minutes, seconds)

        // Короткое нажатие - показать детали
        holder.itemView.setOnClickListener {
            onItemClick(track)
        }

        // Долгое нажатие - удалить
        holder.itemView.setOnLongClickListener {
            onDeleteClick(track)
            true
        }
    }

    override fun getItemCount(): Int {
        return tracks.size
    }
}