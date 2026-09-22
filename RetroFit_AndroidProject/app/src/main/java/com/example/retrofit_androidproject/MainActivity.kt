package com.example.retrofit_androidproject

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    companion object {
        val localPosts = mutableListOf<PostObject>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Root Layout
        val rootLayout = LinearLayout(this)
        rootLayout.orientation = LinearLayout.VERTICAL
        rootLayout.setPadding(50, 80, 50, 50)
        rootLayout.setBackgroundColor(Color.WHITE)

        // Heading
        val heading = TextView(this)
        heading.text = "Retrofit Demo"
        heading.textSize = 32f
        heading.typeface = Typeface.DEFAULT_BOLD
        heading.setTextColor(Color.BLACK)
        heading.setPadding(0, 0, 0, 80)
        rootLayout.addView(heading)

        // ADD DATA button
        val addButton = Button(this)
        addButton.text = "ADD DATA"
        addButton.setTextColor(Color.WHITE)
        addButton.setBackgroundColor(Color.parseColor("#1E88E5")) // Blue
        addButton.textSize = 18f
        val addParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 200
        )
        addParams.setMargins(0, 20, 0, 40)
        addButton.layoutParams = addParams

        // LIST DATA button
        val listButton = Button(this)
        listButton.text = "LIST DATA"
        listButton.setTextColor(Color.WHITE)
        listButton.setBackgroundColor(Color.parseColor("#43A047")) // Green
        listButton.textSize = 18f
        val listParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 200
        )
        listParams.setMargins(0, 20, 0, 40)
        listButton.layoutParams = listParams

        rootLayout.addView(addButton)
        rootLayout.addView(listButton)

        setContentView(rootLayout)

        addButton.setOnClickListener {
            startActivity(Intent(this, AddPostActivity::class.java))
        }

        listButton.setOnClickListener {
            fetchAndShowPosts()
        }
    }

    private fun fetchAndShowPosts() {
        RetrofitClient.api.getPosts().enqueue(object : Callback<List<PostObject>> {
            override fun onResponse(call: Call<List<PostObject>>, response: Response<List<PostObject>>) {
                if (response.isSuccessful) {
                    val apiPosts = response.body() ?: emptyList()
                    val allPosts = localPosts + apiPosts
                    showPostsDialog(allPosts)
                } else {
                    Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<PostObject>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Failure: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showPostsDialog(posts: List<PostObject>) {
        val context = this
        val dialogView = FrameLayout(context)
        dialogView.setBackgroundColor(Color.WHITE)
        
        val mainLayout = LinearLayout(context)
        mainLayout.orientation = LinearLayout.VERTICAL
        mainLayout.setPadding(40, 40, 40, 40)
        mainLayout.setBackgroundColor(Color.WHITE)

        val title = TextView(context)
        title.text = "Posts (GET)"
        title.textSize = 22f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setTextColor(Color.BLACK)
        title.setPadding(0, 0, 0, 30)
        mainLayout.addView(title)

        // Filter Section
        val filterLayout = LinearLayout(context)
        filterLayout.orientation = LinearLayout.HORIZONTAL
        val filterInput = EditText(context)
        filterInput.hint = "Filter User ID"
        filterInput.setTextColor(Color.BLACK)
        filterInput.setHintTextColor(Color.GRAY)
        val filterParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        filterInput.layoutParams = filterParams
        
        val goButton = Button(context)
        goButton.text = "GO"
        goButton.setTextColor(Color.BLACK)
        filterLayout.addView(filterInput)
        filterLayout.addView(goButton)
        mainLayout.addView(filterLayout)

        // Table Header
        val headerLayout = LinearLayout(context)
        headerLayout.setBackgroundColor(Color.LTGRAY)
        headerLayout.setPadding(10, 20, 10, 20)
        val idHeader = createTableCell("ID", 1f, true)
        val userIdHeader = createTableCell("USER ID", 1.5f, true)
        val titleHeader = createTableCell("TITLE", 3f, true)
        headerLayout.addView(idHeader)
        headerLayout.addView(userIdHeader)
        headerLayout.addView(titleHeader)
        mainLayout.addView(headerLayout)

        // Table Content
        val scrollLayout = LinearLayout(context)
        scrollLayout.orientation = LinearLayout.VERTICAL
        
        fun populateTable(filteredPosts: List<PostObject>) {
            scrollLayout.removeAllViews()
            filteredPosts.take(20).forEach { post ->
                val row = LinearLayout(context)
                row.setPadding(10, 15, 10, 15)
                row.addView(createTableCell(post.id.toString(), 1f))
                row.addView(createTableCell(post.userId.toString(), 1.5f))
                row.addView(createTableCell(post.title, 3f))
                scrollLayout.addView(row)
            }
        }

        populateTable(posts)

        val scrollView = ScrollView(context)
        scrollView.addView(scrollLayout)
        val scrollParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 800)
        scrollView.layoutParams = scrollParams
        mainLayout.addView(scrollView)

        dialogView.addView(mainLayout)

        // FAB
        val fab = FloatingActionButton(context)
        fab.setImageResource(android.R.drawable.ic_menu_camera)
        val fabParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        fabParams.gravity = Gravity.BOTTOM or Gravity.END
        fabParams.setMargins(0, 0, 40, 150)
        fab.layoutParams = fabParams
        dialogView.addView(fab)

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setPositiveButton("CLOSE", null)
            .create()

        fab.setOnClickListener {
            Log.d("CAMERA_FAB", "Screen captured successfully")
            Toast.makeText(context, "Screen captured successfully", Toast.LENGTH_SHORT).show()
        }

        goButton.setOnClickListener {
            val userId = filterInput.text.toString()
            if (userId.isNotEmpty()) {
                populateTable(posts.filter { it.userId.toString() == userId })
            } else {
                populateTable(posts)
            }
        }

        dialog.show()
    }

    private fun createTableCell(text: String, weight: Float, isHeader: Boolean = false): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.setTextColor(Color.BLACK)
        tv.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
        if (isHeader) tv.typeface = Typeface.DEFAULT_BOLD
        tv.maxLines = 1
        tv.ellipsize = android.text.TextUtils.TruncateAt.END
        return tv
    }
}
