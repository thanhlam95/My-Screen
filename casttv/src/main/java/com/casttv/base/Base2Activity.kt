package com.casttv.base

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.casttv.local.PreferenceHelper
import com.casttv.utils.Constants
import com.casttv.utils.NetworkConnectivity
import com.casttv.utils.Utils
import java.util.*
import javax.inject.Inject

abstract class Base2Activity < DB : ViewDataBinding>(@LayoutRes val layout: Int )  : AppCompatActivity(),
    ActivityView {
    val binding by lazy {
        DataBindingUtil.setContentView(this, layout) as DB
    }

    open fun observeViewModel(){}
    protected abstract fun initView()
    @Inject
    lateinit var networkConnectivity: NetworkConnectivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding
        initView()
        observeViewModel()
        setupStatusBar()
        updateLanguage(this)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        updateLanguage(this)
    }

    override fun onResume() {
        super.onResume()
        Utils.hideSystemNavigationDependRemote(this.window, this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        Utils.hideSystemNavigationDependRemote(this.window, this)
    }

    fun isNetworkConnecting(): Boolean {
        return networkConnectivity.isConnected()
    }

    fun updateLanguage(context: Context) {
        val sharedPreferences = getSharedPreferences(Constants.SHARE_PREFERENCE_NAME, Context.MODE_PRIVATE)
        val languageCode = sharedPreferences.getString(PreferenceHelper.CURRENT_LANGUAGE_CODE, "") ?: ""
        if (languageCode.isNotEmpty()) {
            val config = Configuration()
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            config.locale = locale
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }
    }

    private fun setupStatusBar() {
        window?.decorView?.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        }
        window.statusBarColor = Color.TRANSPARENT
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> finish()
        }
        return super.onOptionsItemSelected(item)
    }

    fun isPermissionGranted() : Boolean {
        return if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            Environment.isExternalStorageManager()
        } else {
            val readStorage = ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            val writeStorage = ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            readStorage == PackageManager.PERMISSION_GRANTED && writeStorage == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun requestPermission() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
                startActivityForResult(intent, Constants.REQUEST_PERMISSION_CODE)
            } catch (e: Exception) {
                val intent = Intent()
                intent.action = Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                startActivityForResult(intent, Constants.REQUEST_PERMISSION_CODE)
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                Constants.REQUEST_PERMISSION_CODE)
        }
    }

    override fun showToast(message: Int, isLong: Boolean) {
        showToast(getString(message), isLong)
    }

    override fun showToast(message: String, isLong: Boolean) {
        Toast.makeText(this, message, if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT)
    }

    override fun addFragment(container: Int, fragment: Fragment, tag: String, bundle: Bundle) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.add(container, fragment::class.java , bundle, tag)
        transaction.commit()
    }

    override fun findFragmentByTag(tag: String): Fragment? {
        return supportFragmentManager.findFragmentByTag(tag)
    }

    override fun goToActivity(
        activityOld: Activity,
        intent: Intent,
        isFinish: Boolean,
        typeAnimationHorizontal: Boolean
    ) {
        startActivity(intent).apply {
            if (typeAnimationHorizontal) {
                overridePendingSlideFromLeftToRight()
            }
            if (isFinish) {
                activityOld.finish()
            }
        }
    }

    override fun overridePendingSlideFromLeftToRight() {

    }

    override fun overridePendingSlideFromRightToLeft() {

    }

    override fun hideSoftKeyBoard(view: View?) {
        val inputMethodManager = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view?.windowToken, 0)
        view?.clearFocus()
    }

    override fun hideSoftKeyBoard() {
        hideSoftKeyBoard(currentFocus)
    }

    override fun showAlertPopup(
        title: String,
        message: String,
        positiveButton: String,
        negativeButton: String,
        positiveCallback: () -> Unit,
        negativeCallback: () -> Unit
    ) {

    }

    override fun showAlertPopup(
        title: Int,
        message: Int,
        positiveButton: Int,
        negativeButton: Int,
        positiveCallback: () -> Unit,
        negativeCallback: () -> Unit
    ) {

    }

    override fun showInputPopup(
        title: String?,
        inputHint: String?,
        prefix: String?,
        positiveButton: String,
        negativeButton: String,
        positiveCallback: () -> Unit,
        negativeCallback: () -> Unit
    ) {

    }

    override fun showInputPopup(
        title: Int?,
        inputHint: Int?,
        prefix: Int?,
        positiveButton: Int,
        negativeButton: Int,
        positiveCallback: () -> Unit,
        negativeCallback: () -> Unit
    ) {

    }
}
