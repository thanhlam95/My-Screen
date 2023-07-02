package com.apero.common.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE,
    )]
)

/**@param needTemplateSource ý nghĩa cho việc asset này có thể edit hay không
 * => false: cho phép người dùng chọn media khác thay thế
 * => true: không cho phép người dùng chọn media khác thay thế */

data class AssetEntity(
    @PrimaryKey var id: String,
    var pathOrigin: String = "",
    var timeLineStart: Long = 0,
    var timeLineDuration: Long = 0,
    var type: Int = 0,
    var originDuration: Long = 0,
    var leftTrim: Long = 0,
    var rightTrim: Long = 0,
    var layerIndex: Int = 0,
    var isMute: Boolean = false,
    var volume: Float = 0f,
    var index: Int = 0,
    var projectId: String = "",
    var needTemplateSource: Boolean = false,
    @Embedded var transitionEntity: TransitionEntity? = null,
    @Embedded var frameEntity: FrameEntity = FrameEntity(),
) {

    companion object {
        const val TYPE_VIDEO = 0
        const val TYPE_IMAGE = 1
    }
}