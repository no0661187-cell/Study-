package com.example.nearby

import android.content.Context
import com.example.permissions.PermissionGroup
import com.example.permissions.PermissionHelper
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

data class NearbyPeer(
    val endpointId: String,
    val endpointName: String,
    val status: String, // discovered, connecting, incoming_request, connected
    val authDigits: String = "",
    val verified: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("endpointId", endpointId)
        put("endpointName", endpointName)
        put("status", status)
        put("authDigits", authDigits)
        put("verified", verified)
    }
}

class NearbyConnectionsManager(
    private val context: Context,
    private val onEvent: (String, JSONObject) -> Unit
) {
    private val connectionsClient: ConnectionsClient = Nearby.getConnectionsClient(context)

    @Volatile
    var isAdvertising: Boolean = false
        private set

    @Volatile
    var isDiscovering: Boolean = false
        private set

    @Volatile
    var lastError: String = ""
        private set

    private val peers = ConcurrentHashMap<String, NearbyPeer>()

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                val raw = payload.asBytes()?.toString(StandardCharsets.UTF_8) ?: return
                val peerName = peers[endpointId]?.endpointName ?: endpointId
                val parsed = runCatching { JSONObject(raw) }.getOrNull()
                val text = parsed?.optString("text", raw) ?: raw
                val senderName = parsed?.optString("senderName", peerName) ?: peerName
                val isGroup = parsed?.optBoolean("isGroup", false) ?: false

                onEvent(
                    "nearbyMessageReceived",
                    JSONObject().apply {
                        put("endpointId", endpointId)
                        put("senderName", senderName)
                        put("text", text)
                        put("isGroup", isGroup)
                        put("timestamp", System.currentTimeMillis())
                    }
                )
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            val status = if (connectionInfo.isIncomingConnection) "incoming_request" else "connecting"
            val peer = NearbyPeer(
                endpointId = endpointId,
                endpointName = connectionInfo.endpointName,
                status = status,
                authDigits = connectionInfo.authenticationDigits,
                verified = false
            )
            peers[endpointId] = peer
            emitStateChanged("connection_initiated")
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            val current = peers[endpointId]
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> {
                    if (current != null) {
                        peers[endpointId] = current.copy(status = "connected", verified = true)
                    }
                    lastError = ""
                    onEvent(
                        "nearbyConnectionEstablished",
                        JSONObject().apply {
                            put("endpointId", endpointId)
                            put("endpointName", current?.endpointName ?: endpointId)
                        }
                    )
                }
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> {
                    peers[endpointId] = (current ?: NearbyPeer(endpointId, endpointId, "discovered"))
                        .copy(status = "discovered", verified = false)
                    lastError = "Connection rejected"
                }
                else -> {
                    peers.remove(endpointId)
                    lastError = "Connection failed (${result.status.statusCode})"
                }
            }
            emitStateChanged("connection_result")
        }

        override fun onDisconnected(endpointId: String) {
            val prev = peers[endpointId]
            peers.remove(endpointId)
            onEvent(
                "nearbyDisconnected",
                JSONObject().apply {
                    put("endpointId", endpointId)
                    put("endpointName", prev?.endpointName ?: endpointId)
                }
            )
            emitStateChanged("disconnected")
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            if (info.serviceId != SERVICE_ID) return
            val existing = peers[endpointId]
            if (existing == null || existing.status == "discovered") {
                peers[endpointId] = NearbyPeer(
                    endpointId = endpointId,
                    endpointName = info.endpointName,
                    status = "discovered",
                    verified = false
                )
            }
            emitStateChanged("endpoint_found")
        }

        override fun onEndpointLost(endpointId: String) {
            val current = peers[endpointId]
            if (current != null && current.status != "connected") {
                peers.remove(endpointId)
                emitStateChanged("endpoint_lost")
            }
        }
    }

    fun startAdvertising(localUsername: String): Boolean {
        if (!PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY)) {
            lastError = "Nearby permissions not granted"
            emitStateChanged("permission_missing")
            return false
        }
        val options = AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        connectionsClient.startAdvertising(
            localUsername,
            SERVICE_ID,
            connectionLifecycleCallback,
            options
        ).addOnSuccessListener {
            isAdvertising = true
            lastError = ""
            emitStateChanged("advertising_started")
        }.addOnFailureListener { e ->
            isAdvertising = false
            lastError = e.localizedMessage ?: "Failed to advertise"
            emitStateChanged("advertising_failed")
        }
        return true
    }

    fun stopAdvertising() {
        connectionsClient.stopAdvertising()
        isAdvertising = false
        emitStateChanged("advertising_stopped")
    }

    fun startDiscovery(): Boolean {
        if (!PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY)) {
            lastError = "Nearby permissions not granted"
            emitStateChanged("permission_missing")
            return false
        }
        val options = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        connectionsClient.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            options
        ).addOnSuccessListener {
            isDiscovering = true
            lastError = ""
            emitStateChanged("discovery_started")
        }.addOnFailureListener { e ->
            isDiscovering = false
            lastError = e.localizedMessage ?: "Discovery failed"
            emitStateChanged("discovery_failed")
        }
        return true
    }

    fun stopDiscovery() {
        connectionsClient.stopDiscovery()
        isDiscovering = false
        emitStateChanged("discovery_stopped")
    }

    fun requestConnection(endpointId: String, localUsername: String) {
        if (!PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY)) {
            lastError = "Nearby permissions not granted"
            emitStateChanged("permission_missing")
            return
        }
        peers[endpointId]?.let {
            peers[endpointId] = it.copy(status = "connecting")
            emitStateChanged("connecting")
        }
        connectionsClient.requestConnection(
            localUsername,
            endpointId,
            connectionLifecycleCallback
        ).addOnFailureListener { e ->
            lastError = e.localizedMessage ?: "Connection request failed"
            peers[endpointId]?.let {
                peers[endpointId] = it.copy(status = "discovered")
            }
            emitStateChanged("connection_request_failed")
        }
    }

    fun acceptConnection(endpointId: String) {
        connectionsClient.acceptConnection(endpointId, payloadCallback)
            .addOnFailureListener { e ->
                lastError = e.localizedMessage ?: "Accept failed"
                emitStateChanged("accept_failed")
            }
    }

    fun rejectConnection(endpointId: String) {
        connectionsClient.rejectConnection(endpointId)
        peers[endpointId]?.let {
            peers[endpointId] = it.copy(status = "discovered", verified = false)
        }
        emitStateChanged("rejected")
    }

    fun disconnectEndpoint(endpointId: String) {
        connectionsClient.disconnectFromEndpoint(endpointId)
        peers.remove(endpointId)
        emitStateChanged("disconnected")
    }

    fun sendTextMessage(endpointId: String, senderName: String, text: String, isGroup: Boolean = false): Boolean {
        val peer = peers[endpointId]
        if (peer?.status != "connected") return false
        val body = JSONObject().apply {
            put("senderName", senderName)
            put("text", text)
            put("isGroup", isGroup)
            put("timestamp", System.currentTimeMillis())
        }.toString()
        val payload = Payload.fromBytes(body.toByteArray(StandardCharsets.UTF_8))
        connectionsClient.sendPayload(endpointId, payload)
        return true
    }

    fun broadcastGroupMessage(senderName: String, text: String): Int {
        val connectedIds = peers.values.filter { it.status == "connected" }.map { it.endpointId }
        if (connectedIds.isEmpty()) return 0
        val body = JSONObject().apply {
            put("senderName", senderName)
            put("text", text)
            put("isGroup", true)
            put("timestamp", System.currentTimeMillis())
        }.toString()
        val payload = Payload.fromBytes(body.toByteArray(StandardCharsets.UTF_8))
        connectionsClient.sendPayload(connectedIds, payload)
        return connectedIds.size
    }

    fun stopAll() {
        connectionsClient.stopDiscovery()
        connectionsClient.stopAdvertising()
        connectionsClient.stopAllEndpoints()
        isDiscovering = false
        isAdvertising = false
        peers.clear()
    }

    fun getStateJson(): JSONObject {
        val peerArray = JSONArray()
        peers.values.sortedBy { it.endpointName }.forEach { peerArray.put(it.toJson()) }
        return JSONObject().apply {
            put("isAdvertising", isAdvertising)
            put("isDiscovering", isDiscovering)
            put("strategy", "P2P_CLUSTER")
            put("lastError", lastError)
            put("peers", peerArray)
        }
    }

    private fun emitStateChanged(reason: String) {
        val state = getStateJson().apply { put("reason", reason) }
        onEvent("nearbyStateChanged", state)
    }

    companion object {
        const val SERVICE_ID = "com.aistudio.connectx.mxfqzk.NEARBY"
    }
}
