package ddwu.mobile.umc.flo_danu.vp.locker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ddwu.mobile.umc.flo_danu.R
import ddwu.mobile.umc.flo_danu.adapter.AlbumRVAdapter
import ddwu.mobile.umc.flo_danu.data.Album
import ddwu.mobile.umc.flo_danu.databinding.FragmentSavedAlbumBinding

class SavedAlbumFragment : Fragment() {

    lateinit var binding: FragmentSavedAlbumBinding
    private val savedAlbums: MutableList<Album> = mutableListOf()
    private lateinit var albumAdapter: AlbumRVAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentSavedAlbumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedAlbums.clear()
        savedAlbums.addAll(loadSavedAlbums())
        albumAdapter = AlbumRVAdapter(savedAlbums)

        binding.savedalbumRv.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            adapter = albumAdapter
            setHasFixedSize(true)
        }
    }

    fun removeItem(position: Int) {
        savedAlbums.removeAt(position)
        albumAdapter.notifyItemRemoved(position)
    }

    fun loadSavedAlbums(): List<Album> {
        return emptyList()
    }
}