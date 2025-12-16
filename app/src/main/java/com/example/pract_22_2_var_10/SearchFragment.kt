package com.example.pract_22_2_var_10

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pract_22_2_var_10.databinding.FragmentSearchBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TrackAdapter
    private lateinit var database: MusicDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = MusicDatabase.getDatabase(requireContext())
        setupRecyclerView()

        binding.btnSearch.setOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchSpotifyTracks(query)
            } else {
                Toast.makeText(requireContext(), "Введите название трека", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = TrackAdapter(
            items = emptyList(),
            onItemClick = { track -> saveTrackToDatabase(track) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun searchSpotifyTracks(query: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                Toast.makeText(requireContext(), "Ищем треки", Toast.LENGTH_SHORT).show()

                val results = withContext(Dispatchers.IO) {
                    SpotifyManager.searchTracks(query)
                }

                if (results.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Ничего не найдено",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                adapter.updateItems(results)
                Toast.makeText(
                    requireContext(),
                    "Найдено ${results.size} треков",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка поиска: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }
        }
    }

    private fun saveTrackToDatabase(track: MusicItem) {
        CoroutineScope(Dispatchers.Main).launch {
            withContext(Dispatchers.IO) {
                database.musicDao().insert(track)
            }
            Toast.makeText(
                requireContext(),
                "Трек '${track.title}' сохранен",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}