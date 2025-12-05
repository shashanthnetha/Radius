package com.shashanthnetha.radius.data

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import java.nio.charset.StandardCharsets



class BluetoothManager(
    context: Context,
    private val onMessageReceived: (String, String, String) -> Unit,
    private val onDeviceListChange: (List<Device>) -> Unit
) {
    private val client = Nearby.getConnectionsClient(context)
    // We use STAR strategy for best connection stability
    private val strategy = Strategy.P2P_STAR
    private val serviceId = "com.shashanthnetha.radius"

    private val connectedDevices = mutableListOf<Device>()
    private val pendingConnections = mutableMapOf<String, String>()
    private var localUsername = "User"

    fun startRadio(username: String) {
        localUsername = username
        killRadio()

        val advertisingOptions = AdvertisingOptions.Builder().setStrategy(strategy).build()
        client.startAdvertising(username, serviceId, connectionCallback, advertisingOptions)

        val discoveryOptions = DiscoveryOptions.Builder().setStrategy(strategy).build()
        client.startDiscovery(serviceId, discoveryCallback, discoveryOptions)
    }

    fun killRadio() {
        client.stopAllEndpoints()
        client.stopAdvertising()
        client.stopDiscovery()
        connectedDevices.clear()
        onDeviceListChange(emptyList())
    }

    fun broadcastMessage(myName: String, text: String) {
        sendRaw("TXT|$myName|$text")
    }

    fun broadcastImage(myName: String, encodedImage: String) {
        sendRaw("IMG|$myName|$encodedImage")
    }

    private fun sendRaw(message: String) {
        if (connectedDevices.isNotEmpty()) {
            val bytes = message.toByteArray(StandardCharsets.UTF_8)
            val payload = Payload.fromBytes(bytes)
            client.sendPayload(connectedDevices.map { it.endpointId }, payload)
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            payload.asBytes()?.let { bytes ->
                val rawString = String(bytes, StandardCharsets.UTF_8)
                val parts = rawString.split("|", limit = 3)
                if (parts.size == 3) {
                    onMessageReceived(parts[1], parts[2], parts[0])
                }
            }
        }
        override fun onPayloadTransferUpdate(e: String, u: PayloadTransferUpdate) {}
    }

    private val connectionCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            pendingConnections[endpointId] = info.endpointName
            client.acceptConnection(endpointId, payloadCallback)
        }
        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                val name = pendingConnections[endpointId] ?: "Unknown"
                if (connectedDevices.none { it.endpointId == endpointId }) {
                    connectedDevices.add(Device(endpointId, name))
                    onDeviceListChange(connectedDevices.toList())
                }
            }
            pendingConnections.remove(endpointId)
        }
        override fun onDisconnected(endpointId: String) {
            connectedDevices.removeAll { it.endpointId == endpointId }
            onDeviceListChange(connectedDevices.toList())
        }
    }

    private val discoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            client.requestConnection(localUsername, endpointId, connectionCallback)
        }
        override fun onEndpointLost(e: String) {}
    }
}