package com.ltl.myscreen.ui.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.viewpager.widget.ViewPager
import com.ads.control.ads.AperoAd
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityTutorialBinding
import com.ltl.myscreen.ui.adapter.PaperAdapter
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.ui.fragment.TutorialFragment
import com.ltl.myscreen.utils.Util

class TutorialActivity : BaseActivity<ActivityTutorialBinding>(R.layout.activity_tutorial) {

    lateinit var fragment1: TutorialFragment
    lateinit var fragment2: TutorialFragment
    lateinit var fragment3: TutorialFragment
    var pagerAdapter: PaperAdapter? = null
    var pos = 0
    var firstStart = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firstStart = intent.getBooleanExtra("firstStart", false)
        fragment1 = TutorialFragment.newInstance(1)
        fragment2 = TutorialFragment.newInstance(2)
        fragment3 = TutorialFragment.newInstance(3)

        binding.ivBack.setOnClickListener {
            handleBack()
        }
        pagerAdapter = PaperAdapter(supportFragmentManager)
        pagerAdapter!!.addTab(fragment1, "")
        pagerAdapter!!.addTab(fragment2, "")
        pagerAdapter!!.addTab(fragment3, "")
        binding.vpTutorial.adapter = pagerAdapter
        binding.vpTutorial.offscreenPageLimit = 3
        binding.circleIndicator.setViewPager(binding.vpTutorial)
        binding.vpTutorial.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {

            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {

            }

            override fun onPageSelected(position: Int) {
                pos = position

                when (position) {
                    0 -> {
                        binding.btnPreviousTutorial.visibility = View.GONE
                    }
                    1 -> {
                        binding.btnPreviousTutorial.visibility = View.VISIBLE
                        binding.btnNextTutorial.visibility = View.VISIBLE
                        binding.imgSelectTv.visibility = View.GONE
                    }
                    else -> {
                        binding.btnNextTutorial.visibility = View.GONE
                        binding.imgSelectTv.visibility = View.VISIBLE
                    }
                }
            }
        })

        binding.btnNextTutorial.setOnClickListener {
//            Log.e("btnNextTutorial", "" + pos + "/" + Admod.getInstance().interstialIsLoaded())
            binding.vpTutorial.currentItem = pos + 1
        }
        binding.btnPreviousTutorial.setOnClickListener {
//            Log.e("btnNextTutorial", "" + pos + "/" + Admod.getInstance().interstialIsLoaded())
            if (pos > 0)
                binding.vpTutorial.currentItem = pos - 1
        }

        binding.imgSelectTv.setOnClickListener {
            handleBack()
        }

/*
        AperoAd.getInstance().loadBanner(this, BuildConfig.ad_banner_id)
*/
    }

    override fun onBackPressed() {
        handleBack()
    }

    private fun handleBack(){
        if (firstStart) {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra(Util.KEY_SHOULD_SHOW_ON_BOARDING, true)
            startActivity(intent)
            finish()
        } else {
            super.onBackPressed()
        }
    }

    companion object {
        fun start(context: Context, firstStart: Boolean) {
            val intent = Intent(context, TutorialActivity::class.java)
            intent.putExtra("firstStart", firstStart)
            context.startActivity(intent)
        }
    }
}