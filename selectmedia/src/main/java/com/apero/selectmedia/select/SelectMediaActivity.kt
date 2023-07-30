package com.apero.selectmedia.select

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.SimpleItemAnimator
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.billing.AppPurchase
import com.apero.common.entities.mergedata.ProjectDataEntity
import com.apero.common.utils.*
import com.apero.selectmedia.BuildConfig
import com.apero.selectmedia.R
import com.apero.selectmedia.adapter.FolderAdapter
import com.apero.selectmedia.adapter.MediaAdapter
import com.apero.selectmedia.adapter.SelectedMediaAdapter
import com.apero.selectmedia.databinding.ActivitySelectMediaBinding
import com.apero.selectmedia.model.StorageMedia
import com.apero.selectmedia.replace.TrimReplaceActivity
import com.apero.selectmedia.utils.*
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson

class SelectMediaActivity : AppCompatActivity() {
    private val TAG = "SelectMediaActivity"
    private lateinit var binding: ActivitySelectMediaBinding
    private lateinit var viewModel: SelectMediaViewModel
    private lateinit var mediaAdapter: MediaAdapter
    private lateinit var selectedMediaAdapter: SelectedMediaAdapter
    private val folderAdapter = FolderAdapter()

    private var listDurationTemplate = arrayListOf<Long>()
    private var projectDataEntity: ProjectDataEntity? = null
    private var actionType: Int = ActionType.SELECT_MULTIPLE
    private var isCreateNewProject: Boolean = true

