package com.example.intentdemo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class DynamicFragment : Fragment() {

    companion object {
        fun newInstance(number: Int): DynamicFragment {
            val args = Bundle()
            args.putInt("num", number)
            val fragment = DynamicFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dynamic, container, false)
        val tv = view.findViewById<TextView>(R.id.tvFragNumber)
        val num = arguments?.getInt("num", -1) ?: -1
        tv.text = if (num == -1) "Fragment Number: null" else "Fragment Number: $num"
        return view
    }
}