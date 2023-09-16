package com.casttv.base

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.ViewModelProviders
import com.apero.remotecontroller.App
import com.apero.remotecontroller.R
import com.casttv.scheduler.ISchedulerProvider
import com.connectsdk.discovery.DiscoveryManager

import com.casttv.DataManager
import com.casttv.utils.Constants
import com.apero.remotecontroller.utils.Utils
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import javax.inject.Inject

abstract class BaseActivityV2<VM : BaseViewModel, DB : ViewDataBinding> :
    AppCompatActivity(), Navigators {

    @Inject
    lateinit var factory: ViewModelFactory

    @Inject
    lateinit var dataManager: DataManager

    @Inject
    lateinit var schedulerProvider: ISchedulerProvider


    fun inject(
        factory: ViewModelFactory,
        dataManager: DataManager,
        schedulerProvider: ISchedulerProvider
    ) {
        this.factory = factory
        this.dataManager = dataManager
        this.schedulerProvider = schedulerProvider
    }

    private val mDisposable: CompositeDisposable by lazy {
        CompositeDisposable()
    }

    private lateinit var discoveryManager: DiscoveryManager

    abstract fun createViewModel(): Class<VM>
    abstract fun getContentView(): Int
    abstract fun initView()
    abstract fun bindViewModel()

    lateinit var mViewModel: VM
    lateinit var mDataBinding: DB

    private val mProgressDialog: ProgressDialog by lazy {
        ProgressDialog(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as? App)?.requestInjectV2(this)
        val sharedPreferences = getSharedPreferences("MY_PRE", Context.MODE_PRIVATE)
        val isoLanguage = sharedPreferences.getString("KEY_LANGUAGE", "en")
        Constants.setLanguage(this, isoLanguage.toString())
        super.onCreate(savedInstanceState)
        mDataBinding = DataBindingUtil.setContentView(this, getContentView())
        mViewModel = ViewModelProviders.of(this, factory).get(createViewModel())
        mDataBinding.setVariable(BR.viewModel, mViewModel)
        initView()
        bindViewModel()
        DiscoveryManager.getInstance().registerDefaultDeviceTypes()
        DiscoveryManager.getInstance().pairingLevel = DiscoveryManager.PairingLevel.ON
        DiscoveryManager.getInstance().start()
    }

    override fun onResume() {
        super.onResume()
        Utils.hideSystemNavigationDependRemote(this.window, this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        Utils.hideSystemNavigationDependRemote(this.window, this)
    }

    private fun trackingProgress() {
        mViewModel.progressBar
        mViewModel.progressBar
            .subscribeOn(schedulerProvider.io)
            .observeOn(schedulerProvider.ui)
            .subscribe {
                if (it) {
                    showLoading()
                } else {
                    hideLoading()
                }
            }.addDisposable()
    }

    private fun showLoading() {
        if (!mProgressDialog.isShowing && !isFinishing) {
            mProgressDialog.show()
        }
    }

    private fun hideLoading() {
        if (mProgressDialog.isShowing && !isFinishing) {
            mProgressDialog.dismiss()
        }
    }

    override fun showActivity(activity: Class<*>, bundle: Bundle?) {
        val intent = Intent(this, activity)
        intent.putExtras(bundle ?: Bundle())
        startActivity(intent)
    }

    override fun fragmentRequestInject(fragment: BaseFragment<*, *>) {
        fragment.inject(factory, schedulerProvider, dataManager)
    }

    private fun Disposable.addDisposable() {
        mDisposable.add(this)
    }

    class ProgressDialog constructor(context: Context) : Dialog(context) {
        init {
            setCancelable(false)
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(R.layout.progress_circle)
            val window = window
            if (window != null) {
                getWindow()!!.setBackgroundDrawableResource(android.R.color.transparent)
            }
        }
    }
}