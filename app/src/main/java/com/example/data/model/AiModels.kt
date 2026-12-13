package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Notification(
    @DocumentId val id: String = "",
    val recipientUserId: String = "",
    val recipientRole: String = "",
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val relatedReportId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)