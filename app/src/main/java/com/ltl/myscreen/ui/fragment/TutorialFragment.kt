package com.ltl.myscreen.ui.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.ads.control.admob.Admob
import com.ads.control.billing.AppPurchase
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.FragmentTutorial1Binding
import com.ltl.myscreen.ui.activity.TutorialActivity

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class TutorialFragment : Fragment() {
    private var param1: Int = 0
    lateinit var shimmer_container_native: ShimmerFrameLayout
    lateinit var fl_adplaceholder: FrameLayout
    lateinit var btnNext: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getInt(ARG_PARAM1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        if (param1 == 1) {
            return inflater.inflate(R.layout.fragment_tutorial_1, container, false)
        }

        if (param1 == 2) {
            return inflater.inflate(R.layout.fragment_tutorial_2, container, false)
        }
        return inflater.inflate(R.layout.fragment_tutorial_3, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        shimmer_container_native = view.findViewById(R.id.shimmer_container_native)
        fl_adplaceholder = view.findViewById(R.id.fl_adplaceholder)
        btnNext = view.findViewById(R.id.btnNext)
        isViewCreated = true
        initView()
        if (AppPurchase.getInstance().isPurchased(requireContext())) {
            removeNativeAds()
        }
        if (nativeLoaded) {
            if (native != null)
                addNativeAds(native)
            else
                removeNativeAds()
        }

    }

    private fun initView() {
        btnNext.setOnClickListener {
            if (param1 == 1) {
                (activity as TutorialActivity).actionNext()
            } else if (param1 == 2) {
                (activity as TutorialActivity).actionNext()
            } else {
                (activity as TutorialActivity).actionStart()
            }
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: Int) =
            TutorialFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_PARAM1, param1)
                }
            }
    }

    var nativeLoaded = false
    var isViewCreated = false
    var native: NativeAd? = null
    fun onNativeAdLoaded(native: NativeAd) {
        nativeLoaded = true
        if (isViewCreated) {
            addNativeAds(native)
        } else {
            this.native = native
        }
    }

    fun onNativeAdFailed() {
        nativeLoaded = true
        if (isViewCreated) {
            removeNativeAds()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        isViewCreated = false
    }

    private fun addNativeAds(native: NativeAd?) {
        shimmer_container_native.stopShimmer()
        shimmer_container_native.visibility = View.GONE
        fl_adplaceholder.visibility = View.VISIBLE
        val adView = LayoutInflater.from(context)
            .inflate(R.layout.custom_native_ads_new_ui, null) as NativeAdView

        Admob.getInstance().populateUnifiedNativeAdView(
            native, adView
        )
        fl_adplaceholder.removeAllViews()
        fl_adplaceholder.addView(adView)
    }

    private fun removeNativeAds() {
        shimmer_container_native.stopShimmer()
        shimmer_container_native.visibility = View.GONE
        fl_adplaceholder.visibility = View.GONE
    }
}