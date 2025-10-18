package com.example.insaathesaplayici

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val aboutButton = view.findViewById<LinearLayout>(R.id.aboutAppLayout)
        aboutButton.setOnClickListener {
            showAboutBottomSheet()
        }
    }

    private fun showAboutBottomSheet() {
        val bottomSheetView = layoutInflater.inflate(R.layout.activity_about, null)
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        bottomSheetDialog.setContentView(bottomSheetView)

        val closeButton = bottomSheetView.findViewById<TextView>(R.id.buttonClose)
        closeButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()


    }


}
