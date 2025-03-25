package com.ltl.myscreen.ui.activity

import android.os.Bundle
import android.util.Log
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityListVideoBinding
import com.ltl.myscreen.model.Video
import com.ltl.myscreen.ui.adapter.SavedVideoAdapter
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.ui.listener.SavedViewAdapterListener
import com.ltl.myscreen.ui.viewmodel.VideoViewModel
import com.ltl.myscreen.utils.CommonUtils
import com.ltl.myscreen.utils.observe

class ListVideoActivity : BaseActivity<ActivityListVideoBinding>(R.layout.activity_list_video),
    SavedViewAdapterListener {
    private val viewModel = VideoViewModel()
    lateinit var videoAdapter: SavedVideoAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        loadAdsInter()
        videoAdapter = SavedVideoAdapter(this, this)
        binding.rvVideo.adapter = videoAdapter
        observe(viewModel.listVideoLiveData) { videoList ->
            Log.e("TAG", "onCreate: ${videoList.size}")
            videoAdapter.videoList = videoList
            videoAdapter.notifyDataSetChanged()
        }
        viewModel.queryAllSavedRecordVideo(this)
        binding.include.ivBack.setOnClickListener { finish() }
        binding.include.tvTitle.text = getString(R.string.list_video)
        loadAdsNative()
    }
    private fun loadAdsNative(){
        binding.nativeView.loadAndShowNative(this, BuildConfig.ads_native_list_video, R.layout.custom_view_native_home)

//        AperoAd.getInstance()
//            .loadNativeAd(this, BuildConfig.ads_native_list_video, R.layout.custom_view_native_home)

    }

    override fun onStart() {
        super.onStart()
//        loadAdsInter()
    }

    private fun loadAdsInter(){
//        if (App.getInstance()
//                .getStorageCommon().tutorialInterstitialViewFile == null || App.getInstance()
//                .getStorageCommon().tutorialInterstitialViewFile.isNotReady
//        )
//            AperoAd.getInstance()
//                .getInterstitialAds(this, BuildConfig.ads_inter_view_video, object :
//                    AperoAdCallback() {
//                    override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
//                        super.onInterstitialLoad(interstitialAd)
//                        App.getInstance().getStorageCommon().tutorialInterstitialViewFile =
//                            interstitialAd
//                    }
//                })
    }

    override fun onVideoClicked(model: Video, pos: Int) {
        loadAdsNative()
//        AperoAd.getInstance().forceShowInterstitial(
//            this,
//            App.getInstance().getStorageCommon().tutorialInterstitialViewFile,
//            object : AperoAdCallback() {
//                override fun onNextAction() {
//                    super.onNextAction()
                    VideoViewActivity.startView(
                        this@ListVideoActivity,
                        model.path!!,
                        model.fileName!!,
                        CommonUtils.instance!!.durationFormat(model.duration)
                    )
//                }
//            })
    }
}