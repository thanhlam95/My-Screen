package com.apero.common.entities.mergedata

import androidx.room.Embedded
import androidx.room.Relation
import com.apero.common.entities.*

data class ProjectDataEntity(
    @Embedded var projectEntity: ProjectEntity,
    @Relation(
        parentColumn = "id", entityColumn = "projectId", entity = AssetEntity::class
    ) var listAssetEntity: MutableList<AssetEntity> = mutableListOf(),
    @Relation(
        parentColumn = "id", entityColumn = "projectId", entity = AudioEntity::class
    ) var listAudioEntity: MutableList<AudioEntity> = mutableListOf(),
    @Relation(
        parentColumn = "id", entityColumn = "projectId"
    ) var listEffectEntity: MutableList<EffectEntity> = mutableListOf(),
    @Relation(
        parentColumn = "id", entityColumn = "projectId"
    ) var listFilterEntity: MutableList<FilterEntity> = mutableListOf(),
    @Relation(
        parentColumn = "id", entityColumn = "projectId"
    ) var listTextEntity: MutableList<TextEntity> = mutableListOf(),
) {
    fun getSortedAssetEntityList(): MutableList<AssetEntity> {
        listAssetEntity.sortBy { it.index }
        return listAssetEntity
    }
}