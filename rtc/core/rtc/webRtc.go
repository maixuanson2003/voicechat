package rtc

import (
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"sync"

	"github.com/gorilla/mux"
	"github.com/pion/webrtc/v4"
)

var (
	peersLock    sync.Mutex
	storeConnect = make(map[string][]*webrtc.PeerConnection)
	storeTracks  = make(map[string][]*webrtc.TrackLocalStaticRTP)
)

// 🧠 Endpoint chính: client gửi offer lên
func HandleConnectWebRtc(w http.ResponseWriter, r *http.Request) {
	roomId := mux.Vars(r)["id"]

	var offer webrtc.SessionDescription
	if err := json.NewDecoder(r.Body).Decode(&offer); err != nil {
		http.Error(w, "invalid offer", http.StatusBadRequest)
		return
	}

	peerConnection, err := webrtc.NewPeerConnection(webrtc.Configuration{
		ICEServers: []webrtc.ICEServer{
			{URLs: []string{"stun:stun.l.google.com:19302"}},
		},
	})
	if err != nil {
		http.Error(w, err.Error(), 500)
		return
	}

	// ✅ 1. Đặt RemoteDescription TRƯỚC
	if err := peerConnection.SetRemoteDescription(offer); err != nil {
		http.Error(w, err.Error(), 500)
		return
	}

	// ✅ 2. Tạo Track và add vào PeerConnection
	audioTrack, err := webrtc.NewTrackLocalStaticRTP(
		webrtc.RTPCodecCapability{MimeType: webrtc.MimeTypeOpus},
		"audio", "pion",
	)
	if err != nil {
		http.Error(w, err.Error(), 500)
		return
	}
	_, _ = peerConnection.AddTrack(audioTrack)

	// ✅ 3. Tạo answer
	answer, err := peerConnection.CreateAnswer(nil)
	if err != nil {
		http.Error(w, err.Error(), 500)
		return
	}

	// ✅ 4. ICE Gathering (chờ hoàn tất)
	gather := webrtc.GatheringCompletePromise(peerConnection)
	if err := peerConnection.SetLocalDescription(answer); err != nil {
		http.Error(w, err.Error(), 500)
		return
	}
	<-gather // chờ xong ICE local

	// ✅ 5. Bắt đầu xử lý audio
	go handleAudioTrack(peerConnection, audioTrack, roomId)

	// ✅ 6. Lưu Peer + Track
	peersLock.Lock()
	storeConnect[roomId] = append(storeConnect[roomId], peerConnection)
	storeTracks[roomId] = append(storeTracks[roomId], audioTrack)
	peersLock.Unlock()

	// ✅ 7. Trả SDP về client
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(peerConnection.LocalDescription())
}

// 🧠 Nhận âm thanh và relay đến các peer khác trong cùng phòng
func handleAudioTrack(connection *webrtc.PeerConnection, audioTrack *webrtc.TrackLocalStaticRTP, roomId string) {
	connection.OnTrack(func(track *webrtc.TrackRemote, receiver *webrtc.RTPReceiver) {
		fmt.Println("🔊 Received audio:", track.Codec().MimeType)
		for {
			rtp, _, err := track.ReadRTP()
			if err != nil {
				if err == io.EOF {
					break
				}
				fmt.Println("Track read error:", err)
				break
			}

			peersLock.Lock()
			for _, t := range storeTracks[roomId] {
				if t != nil && t != audioTrack {
					if werr := t.WriteRTP(rtp); werr != nil {
						fmt.Println("WriteRTP error:", werr)
					}
				}
			}
			peersLock.Unlock()
		}
	})
}

// 🧠 Client gửi ICE candidate lên server
func HandleCandidate(w http.ResponseWriter, r *http.Request) {
	roomId := mux.Vars(r)["id"]
	var candidate webrtc.ICECandidateInit
	if err := json.NewDecoder(r.Body).Decode(&candidate); err != nil {
		http.Error(w, err.Error(), 400)
		return
	}

	peersLock.Lock()
	defer peersLock.Unlock()

	for _, p := range storeConnect[roomId] {
		if err := p.AddICECandidate(candidate); err != nil {
			fmt.Println("Add ICE candidate error:", err)
		}
	}
}
