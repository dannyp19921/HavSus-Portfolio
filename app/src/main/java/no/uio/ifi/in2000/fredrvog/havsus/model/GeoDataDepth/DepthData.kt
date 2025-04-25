data class GeoDataResponse(
    val koordsys: Int,
    val punkter: List<DepthData>
)

data class DepthData(
    val datakilde: String?,
    val terreng: String?,
    val x: Double?,
    val y: Double?,
    val z: Double?
)
