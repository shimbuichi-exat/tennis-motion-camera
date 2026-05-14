package jp.idobata.tennismotioncamera.data.mapper

import jp.idobata.tennismotioncamera.data.local.entity.PoseFrameEntity
import jp.idobata.tennismotioncamera.domain.model.Keypoint
import jp.idobata.tennismotioncamera.domain.model.PoseFrame
import org.json.JSONArray
import org.json.JSONObject

object PoseFrameMapper {

    fun toDomain(entity: PoseFrameEntity): PoseFrame = PoseFrame(
        id = entity.id,
        clipId = entity.clipId,
        timestampMs = entity.timestampMs,
        keypoints = parseKeypoints(entity.keypointsJson)
    )

    fun toEntity(domain: PoseFrame): PoseFrameEntity = PoseFrameEntity(
        id = domain.id,
        clipId = domain.clipId,
        timestampMs = domain.timestampMs,
        keypointsJson = serializeKeypoints(domain.keypoints)
    )

    private fun parseKeypoints(json: String): List<Keypoint> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            Keypoint(
                type = obj.getInt("t"),
                x = obj.getDouble("x").toFloat(),
                y = obj.getDouble("y").toFloat(),
                z = obj.getDouble("z").toFloat(),
                confidence = obj.getDouble("c").toFloat()
            )
        }
    }

    private fun serializeKeypoints(keypoints: List<Keypoint>): String {
        val array = JSONArray()
        keypoints.forEach { kp ->
            array.put(
                JSONObject().apply {
                    put("t", kp.type)
                    put("x", kp.x.toDouble())
                    put("y", kp.y.toDouble())
                    put("z", kp.z.toDouble())
                    put("c", kp.confidence.toDouble())
                }
            )
        }
        return array.toString()
    }
}
