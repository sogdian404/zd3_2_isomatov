package com.example.zd3_2_isomatov

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd3_2_isomatov.Movie
import com.example.zd3_2_isomatov.R
import com.squareup.picasso.Picasso
class QuestAdapter(
    private val context: Context,
    var movies: List<Movie>,
    private val onMovieClickListener: OnMovieClickListener
) : RecyclerView.Adapter<QuestAdapter.MovieViewHolder>() {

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

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.Title
        holder.title.setTextColor(Color.parseColor("#00D8B6")) // бирюзовый как в шаблоне
        holder.desc.text = "Year: ${movie.Year}"
        holder.desc.setTextColor(Color.WHITE)

        holder.details.text = "Details"
        holder.details.setTextColor(Color.parseColor("#00D8B6"))
        holder.details.setOnClickListener {
            onMovieClickListener.onDetailsClick(movie)
        }

        // Исправление: проверка на "N/A" и заглушка для постеров
        val posterUrl = if (movie.Poster == "N/A" || movie.Poster.isEmpty()) {
            "https://via.placeholder.com/150x225?text=No+Poster"
        } else {
            movie.Poster
        }

        Picasso.get()
            .load(posterUrl)
            .placeholder(R.drawable.placeholder) // добавьте заглушку в res/drawable
            .error(R.drawable.placeholder)
            .fit()
            .centerCrop()
            .into(holder.image)
    }

    override fun getItemCount() = movies.size
}