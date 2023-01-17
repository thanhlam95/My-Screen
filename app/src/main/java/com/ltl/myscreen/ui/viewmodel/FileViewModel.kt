package com.ltl.myscreen.ui.viewmodel

import android.content.Context
import android.database.MergeCursor
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltl.myscreen.model.Video
import com.ltl.myscreen.utils.Constant.KILOBYTE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.*
import kotlin.collections.ArrayList


class FileViewModel : ViewModel() {

}