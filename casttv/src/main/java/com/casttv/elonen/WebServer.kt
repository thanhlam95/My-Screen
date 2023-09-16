package com.casttv.elonen

import com.apero.remotecontroller.utils.Constant
import java.io.File


class WebServer(
    var path: String?,
    var mimeType: String,
    var port: Int? = Constant.DEFAULT_SERVER_PORT
) :
    SimpleWebServer(null as String?, port!!, null as File?, true) {
    override fun serve(
        str: String?,
        method: Method?,
        map: Map<String?, String?>?,
        map2: Map<String?, String?>?,
        map3: Map<String?, String?>?
    ): Response {
        return if (path != null) {
            serveFile(File(path), mimeType, map)
        } else Response(
            Response.Status.NOT_FOUND,
            "text/plain",
            "Error 404, file not found."
        )
    }
}
