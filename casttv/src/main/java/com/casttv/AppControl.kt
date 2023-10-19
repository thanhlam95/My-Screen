package com.casttv

import com.casttv.listener.IPlayingTV

class AppControl {
    companion object {
         private lateinit var iPlayingTV: IPlayingTV
        private lateinit var iConnectTV: IConnectTV

        fun setOnPlayingTV(iPlayingTV: IPlayingTV) {
            this.iPlayingTV = iPlayingTV
        }

        fun getOnPlayingTV(): IPlayingTV {
            return iPlayingTV
        }

        fun setOnConnectTV(iConnectTV: IConnectTV) {
            this.iConnectTV = iConnectTV
        }
        fun getOnConnectTV(): IConnectTV {
            return iConnectTV
        }
    }
}