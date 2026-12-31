package com.example.myapplication.course.p3.interop06

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.myapplication.R

// region host-fragment
/** Fragment cha: chứa một khung và hai nút để thay trang / quay lại trong childFragmentManager. */
class HostFragment : Fragment(R.layout.lesson0306_host) { // constructor này tự inflate layout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // savedInstanceState != null: FragmentManager đã tự khôi phục trang, đừng add lần nữa.
        if (savedInstanceState == null && childFragmentManager.fragments.isEmpty()) {
            childFragmentManager.commit {
                setReorderingAllowed(true)
                add(R.id.lesson0306_page_container, PageFragment.newInstance("A"))
            }
        }

        view.findViewById<Button>(R.id.lesson0306_open).setOnClickListener {
            if (childFragmentManager.backStackEntryCount > 0) return@setOnClickListener
            childFragmentManager.commit {
                setReorderingAllowed(true)
                replace(R.id.lesson0306_page_container, PageFragment.newInstance("B"))
                addToBackStack(null)
            }
        }
        view.findViewById<Button>(R.id.lesson0306_back).setOnClickListener {
            childFragmentManager.popBackStack()
        }
    }
}
// endregion
