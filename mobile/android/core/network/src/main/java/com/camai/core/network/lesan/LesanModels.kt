package com.camai.core.network.lesan

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class LesanRequest(
    @EncodeDefault val service: String = "main",
    val model: String,
    val act: String,
    @EncodeDefault val details: LesanDetails = LesanDetails(),
)

@Serializable
data class LesanDetails(
    val set: JsonObject? = null,
    val get: JsonObject? = null,
)

@Serializable
internal data class LesanEnvelope(
    val success: Boolean,
    val body: JsonElement? = null,
)