    companion object {
        private const val MAX_SELECT_MEDIA_NUMBER = 50

        fun startViewActivity(
            context: Context,
            actionType: Int
        ) {
            val intent = Intent(context, SelectMediaActivity::class.java)
            intent.putExtra(MediaConstants.SELECT_TYPE_KEY, actionType)
            context.startActivity(intent)
        }

        fun startActivity(
            context: Context,
            actionType: Int,
            requiredDuration: Float,
            lastSelectedMedia: MutableSet<String>,
            launcher: ActivityResultLauncher<Intent>
        ) {
            val intent = Intent(context, SelectMediaActivity::class.java)
            intent.putExtra(MediaConstants.SELECT_TYPE_KEY, actionType)
            intent.putExtra(MediaConstants.REQUIRED_DURATION_KEY, requiredDuration)
            intent.putExtra(MediaConstants.MEDIA_DATA_KEY, Gson().toJson(lastSelectedMedia))
            launcher.launch(intent)
        }

        fun startActivityForInputTemplate(
            context: Context,
            projectDataEntity: ProjectDataEntity?,
            launcher: ActivityResultLauncher<Intent>
        ) {
            val intent = Intent(context, SelectMediaActivity::class.java)
            intent.putExtra(MediaConstants.SELECT_TYPE_KEY, ActionType.SELECT_TEMPLATE)
            intent.putExtra(MediaConstants.PROJECT_DATA_KEY, Gson().toJson(projectDataEntity))
            launcher.launch(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageUtils.loadLocale(this)
        binding = ActivitySelectMediaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        actionType = intent.getIntExtra(MediaConstants.SELECT_TYPE_KEY, ActionType.SELECT_MULTIPLE)
        initAdapter()
        initActionType()
        initEventView()
        initViewModel()

        //load ads
        if (isCreateNewProject) {
            Log.d(TAG, "onCreate: isCreateNewProject = $isCreateNewProject")
//            AdsUtils.loadInterSelectAd(this, BuildConfig.inter_select)
        }

        if (NetworkUtil.isConnectionAvailable(this) &&
            !AppPurchase.getInstance().isPurchased
        ) {
            binding.nativeSelect.setLayoutCustomNativeAd(com.apero.common.R.layout.native_ad_small_dark)
            binding.nativeSelect.loadNativeAd(this,
                BuildConfig.native_select,
                object : AperoAdCallback() {
                    override fun onAdFailedToLoad(adError: ApAdError?) {
                        super.onAdFailedToLoad(adError)
                        binding.nativeSelect.visibility = View.GONE
                    }
                })
        } else {
            binding.nativeSelect.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.reloadMediaFolder(this)
    }

    private fun initEventView() {
/*        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> updateMediaList(MediaType.VIDEO)
                    1 -> updateMediaList(MediaType.IMAGE)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })*/
        (binding.rvMedia.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        (binding.rvFolder.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        (binding.rvSelected.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false

        binding.tvFolder.setOnClickListener {
            val isShowing = binding.rvFolder.visibility == View.VISIBLE
            showFolderList(!isShowing)
        }
        binding.ivClose.setOnClickListener {
            val isShowing = binding.rvFolder.visibility == View.VISIBLE
            if (isShowing) {
                showFolderList(false)
            } else {
                finish()
            }
        }

        binding.btnApply.setOnClickListener {
            if (isCreateNewProject && AdsUtils.interSelect != null && AdsUtils.interSelect!!.isReady) {
                AperoAd.getInstance().forceShowInterstitial(
                    this, AdsUtils.interSelect, object : AperoAdCallback() {
                        override fun onNextAction() {
                            super.onNextAction()
                            onApplySelectedMedia()
                            AdsUtils.interSelect = null
                        }
                    }, false
                )
            } else {
                onApplySelectedMedia()
            }
        }

/*        binding.btnExtract.setOnClickListener {
            binding.tvLoading.text = getString(R.string.extract_waiting)
            binding.loading.visibility = View.VISIBLE
            mediaAdapter.videoSelected?.let {
                viewModel.extractAudioFromVideo(this, it.path) { audioPath ->
                    if (audioPath == null) {
                        binding.loading.visibility = View.GONE
                        ToastUtils.show(this, R.string.notice_extract_audio)
                    } else {
                        setResult(Activity.RESULT_OK, Intent().apply {
                            putExtra(MediaConstants.AUDIO_PATH_KEY, audioPath)
                            putExtra(MediaConstants.AUDIO_DURATION_KEY, it.duration)
                        })
                        finish()
                    }
                }
            }
        }*/

        binding.clSelected.post {
            binding.rvMedia.setPadding(0, 0, 0, binding.clSelected.height)
        }
        setEnableButtonApply(false)
    }

    private fun initActionType() {
        when (actionType) {
            ActionType.SELECT_MULTIPLE -> {
                mediaAdapter.lastSelectedMediaPath = MediaUtils.getMediaPathFromIntent(intent)
                isCreateNewProject = mediaAdapter.lastSelectedMediaPath.isEmpty()
            }
            ActionType.SELECT_SINGLE_AND_REPLACE -> {
                binding.clSelected.visibility = View.GONE
                mediaAdapter.requiredDuration =
                    intent.getFloatExtra(MediaConstants.REQUIRED_DURATION_KEY, 0f)
                mediaAdapter.lastSelectedMediaPath = MediaUtils.getMediaPathFromIntent(intent)
            }
            ActionType.EXTRACT_AUDIO_FROM_VIDEO -> {
                folderAdapter.isExtractAudio = true
                binding.clSelected.visibility = View.GONE
                binding.tabLayout.visibility = View.GONE
                binding.btnExtract.visibility = View.VISIBLE
            }
            ActionType.SELECT_TEMPLATE -> {
                projectDataEntity = MediaUtils.getProjectDataFromIntent(intent)
                projectDataEntity?.listAssetEntity?.forEach {
                    if (!it.needTemplateSource) {
                        listDurationTemplate.add(it.timeLineDuration)
                    }
                }
                binding.tvTotalClips.text =
                    getString(R.string.select_value_clips, listDurationTemplate.size)
                binding.tvTotalClips.visibility = View.VISIBLE
                if (listDurationTemplate.isNotEmpty()) {
                    mediaAdapter.requiredDuration = listDurationTemplate[0].toFloat()
                }
                selectedMediaAdapter.setInputData(listDurationTemplate)
                selectedMediaAdapter.addChildClickViewIds(R.id.ivRemoveMedia)
            }
            ActionType.SELECT_SINGLE_AND_OVERLAY -> {
                //binding.clSelected.visibility = View.GONE

                mediaAdapter.lastSelectedMediaPath = MediaUtils.getMediaPathFromIntent(intent)
            }
        }
    }

    private fun initAdapter() {
        mediaAdapter = MediaAdapter(actionType)
        setEmptyViewForAdapter(MediaType.VIDEO)
        selectedMediaAdapter = SelectedMediaAdapter(actionType)
        binding.rvMedia.adapter = mediaAdapter.apply {

            setOnItemClickListener { _, _, position ->
                val item = getItem(position)
                PreviewMediaDialogFragment(
                    position,
                    ArrayList(data),
                    if (actionType == ActionType.SELECT_MULTIPLE) {
                        ArrayList(selectedMediaAdapter.data)
                    } else {
                        mediaAdapter.videoSelected?.let { mutableListOf(it) }
                            ?: mutableListOf()
                    },
                    actionType
                ) { pos, media ->
                    onSelectMedia(media, pos)
                }.show(supportFragmentManager, null)
                /*when (actionType) {
                    ActionType.SELECT_MULTIPLE, ActionType.EXTRACT_AUDIO_FROM_VIDEO -> {
                        PreviewMediaDialogFragment(
                            position,
                            ArrayList(data),
                            if (actionType == ActionType.SELECT_MULTIPLE) {
                                ArrayList(selectedMediaAdapter.data)
                            } else {
                                mediaAdapter.videoSelected?.let { mutableListOf(it) }
                                    ?: mutableListOf()
                            },
                            actionType
                        ) { pos, media ->
                            onSelectMedia(media, pos)
                        }.show(supportFragmentManager, null)
                    }
                    ActionType.SELECT_SINGLE_AND_REPLACE -> {
                        if (MediaUtils.checkVideoLongerDuration(item, requiredDuration)) {
                            if (item.type == MediaType.VIDEO) {
                                TrimReplaceActivity.startActivity(
                                    this@SelectMediaActivity, item, requiredDuration, getContent
                                )
                            } else {
                                item.endTrim = requiredDuration.toLong()
                        *//*        viewModel.updateListMedia(
                                    this@SelectMediaActivity,
                                    mutableListOf(item)
                                )*//*
                            }
                        }
                    }
                    ActionType.SELECT_TEMPLATE -> {
                        if (MediaUtils.checkVideoLongerDuration(item, requiredDuration)) {
                            selectedMediaAdapter.addStorageMedia(item)
                            lastSelectedMediaPath = selectedMediaAdapter.getAllMediaSelected()
                            selectedMediaAdapter.updateIndexInput()
                        } else {
                            ToastUtils.show(this@SelectMediaActivity, R.string.video_too_short)
                        }
                    }

                    ActionType.SELECT_SINGLE_AND_OVERLAY -> {
                        val intent = Intent().apply {
                            putExtra(MediaConstants.MEDIA_DATA_KEY, Gson().toJson(item))
                        }
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }*/
            }
            setOnItemChildClickListener { _, view, position ->
                val item = getItem(position)
                if (view.id == R.id.layoutSelectedNotIndex) {
                    onSelectMedia(item, position)
                }
            }
        }

        binding.rvFolder.adapter = folderAdapter.apply {
            setNewInstance(StorageDataSource.getInstance().getAllMediaFolder())
            setOnItemClickListener { _, _, position ->
                val folder = getItem(position)
                viewModel.selectedFolder.value = folder
                binding.tvFolder.text = folder.name
                binding.rvMedia.scrollToPosition(0)
                showFolderList(false)
            }
        }

        binding.rvSelected.adapter = selectedMediaAdapter.apply {
            if (actionType == ActionType.SELECT_TEMPLATE) {
                setOnItemClickListener { _, _, position ->
                    selectIndex(position)
                }
                setOnItemChildClickListener { _, _, position ->
                    mapInputMedia[position] = null
                    mediaAdapter.lastSelectedMediaPath = getAllMediaSelected()
                    selectIndex(position)
                }
                onRequiredDuration = { duration ->
                    mediaAdapter.setRequiredDurationTemplate(duration)
                }
                onAddSuccess = { isFull ->
                    setEnableButtonApply(isFull)
                    binding.layoutTransparent.visibility = if (isFull) View.VISIBLE else View.GONE
                    if (isFull) {
                        mediaAdapter.setRequiredDurationTemplate(0)
                    }
                }
            }
        }
    }

    private fun onSelectMedia(media: StorageMedia, position: Int) {
        when (actionType) {
            ActionType.SELECT_MULTIPLE -> {
                val indexOf = selectedMediaAdapter.data.indexOf(media)
                if (indexOf >= 0) {
                    selectedMediaAdapter.removeAt(indexOf)
                    setEnableButtonApply(selectedMediaAdapter.data.isNotEmpty())
                    mediaAdapter.notifyListSelectedItem()
                } else {
                    if (selectedMediaAdapter.data.size < MAX_SELECT_MEDIA_NUMBER) {
                        selectedMediaAdapter.addData(media)
                        setEnableButtonApply(true)
                        mediaAdapter.notifyItemChanged(position)
                        binding.rvSelected.scrollToPosition(selectedMediaAdapter.data.size - 1)
                    } else {
                        ToastUtils.show(this@SelectMediaActivity, R.string.notice_select_over_media)
                    }
                }
                mediaAdapter.selectedMedia = selectedMediaAdapter.data
            }
            ActionType.EXTRACT_AUDIO_FROM_VIDEO -> {
                val oldIndex = mediaAdapter.data.indexOf(mediaAdapter.videoSelected)
                val newIndex = mediaAdapter.data.indexOf(media)
                if (oldIndex == newIndex) {
                    mediaAdapter.videoSelected = null
                    mediaAdapter.notifyItemChanged(oldIndex)
                } else {
                    mediaAdapter.videoSelected = mediaAdapter.getItem(position)
                    mediaAdapter.notifyItemChanged(oldIndex)
                    mediaAdapter.notifyItemChanged(position)
                }
                setEnableButtonExtract(mediaAdapter.videoSelected != null)
            }
        }
    }

    private fun onApplySelectedMedia() {
/*        binding.loading.visibility = View.VISIBLE
        if (actionType == ActionType.SELECT_TEMPLATE) {
            val listMedia = mutableListOf<StorageMedia>()
            for (index in 0 until selectedMediaAdapter.mapInputMedia.size) {
                selectedMediaAdapter.mapInputMedia[index]?.let {
                    listMedia.add(it)
                }
            }
            viewModel.updateListMedia(this@SelectMediaActivity, listMedia)
        } else {
            viewModel.updateListMedia(
                this@SelectMediaActivity, selectedMediaAdapter.data
            )
        }*/
    }

    private fun initViewModel() {
        viewModel = ViewModelProvider(this)[SelectMediaViewModel::class.java]
        viewModel.loadMediaFolder(this)
        viewModel.mediaFolders.observe(this) {
            folderAdapter.setFolderList(it)
            if (it.isNotEmpty()) viewModel.selectedFolder.value = it[0]
        }
        viewModel.selectedFolder.observe(this) {
//            when (binding.tabLayout.selectedTabPosition) {
//                0 -> updateMediaList(MediaType.VIDEO)
             updateMediaList(MediaType.IMAGE)
//            }
        }
        viewModel.listMedia.observe(this) {
            if (actionType == ActionType.SELECT_TEMPLATE) {
                it.forEachIndexed { index, media ->
                    media.endTrim = listDurationTemplate[index]
                }
            } else if (actionType == ActionType.SELECT_MULTIPLE) {
                it.forEach { media ->
                    if (media.type == MediaType.VIDEO) {
                        media.endTrim = media.duration
                    } else {
                        media.endTrim = MediaUtils.DEFAULT_PHOTO_DURATION_DISPLAY
                    }
                }
            }
            val intent = Intent().apply {
                putExtra(MediaConstants.MEDIA_DATA_KEY, Gson().toJson(it))
            }
            Log.d(TAG, "listMedia:${it.size}")
            setResult(Activity.RESULT_OK, intent)
            finish()
        }
    }

    fun updateMediaList(mediaType: Int) {
        setEmptyViewForAdapter(mediaType)
        viewModel.selectedFolder.value?.let {
            val listData = it.medias.filter { media ->
                media.type == mediaType
            }.toMutableList()
            mediaAdapter.selectedMediaIndex.clear()
            mediaAdapter.videoSelected = null
            setEnableButtonExtract(false)
            mediaAdapter.setNewInstance(listData)
        }
    }

    private fun setEnableButtonExtract(isEnable: Boolean) {
        binding.btnExtract.apply {
            if (isEnable) {
                alpha = 1f
                isEnabled = true
            } else {
                alpha = 0.4f
                isEnabled = false
            }
        }
    }

    private fun setEnableButtonApply(isEnable: Boolean) {
        binding.btnApply.setImageResource(
            if (isEnable) R.drawable.ic_apply_activate
            else R.drawable.ic_apply_deactivate
        )
        binding.btnApply.isEnabled = isEnable
    }

    private fun showFolderList(isShow: Boolean) {
        binding.apply {
            if (isShow) {
                rvFolder.visibility = View.VISIBLE
                clSelect.visibility = View.GONE
                ivArrowFolder.rotation = 180f
            } else {
                rvFolder.visibility = View.GONE
                clSelect.visibility = View.VISIBLE
                ivArrowFolder.rotation = 0f
            }
        }
    }

    private fun setEmptyViewForAdapter(mediaType: Int) {
        val emptyView = LayoutInflater.from(this@SelectMediaActivity)
            .inflate(R.layout.item_empty_media, null, false)
        emptyView.findViewById<ImageView>(R.id.ivEmpty).setImageResource(
            if (mediaType == MediaType.VIDEO) R.drawable.ic_empty_video
            else R.drawable.ic_empty_image
        )
        mediaAdapter.setEmptyView(emptyView)
    }

    private val getContent =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result?.let {
                if (it.resultCode == RESULT_OK) {
                    MediaUtils.getMediaFromIntent(it.data)?.let { storageMedia ->
                        binding.loading.visibility = View.VISIBLE
//                        viewModel.updateListMedia(this, mutableListOf(storageMedia))
                    }
                }
            }
        }


}