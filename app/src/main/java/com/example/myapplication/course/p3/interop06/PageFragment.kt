package com.example.myapplication.course.p3.interop06

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

// region page-fragment
/** Fragment phải là class public, có constructor rỗng: hệ thống tự tạo lại nó. */
class PageFragment : Fragment() {
    private val log: LifecycleLogViewModel by activityViewModels()
    private val name: String get() = requireArguments().getString(ARG_NAME, "?")

    private fun record(callback: String) {
        Log.d("Lesson0306", "$name · $callback")
        log.add(name, callback)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        record("onAttach")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        record("onCreate")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        record("onCreateView")
        return TextView(requireContext()).apply {
            text = "Trang $name"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            setBackgroundColor(if (name == "A") 0xFFD6E4FB.toInt() else 0xFFF8E6C4.toInt())
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) = record("onViewCreated")

    override fun onStart() {
        super.onStart()
        record("onStart")
    }

    override fun onResume() {
        super.onResume()
        record("onResume")
    }

    override fun onPause() {
        record("onPause")
        super.onPause()
    }

    override fun onStop() {
        record("onStop")
        super.onStop()
    }

    override fun onDestroyView() {
        record("onDestroyView")
        super.onDestroyView()
    }

    override fun onDestroy() {
        record("onDestroy")
        super.onDestroy()
    }

    override fun onDetach() {
        record("onDetach")
        super.onDetach()
    }

    companion object {
        private const val ARG_NAME = "name"

        // Truyền tham số bằng arguments, không bằng constructor: arguments được lưu và khôi phục.
        fun newInstance(name: String) = PageFragment().apply {
            arguments = Bundle().apply { putString(ARG_NAME, name) }
        }
    }
}
// endregion
