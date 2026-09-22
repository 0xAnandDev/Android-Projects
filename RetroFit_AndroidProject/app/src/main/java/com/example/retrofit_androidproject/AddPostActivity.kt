package com.example.retrofit_androidproject

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddPostActivity : AppCompatActivity() {

    private lateinit var responseView: TextView
    private lateinit var responseLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(60, 60, 60, 60)
        root.setBackgroundColor(Color.WHITE)

        val header = TextView(this)
        header.text = "Add New Post"
        header.textSize = 24f
        header.typeface = Typeface.DEFAULT_BOLD
        header.setTextColor(Color.parseColor("#3F51B5"))
        header.setPadding(0, 0, 0, 50)
        root.addView(header)

        val userIdEdit = createEditText("User ID", android.text.InputType.TYPE_CLASS_NUMBER)
        val titleEdit = createEditText("Title", android.text.InputType.TYPE_CLASS_TEXT)
        val bodyEdit = createEditText("Body", android.text.InputType.TYPE_CLASS_TEXT)
        bodyEdit.minLines = 3
        bodyEdit.gravity = Gravity.TOP

        root.addView(userIdEdit)
        root.addView(titleEdit)
        root.addView(bodyEdit)

        val submitBtn = Button(this)
        submitBtn.text = "SUBMIT"
        submitBtn.setTextColor(Color.WHITE)
        submitBtn.setBackgroundColor(Color.parseColor("#3949AB")) // Deep Blue/Purple
        val btnParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 160)
        btnParams.setMargins(0, 40, 0, 20)
        submitBtn.layoutParams = btnParams
        root.addView(submitBtn)

        val backBtn = Button(this)
        backBtn.text = "BACK TO MENU"
        backBtn.setTextColor(Color.WHITE)
        backBtn.setBackgroundColor(Color.parseColor("#757575")) // Grey
        backBtn.layoutParams = btnParams
        root.addView(backBtn)

        // Server Response Section
        responseLayout = LinearLayout(this)
        responseLayout.orientation = LinearLayout.VERTICAL
        responseLayout.setPadding(30, 30, 30, 30)
        responseLayout.setBackgroundColor(Color.parseColor("#F5F5F5"))
        responseLayout.visibility = LinearLayout.GONE
        val respParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        respParams.setMargins(0, 50, 0, 0)
        responseLayout.layoutParams = respParams

        val respTitle = TextView(this)
        respTitle.text = "Server Response"
        respTitle.setTextColor(Color.BLUE)
        respTitle.typeface = Typeface.DEFAULT_BOLD
        responseLayout.addView(respTitle)

        responseView = TextView(this)
        responseView.textSize = 14f
        responseView.setTextColor(Color.BLACK)
        responseLayout.addView(responseView)
        root.addView(responseLayout)

        setContentView(root)

        backBtn.setOnClickListener { finish() }

        submitBtn.setOnClickListener {
            val uId = userIdEdit.text.toString()
            val title = titleEdit.text.toString()
            val body = bodyEdit.text.toString()

            if (uId.isEmpty() || title.isEmpty() || body.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val post = CreatePostObject(uId.toInt(), title, body)
            RetrofitClient.api.createPost(post).enqueue(object : Callback<PostObject> {
                override fun onResponse(call: Call<PostObject>, response: Response<PostObject>) {
                    if (response.isSuccessful) {
                        val created = response.body()
                        created?.let {
                            // Add to local list so it shows up in MainActivity
                            MainActivity.localPosts.add(0, it)
                        }
                        responseLayout.visibility = LinearLayout.VISIBLE
                        responseView.text = "ID: ${created?.id}\nTitle: ${created?.title}\nStatus: Created (${response.code()})"
                        Toast.makeText(this@AddPostActivity, "Data submitted successfully", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<PostObject>, t: Throwable) {
                    Toast.makeText(this@AddPostActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun createEditText(hint: String, inputType: Int): EditText {
        val et = EditText(this)
        et.hint = hint
        et.setTextColor(Color.BLACK)
        et.setHintTextColor(Color.GRAY)
        et.inputType = inputType
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.setMargins(0, 0, 0, 30)
        et.layoutParams = params
        return et
    }
}
