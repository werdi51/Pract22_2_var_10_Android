package com.example.pract_22_2_var_10

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pract_22_2_var_10.databinding.FragmentSavedTracksBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SavedTracksFragment : Fragment() {
    private var _binding: FragmentSavedTracksBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: SavedTracksAdapter
    private lateinit var database: MusicDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedTracksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = MusicDatabase.getDatabase(requireContext())
        setupRecyclerView()
        loadSavedTracks()

        // Показываем подсказку при первом запуске
        showHint()
    }

    private fun setupRecyclerView() {
        adapter = SavedTracksAdapter(
            tracks = emptyList(),
            onItemClick = { track -> showTrackDetails(track) },
            onDeleteClick = { track -> deleteTrack(track) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun showHint() {
        if (isAdded) {
            Toast.makeText(
                requireContext(),
                "Нажмите для просмотра деталей\nУдерживайте для удаления",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun loadSavedTracks() {
        CoroutineScope(Dispatchers.Main).launch {
            val tracks = withContext(Dispatchers.IO) {
                database.musicDao().getAll()
            }
            adapter.updateItems(tracks)

            if (tracks.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun showTrackDetails(track: MusicItem) {
        val durationMinutes = track.duration / 60000
        val durationSeconds = (track.duration % 60000) / 1000

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Информация о треке")
            .setMessage(
                "Название: ${track.title}\n" +
                        "Исполнитель: ${track.artist}\n" +
                        "Альбом: ${track.album}\n" +
                        "Длительность: ${durationMinutes}:${String.format("%02d", durationSeconds)}"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun deleteTrack(track: MusicItem) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Удаление трека")
            .setMessage("Вы уверены '${track.title}'?")
            .setPositiveButton("Удалить") { _, _ ->
                CoroutineScope(Dispatchers.Main).launch {
                    withContext(Dispatchers.IO) {
                        database.musicDao().delete(track)
                    }
                    loadSavedTracks()
                    Toast.makeText(requireContext(), "Трек удален", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadSavedTracks()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}