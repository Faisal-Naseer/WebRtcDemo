package com.faisalnaseer.dev.webrtc.screens

import android.widget.Toast
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.fasialnaseer.dev.webrtc.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnection.IceServer
import org.webrtc.PeerConnectionFactory
import org.webrtc.RendererCommon
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import timber.log.Timber
import java.util.concurrent.Executors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCallScreen(roomID: String, onNavigateBack: () -> Unit) {
    val executor = remember { Executors.newSingleThreadExecutor() }
    val firestore = remember { FirebaseFirestore.getInstance() }

    val eglBase = remember { EglBase.create() }
    var peerConnectionFactory: PeerConnectionFactory? by remember { mutableStateOf(null) }
    var peerConnection: PeerConnection? by remember { mutableStateOf(null) }

    var videoCapturer: CameraVideoCapturer? by remember { mutableStateOf(null) }
    var surfaceTextureHelper: SurfaceTextureHelper? by remember { mutableStateOf(null) }

    val queuedRemoteCandidates = remember { arrayListOf<IceCandidate>() }
    val localCandidatesToShare = remember { arrayListOf<Map<String, Any?>>() }
    var isOfferer by remember { mutableStateOf(false) }
    var remoteDescriptionSet by remember { mutableStateOf(false) }
    val sdpMediaConstraints: MediaConstraints = remember {
        MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", true.toString()))
        }
    }

    val context = LocalContext.current

    var localRenderer by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var remoteRenderer by remember { mutableStateOf<SurfaceViewRenderer?>(null) }

    val pipHeightDp = 200.dp
    val pipWidthDp = 140.dp
    val pipPadding = 12.dp
    val density = LocalDensity.current

    var parentSize by remember { mutableStateOf(IntSize(0, 0)) }
    val offsetPx = remember { mutableStateOf(Offset(0f, 0f)) }

    LaunchedEffect(key1 = parentSize) {
        if (parentSize.width > 0 && parentSize.height > 0 && offsetPx.value == Offset.Zero) {
            val defaultX = (parentSize.width - with(density) { pipWidthDp.toPx() } - with(density) { pipPadding.toPx() })
            val defaultY = (parentSize.height - with(density) { pipHeightDp.toPx() } - with(density) { pipPadding.toPx() })
            offsetPx.value = Offset(defaultX.coerceAtLeast(0f), defaultY.coerceAtLeast(0f))
        }
    }

    fun clampOffset(x: Float, y: Float): Offset {
        val pxW = parentSize.width.toFloat()
        val pxH = parentSize.height.toFloat()
        val pipW = with(density) { pipWidthDp.toPx() }
        val pipH = with(density) { pipHeightDp.toPx() }
        val minX = 0f
        val minY = 0f
        val maxX = (pxW - pipW).coerceAtLeast(0f)
        val maxY = (pxH - pipH).coerceAtLeast(0f)
        return Offset(x.coerceIn(minX, maxX), y.coerceIn(minY, maxY))
    }

    fun sendSignalingMessage(message: Map<String, Any?>) {
        val signalingRef = firestore.collection("rooms").document(roomID)
        signalingRef.set(message, SetOptions.merge())
    }

    fun createPeerConnection() {
        val stunUrls = listOf(
            "stun:stun1.l.google.com:19302",
            "stun:stun2.l.google.com:19302"
        )
        val iceServers = stunUrls.map { url -> IceServer.builder(url).createIceServer() }
        val rtcCong = PeerConnection.RTCConfiguration(iceServers)
        peerConnection = peerConnectionFactory?.createPeerConnection(
            rtcCong,
            object : PeerConnection.Observer {
                override fun onSignalingChange(p0: PeerConnection.SignalingState?) {}
                override fun onConnectionChange(newState: PeerConnection.PeerConnectionState?) {
                    Timber.d("createPeerConnection() :: onConnectionChange $newState")
                }
                override fun onIceConnectionChange(p0: PeerConnection.IceConnectionState?) {}
                override fun onIceConnectionReceivingChange(p0: Boolean) {}
                override fun onIceGatheringChange(p0: PeerConnection.IceGatheringState?) {}
                override fun onIceCandidate(candidate: IceCandidate?) {
                    candidate?.let {
                        val key = if (isOfferer) "iceOffer" else "iceAnswer"
                        localCandidatesToShare.add(
                            mapOf(
                                "candidate" to it.sdp,
                                "sdpMid" to it.sdpMid,
                                "sdpMLineIndex" to it.sdpMLineIndex
                            )
                        )
                        sendSignalingMessage(mapOf(key to localCandidatesToShare))
                    }
                }
                override fun onIceCandidatesRemoved(p0: Array<out IceCandidate>?) {}
                override fun onAddStream(streams: MediaStream?) {
                    streams?.videoTracks?.firstOrNull()?.addSink(remoteRenderer)
                }
                override fun onRemoveStream(p0: MediaStream?) {}
                override fun onDataChannel(p0: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
                override fun onAddTrack(receiver : RtpReceiver?, mediaStreams: Array<out MediaStream>?) {
                    try {
                        val track = receiver?.track()
                        if (track is VideoTrack) track.addSink(remoteRenderer)
                        else mediaStreams?.firstOrNull()?.videoTracks?.firstOrNull()?.addSink(remoteRenderer)
                    } catch (e: Exception) { e.printStackTrace() }
                }
                override fun onTrack(transceiver: RtpTransceiver?) {
                    try {
                        val receiver = transceiver?.receiver
                        val track = receiver?.track()
                        if (track is VideoTrack) {
                            track.addSink(remoteRenderer)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        )
    }

    fun initializeWebRTC() {
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions
                .builder(context.applicationContext)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val videoEncoderFactory = DefaultVideoEncoderFactory(
            eglBase.eglBaseContext,
            true,
            false
        )
        val videoDecoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)
        peerConnectionFactory = PeerConnectionFactory
            .builder()
            .setVideoEncoderFactory(videoEncoderFactory)
            .setVideoDecoderFactory(videoDecoderFactory)
            .createPeerConnectionFactory()
    }

    var localSdp: SessionDescription? by remember { mutableStateOf(null) }
    val sdpObserver = object : SdpObserver {
        override fun onCreateSuccess(sessionDescription: SessionDescription) {
            if (localSdp != null) return
            localSdp = sessionDescription
            executor.execute {
                peerConnection?.setLocalDescription(this, sessionDescription)
            }
        }
        override fun onSetSuccess() {
            if (localSdp == null) return
            executor.execute {
                if (isOfferer) {
                    if (peerConnection?.remoteDescription == null) {
                        sendSignalingMessage(
                            mapOf(
                                "type" to "offer",
                                "sdpOffer" to localSdp?.description
                            )
                        )
                    } else {
                        remoteDescriptionSet = true
                        queuedRemoteCandidates.forEach { peerConnection?.addIceCandidate(it) }
                        queuedRemoteCandidates.clear()
                    }
                } else {
                    if (peerConnection?.localDescription != null) {
                        sendSignalingMessage(
                            mapOf(
                                "type" to "answer",
                                "sdpAnswer" to localSdp?.description
                            )
                        )
                        remoteDescriptionSet = true
                        queuedRemoteCandidates.forEach { peerConnection?.addIceCandidate(it) }
                        queuedRemoteCandidates.clear()
                    }
                }
            }
        }
        override fun onCreateFailure(p0: String?) {}
        override fun onSetFailure(p0: String?) {}
    }

    fun createAnswer() {
        peerConnection?.createAnswer(sdpObserver, sdpMediaConstraints)
    }

    fun safeToInt(value: Any?): Int {
        return when (value) {
            is Int -> value
            is Long -> value.toInt()
            is Double -> value.toInt()
            is Float -> value.toInt()
            is String -> value.toIntOrNull() ?: 0
            else -> 0
        }
    }

    fun handleSignallingMessage(data: MutableMap<String, Any>) {
        if (isOfferer && data["iceAnswer"] != null) {
            executor.execute {
                val cMDataList = data["iceAnswer"] as? List<*> ?: emptyList<Any?>()
                cMDataList.forEach { map ->
                    val cData = map as? Map<*, *> ?: return@forEach
                    val sdpMid = cData["sdpMid"] as? String ?: return@forEach
                    val sdpMLineIndex = safeToInt(cData["sdpMLineIndex"])
                    val candidateSdp = cData["candidate"] as? String ?: return@forEach
                    val candidate = IceCandidate(sdpMid, sdpMLineIndex, candidateSdp)
                    if (remoteDescriptionSet) peerConnection?.addIceCandidate(candidate)
                    else queuedRemoteCandidates.add(candidate)
                }
                sendSignalingMessage(mapOf("iceAnswer" to null))
            }
        }
        if (!isOfferer && data["iceOffer"] != null) {
            executor.execute {
                val cMDataList = data["iceOffer"] as? List<*> ?: emptyList<Any?>()
                cMDataList.forEach { map ->
                    val cData = map as? Map<*, *> ?: return@forEach
                    val sdpMid = cData["sdpMid"] as? String ?: return@forEach
                    val sdpMLineIndex = safeToInt(cData["sdpMLineIndex"])
                    val candidateSdp = cData["candidate"] as? String ?: return@forEach
                    val candidate = IceCandidate(sdpMid, sdpMLineIndex, candidateSdp)
                    if (remoteDescriptionSet) peerConnection?.addIceCandidate(candidate)
                    else queuedRemoteCandidates.add(candidate)
                }
                sendSignalingMessage(mapOf("iceOffer" to null))
            }
        }
        if (isOfferer.not() && data["sdpOffer"] != null) {
            executor.execute {
                val offerSdp = data["sdpOffer"] as? String ?: return@execute
                val offer = SessionDescription(SessionDescription.Type.OFFER, offerSdp)
                sendSignalingMessage(mapOf("sdpOffer" to null))
                peerConnection?.setRemoteDescription(sdpObserver, offer)
                createAnswer()
            }
        }
        if (isOfferer && data["sdpAnswer"] != null) {
            executor.execute {
                val answerSdp = data["sdpAnswer"] as? String ?: return@execute
                val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
                sendSignalingMessage(mapOf("sdpAnswer" to null))
                peerConnection?.setRemoteDescription(sdpObserver, answer)
            }
        }
    }

    fun deleteFirestoreDoc() {
        val signalingRef = firestore.collection("rooms").document(roomID)
        signalingRef.delete()
    }

    fun setupFirebaseListeners() {
        val signalingRef = firestore.collection("rooms").document(roomID)
        signalingRef.addSnapshotListener { value, error ->
            if (error != null) return@addSnapshotListener
            value?.data?.let {
                if (!executor.isShutdown && !executor.isTerminated) {
                    handleSignallingMessage(it.toMutableMap())
                }
            }
        }
    }

    fun checkRoomCapacityAndSetup(onProceed: () -> Unit) {
        val roomDocRef = firestore.collection("rooms").document(roomID)
        roomDocRef.get().addOnSuccessListener { document ->
            if (document != null && document.exists()) {
                val participantCount = (document["participantCount"] as? Number)?.toInt() ?: 0
                if (participantCount >= 2) {
                    Toast.makeText(context, "Room is FULL. Cannot join at the moment.!", Toast.LENGTH_SHORT).show()
                    onNavigateBack.invoke()
                } else {
                    roomDocRef.update("participantCount", participantCount + 1)
                    onProceed.invoke()
                }
            } else {
                roomDocRef.set(mapOf("participantCount" to 1))
                isOfferer = true
                onProceed.invoke()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Firebase Failed to get Firestore DB.", Toast.LENGTH_SHORT).show()
            onNavigateBack.invoke()
        }
    }

    fun createCameraCapturer(): CameraVideoCapturer? {
        val cameraEnumerator = Camera2Enumerator(context)
        val devicesNames = cameraEnumerator.deviceNames
        for (deviceName in devicesNames) {
            if (cameraEnumerator.isFrontFacing(deviceName)) {
                val capturer = cameraEnumerator.createCapturer(deviceName, null)
                if (capturer != null) return capturer
            }
        }
        for (deviceName in devicesNames) {
            if (!cameraEnumerator.isFrontFacing(deviceName)) {
                val capturer = cameraEnumerator.createCapturer(deviceName, null)
                if (capturer != null) return capturer
            }
        }
        return null
    }

    fun initializeLocalMediaStream() {
        val factory = peerConnectionFactory ?: return
        val videoSource = factory.createVideoSource(false) ?: return

        val vc = createCameraCapturer()
        videoCapturer = vc
        vc?.let { capturer ->
            val sth = SurfaceTextureHelper.create("CaptureThread", eglBase.eglBaseContext)
            surfaceTextureHelper = sth
            capturer.initialize(sth, context, videoSource.capturerObserver)
            executor.execute {
                try {
                    capturer.startCapture(1280, 720, 30)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        val videoTrack = factory.createVideoTrack("1001", videoSource)
        val audioSource = factory.createAudioSource(MediaConstraints())
        val audioTrack = factory.createAudioTrack("1002", audioSource)

        val streamIds = listOf("ARDAMS")
        videoTrack?.let { vt ->
            peerConnection?.addTrack(vt, streamIds)
            vt.addSink(localRenderer)
        }
        audioTrack?.let { at ->
            peerConnection?.addTrack(at, streamIds)
        }
    }

    fun createOffer() {
        peerConnection?.createOffer(sdpObserver, sdpMediaConstraints)
    }

    DisposableEffect(Unit) {
        onDispose {
            executor.execute {
                try {
                    try { videoCapturer?.stopCapture() } catch (e: Exception) { e.printStackTrace() }
                    try { videoCapturer?.dispose() } catch (e: Exception) { e.printStackTrace() }
                    try { surfaceTextureHelper?.dispose() } catch (e: Exception) { e.printStackTrace() }
                    try { localRenderer?.release() } catch (e: Exception) { e.printStackTrace() }
                    try { remoteRenderer?.release() } catch (e: Exception) { e.printStackTrace() }
                    localRenderer = null; remoteRenderer = null
                    try { peerConnection?.dispose() } catch (e: Exception) { e.printStackTrace() }
                    peerConnection = null
                    try { peerConnectionFactory?.dispose() } catch (e: Exception) { e.printStackTrace() }
                    peerConnectionFactory = null
                    try { eglBase.release() } catch (e: Exception) { e.printStackTrace() }
                    deleteFirestoreDoc()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            executor.shutdown()
        }
    }

    LaunchedEffect(Unit) {
        checkRoomCapacityAndSetup(
            onProceed = {
                executor.execute {
                    initializeWebRTC()
                    createPeerConnection()
                    initializeLocalMediaStream()
                    setupFirebaseListeners()
                    if (isOfferer) createOffer()
                }
            }
        )
    }

    Scaffold(topBar = {
        TopAppBar(
            colors = topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.primary
            ),
            title = { Text(text = "Video Call", fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(painter = painterResource(R.drawable.baseline_arrow), contentDescription = "Back") } }
        )
    }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onSizeChanged { parentSize = it }
        ) {
            AndroidView(
                factory = { ctx ->
                    SurfaceViewRenderer(ctx).apply {
                        init(eglBase.eglBaseContext, null)
                        setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
                        remoteRenderer = this
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
            )

            val pipModifier = Modifier
                .width(pipWidthDp)
                .height(pipHeightDp)
                .graphicsLayer { clip = true }
                .offset {
                    IntOffset(offsetPx.value.x.roundToInt(), offsetPx.value.y.roundToInt())
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val newX = offsetPx.value.x + dragAmount.x
                            val newY = offsetPx.value.y + dragAmount.y
                            offsetPx.value = clampOffset(newX, newY)
                        }
                    )
                }
                .align(Alignment.TopStart)

            Card(
                modifier = pipModifier,
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                AndroidView(
                    factory = { ctx ->
                        SurfaceViewRenderer(ctx).apply {
                            init(eglBase.eglBaseContext, null)
                            setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
                            localRenderer = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

