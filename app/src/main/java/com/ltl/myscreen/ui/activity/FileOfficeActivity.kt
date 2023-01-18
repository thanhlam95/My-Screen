package com.ltl.myscreen.ui.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.funtion.AdCallback
import com.apero.androidreader.constant.MainConstant
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityFileOfficeBinding
import com.ltl.myscreen.model.FilePdf
import com.ltl.myscreen.ui.activity.docreader.DocReaderActivity
import com.ltl.myscreen.ui.activity.docreader.ReadAllDocActivity
import com.ltl.myscreen.ui.adapter.AllFileListAdapter
import com.ltl.myscreen.ui.adapter.OnActionCallback
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.ui.viewmodel.FileViewModel
import com.ltl.myscreen.ui.viewmodel.LoadFilesViewModel

class FileOfficeActivity : BaseActivity<ActivityFileOfficeBinding>(R.layout.activity_file_office),
    OnActionCallback {

    companion object{
        fun start(context: Context, type:Int){
            val intent = Intent(context,FileOfficeActivity::class.java)
            intent.putExtra("type",type)
            context.startActivity(intent)
        }
    }

    lateinit var adapter: AllFileListAdapter

    val viewModel = LoadFilesViewModel()
    private var type = 1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        initData()
        loadAdsNative()
        loadAdsInter()
    }

    private fun initData() {
        type = intent.getIntExtra("type",1)
        viewModel.allFileListLiveData.observe(this, Observer {
            adapter.setDataFiles(it)
        })
        viewModel.loadAllPdfFiles(this, type)
    }

    private fun initView() {
        binding.include.ivBack.setOnClickListener { finish() }
        binding.include.tvTitle.text = getString(R.string.all_file)
        adapter = AllFileListAdapter(this)
        adapter.setCallback(this)
        binding.rvAllFile.layoutManager = LinearLayoutManager(this)
        binding.rvAllFile.adapter = adapter


    }

    private fun loadAdsNative() {
        AperoAd.getInstance()
            .loadNativeAd(this, BuildConfig.ads_native_office, R.layout.custom_view_native_home)
    }

    override fun callback(key: String?, data: Any?) {
        val filePdf = data as FilePdf
        openFile(filePdf)

    }

    override fun onStart() {
        super.onStart()
    }

    private fun loadAdsInter() {
        if (App.getInstance()
                .getStorageCommon().interstitialViewOffice == null || App.getInstance()
                .getStorageCommon().interstitialViewOffice.isNotReady
        )
            AperoAd.getInstance()
                .getInterstitialAds(this, BuildConfig.ads_inter_view_office, object :
                    AperoAdCallback() {
                    override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
                        super.onInterstitialLoad(interstitialAd)
                        App.getInstance().getStorageCommon().interstitialViewOffice =
                            interstitialAd
                    }
                })
    }

    private fun openFile(filePdf: FilePdf) {

        AperoAd.getInstance().forceShowInterstitial(
            this,
            App.getInstance().getStorageCommon().interstitialViewOffice,
            object : AperoAdCallback() {
                override fun onNextAction() {
                    super.onNextAction()

                    if (filePdf.path.endsWith(".pdf") || filePdf.path.endsWith(".pdf") || filePdf.fileUri.path!!.endsWith(".pdf")) {
                        PdfViewActivity.start(this@FileOfficeActivity, filePdf.path)
                        return
                    }
                    val i = Intent(this@FileOfficeActivity, ReadAllDocActivity::class.java)
                    i.putExtra(MainConstant.INTENT_FILED_FILE_URI, filePdf.fileUri)
                    i.putExtra(MainConstant.INTENT_FILED_FILE_PATH, filePdf.path)
                    i.putExtra(MainConstant.INTENT_FILED_FILE_NAME, filePdf.name)
                    startActivity(i)
                }
            },true)
    }
}