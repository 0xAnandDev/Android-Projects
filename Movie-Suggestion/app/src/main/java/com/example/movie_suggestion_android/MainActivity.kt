package com.example.movie_suggestion_android

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var container: FrameLayout
    private lateinit var radioGroup: RadioGroup
    private lateinit var checkBoxes: List<CheckBox>
    private lateinit var spinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        container = findViewById(R.id.container)
        radioGroup = findViewById(R.id.rg_views)
        checkBoxes = listOf(
            findViewById(R.id.cb_table),
            findViewById(R.id.cb_grid),
            findViewById(R.id.cb_scroll),
            findViewById(R.id.cb_recycler)
        )
        spinner = findViewById(R.id.spinner)

        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val spinnerData = listOf("Select View", "Table view", "Grid view", "Scroll view & Card Layout", "Recycler view")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, spinnerData)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter
    }

    private fun setupListeners() {
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val index = when (checkedId) {
                R.id.rb_table -> 1
                R.id.rb_grid -> 2
                R.id.rb_scroll -> 3
                R.id.rb_recycler -> 4
                else -> 0
            }
            if (index != 0) syncSelections(index)
        }

        checkBoxes.forEachIndexed { index, checkBox ->
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    syncSelections(index + 1)
                }
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) {
                    syncSelections(position)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private var isSyncing = false
    private fun syncSelections(index: Int) {
        if (isSyncing) return
        isSyncing = true

        // Update RadioButtons
        val rbId = when (index) {
            1 -> R.id.rb_table
            2 -> R.id.rb_grid
            3 -> R.id.rb_scroll
            4 -> R.id.rb_recycler
            else -> -1
        }
        if (radioGroup.checkedRadioButtonId != rbId) {
            radioGroup.check(rbId)
        }

        // Update CheckBoxes
        checkBoxes.forEachIndexed { i, checkBox ->
            checkBox.isChecked = (i + 1 == index)
        }

        // Update Spinner
        if (spinner.selectedItemPosition != index) {
            spinner.setSelection(index)
        }

        // Show View
        when (index) {
            1 -> showTableView()
            2 -> showGridView()
            3 -> showCardListView()
            4 -> showHorizontalRecycler()
        }

        isSyncing = false
    }

    private fun showTableView() {
        container.removeAllViews()
        val view = layoutInflater.inflate(R.layout.layout_movie_table, container, false)
        val tableLayout = view.findViewById<TableLayout>(R.id.table_layout)
        movies.forEach { movie ->
            val row = layoutInflater.inflate(R.layout.item_movie_table_row, tableLayout, false) as TableRow
            row.findViewById<TextView>(R.id.movie_name).text = movie.movieName
            row.findViewById<TextView>(R.id.movie_year).text = movie.year.toString()
            row.findViewById<ImageView>(R.id.movie_poster).setImageResource(movie.resId)
            tableLayout.addView(row)
        }
        container.addView(view)
    }

    private fun showGridView() {
        container.removeAllViews()
        val view = layoutInflater.inflate(R.layout.layout_movie_common_recycler, container, false)
        view.findViewById<TextView>(R.id.view_title).text = "Movie Grid View"
        val rv = view.findViewById<RecyclerView>(R.id.recycler_view)
        rv.layoutManager = GridLayoutManager(this, 2)
        rv.adapter = MovieAdapter(movies, R.layout.item_movie_grid) { v, movie ->
            v.findViewById<TextView>(R.id.movie_name).text = movie.movieName
            v.findViewById<TextView>(R.id.movie_year).text = movie.year.toString()
            v.findViewById<ImageView>(R.id.movie_poster).setImageResource(movie.resId)
        }
        container.addView(view)
    }

    private fun showCardListView() {
        container.removeAllViews()
        val view = layoutInflater.inflate(R.layout.layout_movie_common_recycler, container, false)
        view.findViewById<TextView>(R.id.view_title).text = "Movie Card List View"
        val rv = view.findViewById<RecyclerView>(R.id.recycler_view)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = MovieAdapter(movies, R.layout.item_movie_card) { v, movie ->
            v.findViewById<TextView>(R.id.movie_name).text = movie.movieName
            v.findViewById<TextView>(R.id.movie_year).text = movie.year.toString()
            v.findViewById<ImageView>(R.id.movie_poster).setImageResource(movie.resId)
        }
        container.addView(view)
    }

    private fun showHorizontalRecycler() {
        container.removeAllViews()
        val view = layoutInflater.inflate(R.layout.layout_movie_common_recycler, container, false)
        view.findViewById<TextView>(R.id.view_title).text = "Horizontal Recycler View"
        val rv = view.findViewById<RecyclerView>(R.id.recycler_view)
        rv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rv.adapter = MovieAdapter(movies, R.layout.item_movie_horizontal) { v, movie ->
            (v as ImageView).setImageResource(movie.resId)
        }
        container.addView(view)
    }

    val movies: List<Movie>
        get() = listOf(
            Movie(movieName = "gunturukaram", year = 2023, resId = R.drawable.gunturukaram),
            Movie(movieName = "kingdom", year = 2025, resId = R.drawable.kingdom),
            Movie(movieName = "mangalavaram", year = 2024, resId = R.drawable.mangalavaram),
            Movie(movieName = "pushpa", year = 2021, resId = R.drawable.pushpa),
            Movie(movieName = "temper", year = 2022, resId = R.drawable.temper),
            Movie(movieName = "v", year = 2022, resId = R.drawable.v)
        )

    class MovieAdapter(
        private val movies: List<Movie>,
        private val layoutId: Int,
        private val bind: (View, Movie) -> Unit
    ) : RecyclerView.Adapter<MovieAdapter.ViewHolder>() {
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
            LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        )
        override fun onBindViewHolder(holder: ViewHolder, position: Int) = bind(holder.itemView, movies[position])
        override fun getItemCount() = movies.size
    }
}