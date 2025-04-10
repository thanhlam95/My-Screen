package com.casttv.api

import com.casttv.modle.GitResponse
import rx.Observable

interface IApiHelper {
    fun getRepoGit(): Observable<GitResponse>?
}