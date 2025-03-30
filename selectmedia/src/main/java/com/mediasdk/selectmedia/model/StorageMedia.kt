package com.mediasdk.selectmedia.model

import com.mediasdk.selectmedia.utils.MediaType

class StorageMedia(
    val id: Long,
    var path: String,
    val duration: Long,
    var width: Long,
    var height: Long,
    val size: Long,
    var fps : Float,
    val type: Int,
    var startTrim: Long,
    var endTrim: Long,
    var rotation : Float,
    var bucketId: String,
    var bucketName: String,
) {
    private constructor(builder: Builder) : this(
        builder.id,
        builder.path,
        builder.duration,
        builder.width,
        builder.height,
        builder.size,
        builder.fps,
        builder.type,
        builder.startTrim,
        builder.endTrim,
        builder.rotation,
        builder.bucketId,
        builder.bucketName
    )

    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other.javaClass != this.javaClass) return false
        return (other as StorageMedia).id == this.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    override fun toString(): String {
        return "StorageMedia(id=$id, path='$path', duration=$duration, width=$width, height=$height, size=$size, type=$type, startTrim=$startTrim, endTrim=$endTrim, rotation=$rotation, bucketId='$bucketId', bucketName='$bucketName')"
    }

    class Builder {
        var id: Long = 0
            private set
        var path: String = ""
            private set
        var duration: Long = 0L
            private set
        var width: Long = 0L
            private set
        var height: Long = 0L
            private set
        var size: Long = 0L
            private set
        var fps: Float = 30f
            private set
        var type: Int = MediaType.VIDEO
            private set
        var startTrim: Long = 0L
            private set
        var endTrim: Long = 0L
            private set
        var rotation: Float = 0F
            private set
        var bucketId: String = ""
            private set
        var bucketName: String = ""
            private set

        fun id(_id: Long) = apply { id = _id }
        fun path(_path: String) = apply { path = _path }
        fun duration(_duration: Long) = apply { duration = _duration }
        fun width(_width: Long) = apply { width = _width }
        fun height(_height: Long) = apply { height = _height }
        fun size(_size: Long) = apply { size = _size }
        fun type(_type: Int) = apply { type = _type }
        fun startTrim(_startTrim: Long) = apply { startTrim = _startTrim }
        fun endTrim(_endTrim: Long) = apply { endTrim = _endTrim }
        fun rotation(_rotation : Float) = apply { rotation = _rotation }
        fun bucketId(_bucketId: String) = apply { bucketId = _bucketId }
        fun bucketName(_bucketName: String) = apply { bucketName = _bucketName }

        fun build() = StorageMedia(this)
    }
}
