package com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.response

import kotlinx.serialization.Serializable

/** One entry of GET /audit-logs/me ("who accessed my medical card") */
@Serializable
data class AuditLogDto(
    val id: String,
    // Enums kept as String so a new backend value doesn't break parsing of the whole page
    val action: String,
    // Null for entries older than this field
    val subject: String? = null,
    val outcome: String,
    val createdAt: String,
    val actor: AuditLogActorDto
)

/** `isMe` is still sent but always false now, so it's not mapped (ignoreUnknownKeys drops it) */
@Serializable
data class AuditLogActorDto(
    val id: String,
    val doctorId: String? = null,
    val name: String,
    val role: String
)
