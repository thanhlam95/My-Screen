/*
 *  Copyright (C) 2017 MINDORKS NEXTGEN PRIVATE LIMITED
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://mindorks.com/license/apache-v2
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License
 */

package com.ltl.myscreen.ui.base;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.ViewModel;

import java.lang.ref.WeakReference;

/**
 * Created by amitshekhar on 07/07/17.
 */

public abstract class BaseViewModel<N> extends ViewModel {


    private final ObservableBoolean mIsLoading = new ObservableBoolean(false);
    private final ObservableBoolean mIsLoadError = new ObservableBoolean(false);


    private WeakReference<N> mNavigator;

    protected BaseViewModel() {
    }
    public BaseViewModel(@NonNull Application application) {
//        super(application);
//        mCompositeDisposable = new CompositeDisposable();
//        mSchedulerProviderInterface = new SchedulerProvider();
//
//        mDataManager = DataManager.getInstance(application);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
    }


    public ObservableBoolean getIsLoading() {
//        AppLogger.d("Get loading " + mIsLoading.get());
        return mIsLoading;
    }

    public void setIsLoading(boolean isLoading) {
//        AppLogger.d("Set loading " + isLoading);
        mIsLoading.set(isLoading);
    }

    public ObservableBoolean getIsLoadError() {
//        AppLogger.d("Get Error " + mIsLoadError.get());
        return mIsLoadError;
    }

    protected void setIsLoadError(boolean isLoadSuccess) {
//        AppLogger.d("Set load error " + isLoadSuccess);
        mIsLoadError.set(isLoadSuccess);
    }

    protected N getNavigator() {
        return mNavigator.get();
    }

    public void setNavigator(N navigator) {
        this.mNavigator = new WeakReference<>(navigator);
    }

}
