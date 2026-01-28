package com.example.zd3_2_isomatov

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.widget.FrameLayout
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd3_2_isomatov.Movie
import com.example.zd3_2_isomatov.MovieDetailsFragment
import com.example.zd3_2_isomatov.QuestAdapter
import com.example.zd3_2_isomatov.RetrofitRealization
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity // ← добавьте импорт

class TV_5 : AppCompatActivity(), QuestAdapter.OnMovieClickListener{

    private lateinit var rec: RecyclerView
    private lateinit var adapter: QuestAdapter
    private lateinit var genreSpinner: Spinner
    private lateinit var searchInput: EditText
    private lateinit var searchButton: AppCompatButton
    private lateinit var menuButton: ImageButton
    private lateinit var menuPanel: LinearLayout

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
        setupMenuButton()
        setupSearchButton()

        loadMovies("drama", "")
    }

    private fun initViews() {
        rec = findViewById(R.id.recyclers)
        genreSpinner = findViewById(R.id.genres)
        searchInput = findViewById(R.id.input)
        searchButton = findViewById(R.id.search_button)
        menuButton = findViewById(R.id.menu_button)
        menuPanel = findViewById(R.id.menu_panel)
    }

    private fun setupSpinner() {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genreSpinner.adapter = spinnerAdapter
    }

    private fun setupRecyclerView() {
        rec.layoutManager = GridLayoutManager(this, 3)
        adapter = QuestAdapter(this, emptyList(), this)
        rec.adapter = adapter
    }

    private fun setupMenuButton() {
        menuButton.setOnClickListener {
            if (menuPanel.visibility == View.GONE) {
                menuPanel.visibility = View.VISIBLE
            } else {
                menuPanel.visibility = View.GONE
            }
        }
    }

    private fun setupSearchButton() {
        searchButton.setOnClickListener {
            val selectedGenre = genreSpinner.selectedItem.toString()
            val searchText = searchInput.text.toString().trim()

            menuPanel.visibility = View.GONE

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
                            "Found ${movies.size} movies",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@TV_5,
                            "Movies not found: ${response.Error ?: "Unknown error"}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("TV_5", "Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@TV_5,
                        "Load error: ${e.message}",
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
        findViewById<FrameLayout>(R.id.fragment_container).visibility = View.VISIBLE

        val fragment = MovieDetailsFragment.newInstance(movie)
        val transaction = supportFragmentManager.beginTransaction()
        transaction.addToBackStack(null)
        transaction.replace(R.id.fragment_container, fragment)
        transaction.commit()
    }

    override fun onBackPressed() {
        val container = findViewById<FrameLayout>(R.id.fragment_container)
        if (container.visibility == View.VISIBLE) {
            container.visibility = View.GONE
            super.onBackPressed()
        } else {
            super.onBackPressed()
        }
    }
}