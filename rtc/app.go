package main

import (
	"fmt"
	"log"
	"myapp/core/rtc"
	"myapp/core/websocket"

	"net/http"

	"github.com/gorilla/mux"
	"github.com/rs/cors"
)

const (
	webPort = ":4005"
)

func main() {
	fmt.Print("")
	router := mux.NewRouter()
	Cors := cors.New(cors.Options{
		AllowedOrigins:   []string{"http://localhost:3000", "http://localhost:3001"},
		AllowedMethods:   []string{"GET", "POST", "PUT", "DELETE", "OPTIONS"},
		AllowedHeaders:   []string{"Content-Type", "Authorization", "X-Requested-With", "Accept"},
		AllowCredentials: true,
		Debug:            true,
	})

	// ✅ Đúng cách để áp dụng CORS
	handler := Cors.Handler(router)
	router.HandleFunc("/ws/roomvoice/{id}", websocket.HandleWebsocket)
	router.HandleFunc("/rtc/roomvoice/{id}", rtc.HandleConnectWebRtc).Methods("POST")
	router.HandleFunc("/rtc/candidate/{id}", rtc.HandleCandidate).Methods("POST", "OPTIONS")
	fmt.Print("server run")
	log.Fatal(http.ListenAndServe(webPort, handler))

}
