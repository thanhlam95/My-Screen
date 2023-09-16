package com.casttv.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.casttv.scheduler.ISchedulerProvider
import com.casttv.database.AppDatabase
import com.casttv.cast_photo.CastPhotoViewModel

import com.casttv.DataManager
import com.casttv.cast_video_audio.CastVideoAudioViewModel
import com.apero.remotecontroller.ui.main.MainViewModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ViewModelFactory @Inject constructor(
    private val mDataManager: DataManager,
    private val mScheduler: ISchedulerProvider,
    private val appDatabase: AppDatabase
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel = when {
            modelClass.isAssignableFrom(CastVideoAudioViewModel::class.java) -> CastVideoAudioViewModel() as T
            modelClass.isAssignableFrom(CastPhotoViewModel::class.java) -> CastPhotoViewModel() as T
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel() as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
        }
        if (viewModel is BaseViewModel) {
            viewModel.initData(mDataManager, mScheduler)
        }
        return viewModel
    }
}