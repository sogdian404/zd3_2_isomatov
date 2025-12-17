package com.example.zd3_2_isomatov

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class adapter(
    private val context: Context,
    var movies: List<Movie>,
    private val onMovieClickListener: OnMovieClickListener
) : RecyclerView.Adapter<adapter.MovieViewHolder>() {

    interface OnMovieClickListener {
        fun onDetailsClick(movie: Movie)
    }

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.image_quests)
        val title: TextView = itemView.findViewById(R.id.title_quests)
        val desc: TextView = itemView.findViewById(R.id.descr)
        val details: TextView = itemView.findViewById(R.id.bt_details)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.quests, parent, false)
        return MovieViewHolder(view)
    }

    @SuppressLint("SuspiciousIndentation")
    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.Title
        holder.desc.text = "Год: ${movie.Year}"

        holder.details.setOnClickListener {
            onMovieClickListener.onDetailsClick(movie)
        }

        val poster = holder.image
        Picasso.get()
            .load(movie.Poster)
            .fit()
            .into(poster)
    }

    override fun getItemCount() = movies.size
}

class TV_5 : Activity(), adapter.OnMovieClickListener {

    private lateinit var rec: RecyclerView
    private lateinit var adapter: adapter
    private lateinit var genreSpinner: Spinner
    private lateinit var searchInput: EditText
    private lateinit var searchButton: AppCompatButton

    private val genres = arrayOf(
        "action", "comedy", "drama", "horror", "romance",
        "thriller", "adventure", "fantasy", "animation"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tv5)

        initViews()
        setupSpinner()
        setupRecyclerView()
        setupSearchButton()

        loadMovies("drama", "")
    }

    private fun initViews() {
        rec = findViewById(R.id.recyclers)
        genreSpinner = findViewById(R.id.genres)
        searchInput = findViewById(R.id.input)
        searchButton = findViewById(R.id.search_button)
    }

    private fun setupSpinner() {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genreSpinner.adapter = spinnerAdapter
    }

    private fun setupRecyclerView() {
        rec.layoutManager = GridLayoutManager(this, 3)
        adapter = adapter(this, emptyList(), this)
        rec.adapter = adapter
    }

    private fun setupSearchButton() {
        searchButton.setOnClickListener {
            val selectedGenre = genreSpinner.selectedItem.toString()
            val searchText = searchInput.text.toString().trim()

            if (searchText.isNotEmpty()) {
                loadMovies("", searchText)
            } else {
                loadMovies(selectedGenre, "")
            }
        }
    }

    private fun loadMovies(genre: String, searchQuery: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val query = if (searchQuery.isNotEmpty()) searchQuery else genre
                val response = RetrofitRealization.api.searchMovies(query)

                withContext(Dispatchers.Main) {
                    if (response.Response == "True") {
                        val movies = response.Search ?: emptyList()
                        adapter.movies = movies
                        adapter.notifyDataSetChanged()
                        Toast.makeText(
                            this@TV_5,
                            "Найдено ${movies.size} фильмов",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@TV_5,
                            "Фильмы не найдены",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("TV_5", "Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@TV_5,
                        "Ошибка загрузки: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    override fun onDetailsClick(movie: Movie) {
        showMovieDetailsFragment(movie)
    }

    private fun showMovieDetailsFragment(movie: Movie) {
        val fragment = MovieDetailsFragment.newInstance(movie)

        val fragmentManager = fragmentManager
        val transaction = fragmentManager.beginTransaction()
        transaction.addToBackStack("this")
        transaction.replace(R.id.fragment_container, fragment)
        transaction.commit()
    }
}