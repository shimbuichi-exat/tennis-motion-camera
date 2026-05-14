package jp.idobata.tennismotioncamera.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object Library : Destination

    @Serializable
    data object Import : Destination

    @Serializable
    data class ClipDetail(val clipId: String) : Destination

    @Serializable
    data class Compare(val clipAId: String, val clipBId: String) : Destination
}
