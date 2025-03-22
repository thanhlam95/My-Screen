package com.module.language

import android.app.Dialog
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.app.language.R
import com.app.language.databinding.ActivityLanguageBinding
import com.facebook.shimmer.ShimmerFrameLayout
import com.module.language.ConfigKey.DARK_MODE
import com.module.language.ConfigKey.LIGHT_MODE
import com.module.language.LanguageSetup.Companion.isShowNativeLFOSelect
import com.sdk.ads.adformat.AdsNative

class LanguageSecondActivity : AppCompatActivity(),
    LanguageListener {
    private lateinit var binding: ActivityLanguageBinding
    private var languageAdapter: LanguageAdapter? = null
    private var languages = mutableListOf<Language>()
    private var languagesLimitItem = mutableListOf<Language>()
    private var languageCode = "en"
    private var backwardDialog: Dialog? = null
    private val nativeAdHelper by lazy {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (LanguageSetup.screenMode == LIGHT_MODE) {
            setTheme(R.style.LightTheme)
        } else if (LanguageSetup.screenMode == DARK_MODE) {
            setTheme(R.style.DarkTheme)
        }
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageBinding.inflate(LayoutInflater.from(this))
        setContentView(binding.root)
        languageCode = intent.getStringExtra("language").toString()
        binding.ctlParent.setBackgroundColor(
            ContextCompat.getColor(
                this,
                LanguageSetup.backgroundColor
            )
        )
        if (LanguageSetup.isCenterTitle) {
            val titleConstrainSet = ConstraintSet()
            titleConstrainSet.clone(binding.ctlToolbar)
            titleConstrainSet.connect(
                R.id.txtTitleLanguage,
                ConstraintSet.START,
                R.id.ctlToolbar,
                ConstraintSet.START
            )
            titleConstrainSet.connect(
                R.id.txtTitleLanguage,
                ConstraintSet.END,
                R.id.ctlToolbar,
                ConstraintSet.END
            )
            titleConstrainSet.connect(
                R.id.txtTitleLanguage,
                ConstraintSet.TOP,
                R.id.ctlToolbar,
                ConstraintSet.TOP
            )
            titleConstrainSet.connect(
                R.id.txtTitleLanguage,
                ConstraintSet.BOTTOM,
                R.id.ctlToolbar,
                ConstraintSet.BOTTOM
            )
            titleConstrainSet.applyTo(binding.ctlToolbar)
        }
        if (LanguageSetup.statusBarColor != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = ContextCompat.getColor(this, LanguageSetup.statusBarColor!!)
        }
        binding.ctlToolbar.background = ContextCompat.getDrawable(this, LanguageSetup.bgToolbar)
        binding.txtTitleLanguage.text = LanguageSetup.titleLanguage
        binding.txtTitleLanguage.setTextColor(
            ResourcesCompat.getColor(
                resources,
                LanguageSetup.colorTitle,
                null
            )
        )
        if (LanguageSetup.isShowNative) {
            showAdsNativeLanguage()
        } else {
            binding.layoutAdNative.visibility = View.GONE
        }
        if (LanguageSetup.isShowButtonDone)
            binding.imgDone.visibility = View.VISIBLE
        else
            binding.imgDone.visibility = View.GONE

        if (LanguageSetup.isShowButtonBack)
            binding.imgBack.visibility = View.VISIBLE
        else
            binding.imgBack.visibility = View.GONE

        setupList(LanguageSetup.isFromSplash)

        binding.imgBack.setImageResource(LanguageSetup.iconButtonBack)
        binding.imgDone.setOnClickListener {
            onDone(true)
        }
        binding.imgBack.setOnClickListener {
            dialogConfirmChangeLanguage(LanguageSetup.layoutDialogConfirmChangeLanguage)
        }
        binding.txtTitleLanguage.setTextSize(
            TypedValue.COMPLEX_UNIT_SP,
            LanguageSetup.getSizeTitleLanguage()
        )
    }

    override fun onResume() {
        super.onResume()
        hideSystemNavigationBar()
    }

    /*public static String convertByteToMB(long size) {
        DecimalFormat df = new DecimalFormat("0.00");
        float sizeKb = 1024.0f;
        float sizeMb = sizeKb * sizeKb;
        float sizeGb = sizeMb * sizeKb;
        float sizeTerra = sizeGb * sizeKb;
        if (size < sizeMb) {
            return df.format(Double.valueOf(size / sizeKb)) + " KB";
        } else if (size < sizeGb) {
            return df.format(Double.valueOf(size / sizeMb)) + " MB";
        } else if (size < sizeTerra) {
            return df.format(Double.valueOf(size / sizeGb)) + " GB";
        } else
            return "";
    }*/

    private fun onDone(isUserSelect: Boolean) {
        val intent = Intent()
        intent.putExtra("language", languageCode)
        intent.putExtra("isUserSelect", isUserSelect)
        setResult(RESULT_OK, intent)
        backwardDialog?.dismiss()
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        onDone(false)
    }

    private fun setupList(isFromSplash: Boolean) {
        languages = LanguageSetup.languagesLimitItem

        //fix list empty set list default
        if (languages.size == 0) {
            languages.add(Language("fr", getString(R.string.language_french), getString(R.string.language_french_original), R.drawable.ic_language_fr, true))
            languages.add(Language("en", getString(R.string.language_english),getString(R.string.language_english_original), R.drawable.ic_language_en, false))
            languages.add(Language("hi",  getString(R.string.language_hindi), getString(R.string.language_hindi_original), R.drawable.ic_language_hi, false))
            languages.add(Language("phi",  getString(R.string.language_filipina), getString(R.string.language_filipina_original), R.drawable.ic_language_phi, false))
            languages.add(Language("de", getString(R.string.language_german),getString(R.string.language_german_original), R.drawable.ic_language_ger, false))
            languages.add(Language("es", getString(R.string.language_spanish),getString(R.string.language_spanish_original), R.drawable.ic_language_es, false))
            languages.add(Language("ko", getString(R.string.language_korean),getString(R.string.language_korean_original), R.drawable.ic_language_ko, false))
            languages.add(Language("ja", getString(R.string.language_japan), getString(R.string.language_japan_original), R.drawable.ic_language_ja, false))
            languages.add(Language("in", getString(R.string.language_indo), getString(R.string.language_indo_original), R.drawable.ic_language_indo, false))
            languages.add(Language("ml", getString(R.string.language_malaysia),getString(R.string.language_malaysia_original), R.drawable.ic_language_ma, false))
            LanguageSetup.languagesLimitItem = languages
        }
        if (LanguageSetup.countLimit > languages.size) {
            LanguageSetup.countLimit = languages.size
        }
        for (i in 0 until LanguageSetup.countLimit) {
            languagesLimitItem.add(languages[i])
            if (languages[i].code == languageCode) {
                languages[i].isChoose = true
            }
        }
        setupAdapter()
    }

    private fun setupAdapter() {
        languageAdapter =
            LanguageAdapter(this, languagesLimitItem, this)
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.adapter = languageAdapter
    }

    override fun onLanguageSelected(language: String, isUserSelect: Boolean) {
        if (LanguageSetup.isShowButtonDone)
            binding.imgDone.visibility = View.VISIBLE
        languageCode = language
    }

    private fun doToPixel(dp: Float): Int {

        val r: Resources = resources
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            r.displayMetrics
        ).toInt()
    }

    private fun hideSystemNavigationBar() {
        if (LanguageSetup.isHideNavigationBar) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                run {
                    val windowInsetController =
                        ViewCompat.getWindowInsetsController(window.decorView)
                    if (windowInsetController != null) {
                        windowInsetController.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        windowInsetController.hide(WindowInsetsCompat.Type.navigationBars())
                        if (window.decorView.rootWindowInsets != null) {
                            window.decorView.rootWindowInsets.getInsetsIgnoringVisibility(
                                WindowInsetsCompat.Type.navigationBars()
                            )
                        }
                        window.setDecorFitsSystemWindows(true)
                    }
                }
            } else {
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }
        }
    }

    private fun dialogConfirmChangeLanguage(layout: Int) {
        Dialog(this).also { dialog ->
            dialog.setContentView(layout)
            val txtConfirm = dialog.findViewById<TextView>(R.id.txtConfirm)
            val txtCancel = dialog.findViewById<TextView>(R.id.txtCancel)
            txtConfirm.setOnClickListener {
                onDone(true)
            }
            txtCancel.setOnClickListener {
                onDone(false)
            }
            val w = resources.displayMetrics.widthPixels * 0.8
            val h = ViewGroup.LayoutParams.WRAP_CONTENT
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog.window?.setLayout(w.toInt(), h)
            dialog.show()
            backwardDialog = dialog
        }
    }

    private fun showAdsNativeLanguage() {
        LanguageSetup.nativeAdsLanguageSelect.observe(this) {
            AdsNative.showAdNative(this,binding.layoutLoading.shimmerContainerNative,binding.layoutAdNative,it,R.layout.custom_native_ads_language_first)

        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        hideSystemNavigationBar()
    }
}
