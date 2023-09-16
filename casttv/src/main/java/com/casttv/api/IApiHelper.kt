package com.casttv.api

import com.casttv.modle.GitResponse
import io.reactivex.Observable

interface IApiHelper {
    fun getRepoGit(): Observable<GitResponse>
}