package com.mindcorecontactsx.core.backup

import kotlinx.serialization.Serializable

@Serializable
data class SerializableContact(
    val id: String,
    val displayName: String,
    val normalizedName: String,
    val phones: List<String>,
    val emails: List<String>,
    val notes: String = ""
)
