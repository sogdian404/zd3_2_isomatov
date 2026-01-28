package com.example.zd3_2_isomatov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.gson.Gson
import com.squareup.picasso.Picasso
import androidx.fragment.app.Fragment
import com.example.zd3_2_isomatov.Movie
import com.example.zd3_2_isomatov.R
class MovieDetailsFragment : Fragment() {

    companion object {
        private const val ARG_MOVIE = "movie"

        fun newInstance(movie: Movie): MovieDetailsFragment {
            val fragment = MovieDetailsFragment()
            val args = Bundle()
            args.putString(ARG_MOVIE, Gson().toJson(movie))
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_movie_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieJson = arguments?.getString(ARG_MOVIE)
        val movie = Gson().fromJson(movieJson, Movie::class.java)
        view.findViewById<Button>(R.id.buttonBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<TextView>(R.id.titleTextView).text = movie.Title
        view.findViewById<TextView>(R.id.descrTextView).text = movie.Year

        val poster = view.findViewById<ImageView>(R.id.posterImageView)
        Picasso.get()
            .load(movie.Poster)
            .fit()
            .into(poster)
    }
}